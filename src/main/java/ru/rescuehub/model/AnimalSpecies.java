package ru.rescuehub.model;

public enum AnimalSpecies { DOG("Собака"), CAT("Кошка"), OTHER("Другое");
    private final String label;
    AnimalSpecies(String label) { this.label = label; }
    public String label() { return label; }
    @Override public String toString() { return label; }
}
