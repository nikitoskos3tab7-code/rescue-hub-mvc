package ru.rescuehub.service;

import ru.rescuehub.model.*;
import java.time.temporal.ChronoUnit;
import java.util.Optional;

/** Чистое правило предметной области: баллы отражают совпавшие признаки, а не вероятность. */
public final class MatchScorer {
    public static final int THRESHOLD = 50;
    private MatchScorer() { }

    public static Optional<MatchScore> score(Report lost, Report found) {
        if (!eligible(lost, found)) return Optional.empty();
        long days = ChronoUnit.DAYS.between(lost.eventDate(), found.eventDate());
        int district = lost.district() == found.district() ? 35 : 0;
        int color = lost.color() == found.color() ? 30 : 0;
        int date = days <= 7 ? 20 : 0;
        int size = lost.size() == found.size() ? 15 : 0;
        return Optional.of(new MatchScore(district, color, date, size, district + color + date + size));
    }

    public static boolean eligible(Report lost, Report found) {
        return lost != null && found != null
                && lost.kind() == ReportKind.LOST && found.kind() == ReportKind.FOUND
                && lost.status() == ReportStatus.OPEN && found.status() == ReportStatus.OPEN
                && lost.species() == found.species()
                && !found.eventDate().isBefore(lost.eventDate());
    }
}
