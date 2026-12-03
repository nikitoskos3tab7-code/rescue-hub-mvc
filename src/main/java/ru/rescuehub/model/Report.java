package ru.rescuehub.model;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record Report(long id, ReportKind kind, AnimalSpecies species, AnimalSize size,
                     AnimalColor color, District district, LocalDate eventDate,
                     String description, String contact, ReportStatus status,
                     LocalDateTime createdAt) { }
