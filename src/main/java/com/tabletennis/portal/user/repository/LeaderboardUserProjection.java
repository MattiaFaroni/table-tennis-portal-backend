package com.tabletennis.portal.user.repository;

public interface LeaderboardUserProjection {

	Long getUserId();

	String getUsername();

	String getAvatar();

	Double getRating();

	Integer getWeeklySingleRank();

	Integer getWeeklyDoubleRank();

	long getCurrentRank();

	long getPreviousRank();

	long getMatchesWon();

	long getMatchesLost();
}
