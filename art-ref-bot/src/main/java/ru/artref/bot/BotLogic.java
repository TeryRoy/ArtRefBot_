package ru.artref.bot;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ru.artref.source.PhotoData;
import ru.artref.source.PhotoSource;
import ru.artref.room.Room;
import ru.artref.room.Rooms;

import java.util.ArrayList;

public class BotLogic {
    private static final Logger log = LoggerFactory.getLogger(BotLogic.class);

    private final PhotoSource storage;
    private final PhotoSource ai;
    private final Rooms rooms;

    public BotLogic(PhotoSource storage, PhotoSource ai, Rooms rooms) {
        this.storage = storage;
        this.ai = ai;
        this.rooms = rooms;
    }

    public BotResponse handleMessage(long chatId, String rawText) {
        if (rawText == null || rawText.isBlank()) {
            return BotResponse.text("Неправильная команда. Напиши /help.");
        }

        String text = rawText.trim();

        if (text.startsWith("/generate")) {
            String prompt = text.replaceFirst("/generate", "").trim();
            if (prompt.isEmpty()) {
                return BotResponse.text("Напиши, что нарисовать. Например: /generate кот в космосе");
            }
            PhotoData photo = ai.get(chatId, prompt);
            return photo != null
                    ? BotResponse.photo(photo, "Сгенерировано по запросу: " + prompt)
                    : BotResponse.text("Не удалось создать картинку. Попробуй еще раз.");
        }

        if (text.startsWith("/room")) {
            return handleRoom(chatId, text);
        }

        switch (text) {
            case "/start":
                return BotResponse.start("Привет! Я присылаю референсы из закрытого хранилища.\n" +
                        "Выбери категорию кнопками ниже или напиши /help.");

            case "/help":
                return BotResponse.text("Команды:\n" +
                        "/random — случайный референс\n" +
                        "/portrait — портреты\n" +
                        "/pose — позы\n" +
                        "/landscape — пейзажи\n" +
                        "/animal — животные\n" +
                        "/generate [текст] — генерация картинки\n\n" +
                        "Скетч-комнаты:\n" +
                        "/room create — создать комнату\n" +
                        "/room join [код] — войти в комнату\n" +
                        "/room next [категория] — референс всем в комнате\n" +
                        "/room leave — выйти");

            case "/random":
            case "🎲 Случайный":
                return getRef(chatId, "random", "Случайный референс");

            case "/portrait":
            case "👤 Портрет":
                return getRef(chatId, "portrait", "Портрет");

            case "/pose":
            case "🧍 Поза":
                return getRef(chatId, "pose", "Поза");

            case "/landscape":
            case "🏞 Пейзаж":
                return getRef(chatId, "landscape", "Пейзаж");

            case "/animal":
            case "🐾 Животное":
                return getRef(chatId, "animal", "Животное");

            case "🎨 Сгенерировать":
                return BotResponse.text("Напиши команду:\n/generate дракон над горами");

            case "👥 Скетч-комната":
                return BotResponse.text("Команды комнат:\n" +
                        "/room create — создать\n" +
                        "/room join [код] — войти\n" +
                        "/room next — новый референс всем");

            default:
                log.debug("Неизвестная команда от {}: {}", chatId, text);
                return BotResponse.text("Неправильная команда. Напиши /help.");
        }
    }

    private BotResponse handleRoom(long chatId, String text) {
        String[] parts = text.split("\\s+");
        if (parts.length < 2) {
            return BotResponse.text("Напиши: /room create, /room join [код], /room next или /room leave");
        }

        switch (parts[1].toLowerCase()) {
            case "create": {
                Room room = rooms.create(chatId);
                return BotResponse.text("🎨 Комната создана! Код: " + room.getCode() +
                        "\nВход для друзей: /room join " + room.getCode() +
                        "\nРаздать референс всем: /room next");
            }
            case "join": {
                if (parts.length < 3) return BotResponse.text("Укажи код: /room join 1234");
                Room room = rooms.join(chatId, parts[2]);
                if (room == null) return BotResponse.text("Комната " + parts[2] + " не найдена.");
                return BotResponse.text("✅ Ты в комнате #" + room.getCode() + " (участников: " + room.getUsers().size() + ")");
            }
            case "next": {
                Room room = rooms.getForUser(chatId);
                if (room == null) return BotResponse.text("Ты не в комнате. Создай через /room create.");
                String cat = parts.length >= 3 ? parts[2].toLowerCase() : "random";
                PhotoData photo = storage.get(chatId, cat);
                if (photo == null) return BotResponse.text("В хранилище пусто для категории: " + cat);
                return BotResponse.broadcast(new ArrayList<>(room.getUsers()), photo,
                        "🎨 Комната #" + room.getCode() + " | Категория: " + cat);
            }
            case "leave": {
                return BotResponse.text(rooms.leave(chatId) ? "Ты вышел из комнаты." : "Ты не в комнате.");
            }
            default:
                return BotResponse.text("Неизвестная команда. Напиши /help.");
        }
    }

    private BotResponse getRef(long chatId, String category, String caption) {
        PhotoData photo = storage.get(chatId, category);
        return photo != null
                ? BotResponse.photo(photo, caption)
                : BotResponse.text("В закрытом хранилище нет фото для этой категории.");
    }
}