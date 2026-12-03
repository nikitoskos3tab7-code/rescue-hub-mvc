package ru.rescuehub.model;

public record MatchScore(int districtPoints, int colorPoints, int datePoints,
                         int sizePoints, int total) { }
