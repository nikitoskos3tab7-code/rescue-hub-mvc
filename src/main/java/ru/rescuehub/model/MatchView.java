package ru.rescuehub.model;

public record MatchView(Match match, Report lost, Report found, MatchScore score) { }
