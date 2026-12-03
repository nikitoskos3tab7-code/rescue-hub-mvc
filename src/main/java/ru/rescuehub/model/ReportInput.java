package ru.rescuehub.model;

import java.time.LocalDate;

public record ReportInput(Long id, ReportKind kind, AnimalSpecies species, AnimalSize size,
                          AnimalColor color, District district, LocalDate eventDate,
                          String description, String contact) { }
