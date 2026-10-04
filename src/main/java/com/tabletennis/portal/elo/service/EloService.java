package com.tabletennis.portal.elo.service;

import com.tabletennis.portal.common.exception.BadRequestException;
import com.tabletennis.portal.elo.entity.EloConfig;
import com.tabletennis.portal.match.entity.Match;
import com.tabletennis.portal.match.entity.MatchParticipant;
import com.tabletennis.portal.match.entity.MatchType;
import com.tabletennis.portal.match.entity.TeamSide;
import com.tabletennis.portal.user.entity.User;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.ToIntFunction;
import org.springframework.stereotype.Service;

@Service
public class EloService {

	private static final double RATING_DIVISOR = 400.0;

	/**
	 * Applies Elo rating changes based on the type of match and updates the players' Elo ratings accordingly.
	 * @param match The match that contains details about participants, teams, and the match type.
	 * @param eloConfig The configuration for Elo rating calculations, including K-factors for SINGLE and DOUBLE matches.
	 * @return An EloComputationResult object containing details about the rating changes applied to participants in the match.
	 */
	public EloComputationResult applyEloChanges(Match match, EloConfig eloConfig) {
		return switch (match.getType()) {
			case SINGLE -> computeAndApplyElo(match, eloConfig, User::getSingleElo, this::updateSingleElo);
			case DOUBLE -> computeAndApplyElo(match, eloConfig, User::getDoubleElo, this::updateDoubleElo);
		};
	}

	/**
	 * Computes and applies the Elo rating adjustment for the players in a given match.
	 * @param match The match instance containing details about the participants, match type, and winner.
	 * @param eloConfig The configuration object containing parameters such as K-factors for Elo calculation.
	 * @param ratingExtractor A function to extract the current rating of a user participating in the match.
	 * @param ratingUpdater A function to update the Elo rating of a user based on the computed adjustments.
	 * @return An EloComputationResult object containing the details of the rating adjustments for all participants.
	 * @throws BadRequestException If the match has invalid or insufficient participants.
	 */
	public EloComputationResult computeAndApplyElo(
			Match match,
			EloConfig eloConfig,
			ToIntFunction<User> ratingExtractor,
			BiConsumer<User, Integer> ratingUpdater) {

		int kFactor = match.getType() == MatchType.SINGLE ? eloConfig.getSingleKFactor() : eloConfig.getDoubleKFactor();

		List<MatchParticipant> teamA = getParticipantsByTeam(match, TeamSide.TEAM_A);
		List<MatchParticipant> teamB = getParticipantsByTeam(match, TeamSide.TEAM_B);

		if (teamA.isEmpty() || teamB.isEmpty()) {
			throw new BadRequestException("Match " + match.getId() + " has invalid participants");
		}

		double teamARating = calculateTeamRating(teamA, ratingExtractor);
		double teamBRating = calculateTeamRating(teamB, ratingExtractor);

		double expectedA = calculateExpectedScore(teamARating, teamBRating);
		double expectedB = calculateExpectedScore(teamBRating, teamARating);

		double actualA = match.getWinner() == TeamSide.TEAM_A ? 1.0 : 0.0;
		double actualB = match.getWinner() == TeamSide.TEAM_B ? 1.0 : 0.0;

		double newTeamARating = calculateNewRating(teamARating, kFactor, actualA, expectedA);
		double newTeamBRating = calculateNewRating(teamBRating, kFactor, actualB, expectedB);

		double deltaA = newTeamARating - teamARating;
		double deltaB = newTeamBRating - teamBRating;

		List<EloRatingChangeCalc> changes = new ArrayList<>();
		changes.addAll(
				applyDeltaToTeam(teamA, deltaA, ratingExtractor, ratingUpdater, match.getWinner() == TeamSide.TEAM_A));
		changes.addAll(
				applyDeltaToTeam(teamB, deltaB, ratingExtractor, ratingUpdater, match.getWinner() == TeamSide.TEAM_B));

		return new EloComputationResult(changes);
	}

	/**
	 * Applies a delta value to the ratings of a team of participants and calculates the changes.
	 * @param team the list of team participants whose ratings will be adjusted
	 * @param delta the change in rating to be applied
	 * @param ratingExtractor a function to extract the current rating of a user
	 * @param ratingUpdater a consumer to update the user's rating; can be null if no update is needed
	 * @param winner a boolean indicating if the team is the winner of the match
	 * @return a list of EloRatingChangeCalc objects representing the rating changes for each participant
	 */
	private List<EloRatingChangeCalc> applyDeltaToTeam(
			List<MatchParticipant> team,
			double delta,
			ToIntFunction<User> ratingExtractor,
			BiConsumer<User, Integer> ratingUpdater,
			boolean winner) {

		List<EloRatingChangeCalc> changes = new ArrayList<>();

		for (MatchParticipant participant : team) {
			User user = participant.getUser();
			int before = ratingExtractor.applyAsInt(user);
			int after = (int) Math.round(before + delta);

			if (ratingUpdater != null) {
				ratingUpdater.accept(user, after);
			}

			changes.add(new EloRatingChangeCalc(user, before, after, after - before, winner));
		}

		return changes;
	}

	/**
	 * Calculates the average rating of a team based on the given participants and rating extraction function.
	 * @param participants the list of match participants whose ratings are to be averaged
	 * @param ratingExtractor a function to extract the rating from a user object
	 * @return the calculated average rating of the team
	 */
	private double calculateTeamRating(List<MatchParticipant> participants, ToIntFunction<User> ratingExtractor) {
		return participants.stream()
				.map(MatchParticipant::getUser)
				.mapToInt(ratingExtractor)
				.average()
				.orElseThrow();
	}

	/**
	 * Retrieves a list of participants from a specific team in a match, sorted by their team positions.
	 * @param match The match object containing participants and team information.
	 * @param teamSide The side of the team (e.g., blue or red) to filter participants by.
	 * @return A list of participants belonging to the specified team, sorted by their positions within the team.
	 */
	private List<MatchParticipant> getParticipantsByTeam(Match match, TeamSide teamSide) {
		return match.getParticipants().stream()
				.filter(participant -> participant.getTeamSide() == teamSide)
				.sorted(Comparator.comparing(MatchParticipant::getTeamPosition))
				.toList();
	}

	/**
	 * Calculates the expected score for a player in an Elo rating system match.
	 * @param playerRating The Elo rating of the player for whom the expected score is being calculated.
	 * @param opponentRating The Elo rating of the opponent.
	 * @return The expected score of the player, ranging between 0.0 and 1.0.
	 */
	public double calculateExpectedScore(double playerRating, double opponentRating) {
		return 1.0 / (1.0 + Math.pow(10.0, (opponentRating - playerRating) / RATING_DIVISOR));
	}

	/**
	 * Calculates a new Elo rating for a player based on the player's current rating, the K-factor, the actual score achieved, and the expected score.
	 * @param currentRating The current Elo rating of the player.
	 * @param kFactor The K-factor, which determines the sensitivity of the rating changes.
	 * @param actualScore The actual score achieved by the player, typically 1.0 for a win, 0.0 for a loss, or 0.5 for a draw.
	 * @param expectedScore The expected score of the player, ranging between 0.0 and 1.0, calculated based on the opponent's rating.
	 * @return The updated Elo rating of the player after the match.
	 */
	public double calculateNewRating(double currentRating, int kFactor, double actualScore, double expectedScore) {
		return currentRating + kFactor * (actualScore - expectedScore);
	}

	/**
	 * Updates the single player Elo rating for the given user.
	 * @param user the user whose single player Elo rating needs to be updated
	 * @param newRating the new Elo rating to set for the user
	 */
	private void updateSingleElo(User user, int newRating) {
		user.setSingleElo(newRating);
	}

	/**
	 * Updates the double Elo rating of the given user to the specified new rating.
	 * @param user the user whose double Elo rating is to be updated
	 * @param newRating the new double Elo rating to be set for the user
	 */
	private void updateDoubleElo(User user, int newRating) {
		user.setDoubleElo(newRating);
	}
}
