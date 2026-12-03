package ru.rescuehub.model;

public record ReportFilter(ReportKind kind, String query, District district,
                           AnimalSpecies species, ReportStatus status, boolean newestFirst) { }
