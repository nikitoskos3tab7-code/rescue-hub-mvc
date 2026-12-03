package ru.rescuehub.model;

public enum AnimalColor { BLACK("Чёрный"), WHITE("Белый"), GRAY("Серый"), BROWN("Коричневый"), MIXED("Пёстрый"), OTHER("Другой");
    private final String label;
    AnimalColor(String label) { this.label = label; }
    public String label() { return label; }
    @Override public String toString() { return label; }
}
