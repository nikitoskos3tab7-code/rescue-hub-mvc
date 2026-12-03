package ru.rescuehub.model;

import java.time.LocalDateTime;

public record Match(long id, long lostId, long foundId, int score, MatchStatus status,
                    LocalDateTime createdAt, LocalDateTime decidedAt) { }
