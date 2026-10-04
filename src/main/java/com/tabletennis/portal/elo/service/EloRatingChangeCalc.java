package com.tabletennis.portal.elo.service;

import com.tabletennis.portal.user.entity.User;

public record EloRatingChangeCalc(User user, int ratingBefore, int ratingAfter, int ratingDelta, boolean winner) {}
