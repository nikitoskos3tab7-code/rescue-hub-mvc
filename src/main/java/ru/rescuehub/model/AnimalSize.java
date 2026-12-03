package ru.rescuehub.model;

public enum AnimalSize { SMALL("Маленький"), MEDIUM("Средний"), LARGE("Крупный");
    private final String label;
    AnimalSize(String label) { this.label = label; }
    public String label() { return label; }
    @Override public String toString() { return label; }
}
