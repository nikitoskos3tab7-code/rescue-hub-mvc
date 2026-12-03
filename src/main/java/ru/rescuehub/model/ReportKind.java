package ru.rescuehub.model;

public enum ReportKind { LOST("Потерялось"), FOUND("Найдено");
    private final String label;
    ReportKind(String label) { this.label = label; }
    public String label() { return label; }
    @Override public String toString() { return label; }
}
