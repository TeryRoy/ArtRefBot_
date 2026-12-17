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
import ru.artref.source.IPhotoSource;
import ru.artref.source.LocalStorage;
import ru.artref.stats.StatsService;

public class Main {
    private static final Logger log = LoggerFactory.getLogger(Main.class);

    public static void main(String[] args) {
        log.info("Запуск бота...");
        if (BotConfig.BOT_TOKEN == null || BotConfig.BOT_TOKEN.isBlank()) {
            log.error("Переменная окружения BOT_TOKEN не задана! Укажите токен бота перед запуском.");
            return;
        }

        try {
            TelegramBotsApi api = new TelegramBotsApi(DefaultBotSession.class);
            IPhotoSource storage = new LocalStorage(BotConfig.STORAGE_PATH);
            Rooms rooms = new Rooms();
            StatsService stats = new StatsService("stats.json");

            BotLogic logic = new BotLogic(storage, rooms, stats);
            Runtime.getRuntime().addShutdownHook(new Thread(logic::shutdown));

            api.registerBot(new ArtRefBot(logic));

            log.info("Бот запущен! Папка хранилища: {}", BotConfig.STORAGE_PATH);
        } catch (TelegramApiException e) {
            log.error("Ошибка запуска бота", e);
        }
    }
}