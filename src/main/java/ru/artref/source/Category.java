package ru.artref.source;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

public enum Category {
    RANDOM("/random", "🎲 Случайный", "Случайный референс", "Случайные", false),
    PORTRAIT("/portrait", "👤 Портрет", "Портрет", "Портреты", true),
    POSE("/pose", "🧍 Поза", "Поза", "Позы", true),
    LANDSCAPE("/landscape", "🏞 Пейзаж", "Пейзаж", "Пейзажи", true),
    ANIMAL("/animal", "🐾 Животное", "Животное", "Животные", true);

    private final String command;
    private final String button;
    private final String title;
    private final String pluralTitle;
    private final boolean folder;

    Category(String command, String button, String title, String pluralTitle, boolean folder) {
        this.command = command;
        this.button = button;
        this.title = title;
        this.pluralTitle = pluralTitle;
        this.folder = folder;
    }

    public String getId() {
        return name().toLowerCase();
    }

    public String getCommand() {
        return command;
    }

    public String getButton() {
        return button;
    }

    public String getTitle() {
        return title;
    }

    public String getPluralTitle() {
        return pluralTitle;
    }

    public boolean isFolder() {
        return folder;
    }

    public static List<Category> folders() {
        return Arrays.stream(values()).filter(Category::isFolder).toList();
    }

    public static Optional<Category> fromId(String id) {
        if (id == null || id.isBlank()) return Optional.empty();
        String norm = id.trim().toLowerCase();
        return Arrays.stream(values()).filter(c -> c.getId().equals(norm)).findFirst();
    }

    public static Optional<Category> fromInput(String input) {
        if (input == null || input.isBlank()) return Optional.empty();
        String norm = input.trim();
        return Arrays.stream(values())
                .filter(c -> c.command.equalsIgnoreCase(norm) || c.button.equals(norm))
                .findFirst();
    }
}