package ru.rescuehub.model;

public enum MatchStatus { PENDING("Ожидает проверки"), REJECTED("Отклонено"), CONFIRMED("Подтверждено");
    private final String label;
    MatchStatus(String label) { this.label = label; }
    public String label() { return label; }
    @Override public String toString() { return label; }
}
