package ru.artref.bot;

public class BotConfig {
    public static final String BOT_USERNAME = System.getenv().getOrDefault("BOT_USERNAME", "ArtRefBot");
    public static final String BOT_TOKEN = System.getenv("BOT_TOKEN");
    public static final String POLLINATIONS_API_KEY = System.getenv("POLLINATIONS_API_KEY");
    public static final String STORAGE_PATH = System.getenv().getOrDefault("STORAGE_PATH", "./secure_refs");
}