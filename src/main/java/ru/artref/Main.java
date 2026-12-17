package ru.artref;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.telegram.telegrambots.meta.TelegramBotsApi;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.updatesreceivers.DefaultBotSession;
import ru.artref.bot.ArtRefBot;
import ru.artref.bot.BotConfig;
import ru.artref.bot.BotLogic;
import ru.artref.room.Rooms;
import ru.artref.source.LocalStorage;
import ru.artref.source.PhotoSource;
import ru.artref.stats.StatsService;

public class Main {
    private static final Logger log = LoggerFactory.getLogger(Main.class);

    public static void main(String[] args) {
        log.info("Запуск бота...");
        try {
            TelegramBotsApi api = new TelegramBotsApi(DefaultBotSession.class);
            PhotoSource storage = new LocalStorage(BotConfig.STORAGE_PATH);
            Rooms rooms = new Rooms();
            StatsService stats = new StatsService("stats.json");

            BotLogic logic = new BotLogic(storage, rooms, stats);
            api.registerBot(new ArtRefBot(logic));

            log.info("Бот запущен! Папка хранилища: {}", BotConfig.STORAGE_PATH);
        } catch (TelegramApiException e) {
            log.error("Ошибка запуска бота", e);
        }
    }
}