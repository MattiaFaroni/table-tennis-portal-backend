package com.tabletennis.portal.user.controller;

import com.tabletennis.portal.match.entity.MatchType;
import com.tabletennis.portal.user.dto.*;
import com.tabletennis.portal.user.entity.User;
import com.tabletennis.portal.user.service.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserProfileController {

	private final UserProfileService userProfileService;
	private final UserHeadToHeadService userHeadToHeadService;
	private final UserRatingHistoryService userRatingHistoryService;
	private final UserPeakRatingService userPeakRatingService;
	private final UserRatingChartService userRatingChartService;

	@GetMapping("/me/profile")
	public ResponseEntity<UserProfileResponse> getMyProfile(@AuthenticationPrincipal User currentUser) {
		return ResponseEntity.ok(userProfileService.getMyProfile(currentUser.getUsername()));
	}

	@PostMapping(value = "/me/avatar-file", consumes = "multipart/form-data")
	public ResponseEntity<UserProfileResponse> uploadMyAvatarFile(
			@AuthenticationPrincipal User currentUser, @RequestParam("file") MultipartFile file) {
		return ResponseEntity.ok(userProfileService.uploadAvatarFile(currentUser.getUsername(), file));
	}

	@GetMapping("/{userId}/profile")
	public ResponseEntity<UserProfileResponse> getUserProfile(@PathVariable Long userId) {
		return ResponseEntity.ok(userProfileService.getUserProfile(userId));
	}

	@GetMapping("/{userId}/head-to-head/{opponentId}")
	public ResponseEntity<HeadToHeadResponse> getHeadToHead(@PathVariable Long userId, @PathVariable Long opponentId) {
		return ResponseEntity.ok(userHeadToHeadService.getHeadToHead(userId, opponentId));
	}

	@GetMapping("/me/rating-history")
	public ResponseEntity<RatingHistoryResponse> getMyRatingHistory(
			@AuthenticationPrincipal User currentUser,
			@RequestParam(required = false) MatchType type,
			@RequestParam(required = false) Integer page,
			@RequestParam(required = false) Integer size) {
		return ResponseEntity.ok(
				userRatingHistoryService.getMyRatingHistory(currentUser.getUsername(), type, page, size));
	}

	@GetMapping("/{userId}/rating-history")
	public ResponseEntity<RatingHistoryResponse> getUserRatingHistory(
			@PathVariable Long userId,
			@RequestParam(required = false) MatchType type,
			@RequestParam(required = false) Integer page,
			@RequestParam(required = false) Integer size) {
		return ResponseEntity.ok(userRatingHistoryService.getUserRatingHistory(userId, type, page, size));
	}

	@GetMapping("/me/peak-rating")
	public ResponseEntity<PeakRatingResponse> getMyPeakRating(@AuthenticationPrincipal User currentUser) {
		return ResponseEntity.ok(userPeakRatingService.getMyPeakRating(currentUser.getUsername()));
	}

	@GetMapping("/{userId}/peak-rating")
	public ResponseEntity<PeakRatingResponse> getUserPeakRating(@PathVariable Long userId) {
		return ResponseEntity.ok(userPeakRatingService.getUserPeakRating(userId));
	}

	@GetMapping("/me/rating-chart")
	public ResponseEntity<RatingChartResponse> getMyRatingChart(
			@AuthenticationPrincipal User currentUser, @RequestParam MatchType type) {
		return ResponseEntity.ok(userRatingChartService.getMyRatingChart(currentUser.getUsername(), type));
	}

	@GetMapping("/{userId}/rating-chart")
	public ResponseEntity<RatingChartResponse> getUserRatingChart(
			@PathVariable Long userId, @RequestParam MatchType type) {
		return ResponseEntity.ok(userRatingChartService.getUserRatingChart(userId, type));
	}
}
