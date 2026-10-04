package com.tabletennis.portal.elo.service;

import java.util.List;

public record EloComputationResult(List<EloRatingChangeCalc> changes) {}
