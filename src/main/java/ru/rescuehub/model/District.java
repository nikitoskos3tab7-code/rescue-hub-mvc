package ru.rescuehub.model;

public enum District { CENTER("Центральный"), NORTH("Северный"), SOUTH("Южный"), EAST("Восточный"), WEST("Западный");
    private final String label;
    District(String label) { this.label = label; }
    public String label() { return label; }
    @Override public String toString() { return label; }
}
