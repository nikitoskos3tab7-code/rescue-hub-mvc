package ru.rescuehub.model;

public enum ReportStatus { OPEN("Активно"), RESOLVED("Найдено"), ARCHIVED("Архив");
    private final String label;
    ReportStatus(String label) { this.label = label; }
    public String label() { return label; }
    @Override public String toString() { return label; }
}
