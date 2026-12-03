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
import ru.artref.source.AiGenerator;
import ru.artref.source.LocalStorage;
import ru.artref.source.PhotoSource;

public class Main {
    private static final Logger log = LoggerFactory.getLogger(Main.class);

    public static void main(String[] args) {
        log.info("Запуск бота...");
        try {
            TelegramBotsApi api = new TelegramBotsApi(DefaultBotSession.class);
            PhotoSource storage = new LocalStorage(BotConfig.STORAGE_PATH);
            PhotoSource ai = new AiGenerator(BotConfig.POLLINATIONS_API_KEY);
            Rooms rooms = new Rooms();

            BotLogic logic = new BotLogic(storage, ai, rooms);
            api.registerBot(new ArtRefBot(logic));

            log.info("Бот запущен! Папка хранилища: {}", BotConfig.STORAGE_PATH);
        } catch (TelegramApiException e) {
            log.error("Ошибка запуска бота", e);
        }
    }
}