package ru.artref.bot;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ru.artref.room.Room;
import ru.artref.room.RoomState;
import ru.artref.room.Rooms;
import ru.artref.source.PhotoData;
import ru.artref.source.PhotoSource;
import ru.artref.stats.Achievement;
import ru.artref.stats.StatsService;

import java.util.ArrayList;
import java.util.List;
import java.util.Timer;
import java.util.TimerTask;
import java.util.function.Consumer;

public class BotLogic {
    private static final Logger log = LoggerFactory.getLogger(BotLogic.class);

    private final PhotoSource storage;
    private final Rooms rooms;
    private final StatsService stats;
    private final Timer timer = new Timer("room-timer", true);
    private volatile Consumer<BotResponse> sender;

    public BotLogic(PhotoSource storage, Rooms rooms, StatsService stats) {
        this.storage = storage;
        this.rooms = rooms;
        this.stats = stats;
    }

    public void setSender(Consumer<BotResponse> sender) {
        this.sender = sender;
    }

    public BotResponse onButton(long chatId, String data) {
        if (data == null) return null;

        if (data.startsWith("ref:")) {
            return handleMessage(chatId, "/" + data.substring(4));
        }
        if ("room:next".equals(data)) {
            return handleMessage(chatId, "/room next");
        }
        return null;
    }

    public BotResponse handleMessage(long chatId, String rawText) {
        if (rawText == null || rawText.isBlank()) {
            return BotResponse.text("Неправильная команда. Напиши /help.");
        }

        String text = rawText.trim();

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
                        "/stats — твоя статистика и достижения\n\n" +
                        "Скетч-комнаты:\n" +
                        "/room create — создать комнату\n" +
                        "/room join [код] — войти в комнату\n" +
                        "/room timer [минуты] — задать время таймера\n" +
                        "/room next [категория] — начать раунд с таймером\n" +
                        "/room skip — пропустить обмен и взять новый референс\n" +
                        "/room leave — выйти");

            case "/stats":
            case "📊 Статистика":
                return BotResponse.text(stats.showStats(chatId));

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

            case "👥 Скетч-комната":
                return BotResponse.text("Команды комнат:\n" +
                        "/room create — создать\n" +
                        "/room join [код] — войти\n" +
                        "/room timer [минуты] — задать время (по умолчанию 2 мин., например: /room timer 5)\n" +
                        "/room next [категория] — запустить раунд\n" +
                        "/room skip — пропустить обмен артами\n" +
                        "/room leave — выйти");

            default:
                log.debug("Неизвестная команда от {}: {}", chatId, text);
                return BotResponse.text("Неправильная команда. Напиши /help.");
        }
    }

    public BotResponse onPhoto(long chatId, String userName, String fileId) {
        Room room = rooms.getForUser(chatId);
        if (room == null) {
            return BotResponse.text("Чтобы делиться скетчами, сначала войди в комнату (/room create или /room join).");
        }

        if (room.getState() != RoomState.SHARING) {
            return BotResponse.text("⏳ Время ещё идёт! Дождись окончания таймера, чтобы обменяться артами.");
        }

        synchronized (room) {
            if (room.getState() != RoomState.SHARING) {
                return BotResponse.text("Раунд уже перешёл к следующему референсу.");
            }

            room.markDone(chatId);
            sendBadges(chatId, stats.addArt(chatId));

            int done = room.getDoneCount();
            int total = room.getUsers().size();

            List<Long> others = new ArrayList<>();
            for (Long id : room.getUsers()) {
                if (id != chatId) {
                    others.add(id);
                }
            }

            String caption = "🖼 Скетч от " + userName + " (" + done + "/" + total + ")";
            BotResponse nextRound = null;

            if (room.isAllDone()) {
                log.info("В комнате {} все участники ({}) обменялись артами. Запуск следующего референса.", room.getCode(), total);
                nextRound = startRound(room, chatId, room.getCategory());
            }

            return BotResponse.sendArt(others, fileId, caption, nextRound);
        }
    }
    private BotResponse handleRoom(long chatId, String text) {
        String[] parts = text.split("\\s+");
        if (parts.length < 2) {
            return BotResponse.text("Напиши: /room create, /room join [код], /room timer [мин], /room next, /room skip или /room leave");
        }

        switch (parts[1].toLowerCase()) {
            case "create": {
                Room room = rooms.create(chatId);
                sendBadges(chatId, stats.addRoom(chatId));
                return BotResponse.text("🎨 Комната создана! Код: " + room.getCode() +
                        "\nТаймер по умолчанию: " + room.getMinutes() + " мин. (изменить: /room timer [минуты])" +
                        "\nВход для друзей: /room join " + room.getCode() +
                        "\nНачать рисовать: /room next [категория]");
            }
            case "join": {
                if (parts.length < 3) return BotResponse.text("Укажи код: /room join 1234");
                Room room = rooms.join(chatId, parts[2]);
                if (room == null) return BotResponse.text("Комната " + parts[2] + " не найдена.");
                sendBadges(chatId, stats.addRoom(chatId));
                return BotResponse.text("✅ Ты в комнате #" + room.getCode() +
                        " (участников: " + room.getUsers().size() + ", таймер: " + room.getMinutes() + " мин.)");
            }
            case "timer": {
                Room room = rooms.getForUser(chatId);
                if (room == null) return BotResponse.text("Ты не в комнате. Создай через /room create.");
                if (parts.length < 3) return BotResponse.text("Укажи время в минутах, например: /room timer 5");
                try {
                    int mins = Integer.parseInt(parts[2]);
                    if (mins < 1 || mins > 180) {
                        return BotResponse.text("Укажи время от 1 до 180 минут.");
                    }
                    room.setMinutes(mins);
                    return BotResponse.sendAllText(new ArrayList<>(room.getUsers()),
                            "⏱ Таймер в комнате #" + room.getCode() + " установлен на " + mins + " мин.", null);
                } catch (NumberFormatException e) {
                    return BotResponse.text("Введи целое число минут, например: /room timer 10");
                }
            }
            case "next":
            case "skip": {
                Room room = rooms.getForUser(chatId);
                if (room == null) return BotResponse.text("Ты не в комнате. Создай через /room create.");
                String cat = parts.length >= 3 ? parts[2].toLowerCase() : room.getCategory();
                return startRound(room, chatId, cat);
            }
            case "leave": {
                return BotResponse.text(rooms.leave(chatId) ? "Ты вышел из комнаты." : "Ты не в комнате.");
            }
            default:
                return BotResponse.text("Неизвестная команда. Напиши /help.");
        }
    }

    private BotResponse startRound(Room room, long userId, String category) {
        PhotoData photo = storage.get(userId, category);
        if (photo == null) {
            return BotResponse.text("В хранилище пусто для категории: " + category);
        }

        int mins = room.getMinutes();
        TimerTask task = new TimerTask() {
            @Override
            public void run() {
                timeUp(room);
            }
        };

        room.startDraw(category, task);
        timer.schedule(task, mins * 60_000L);

        for (Long id : room.getUsers()) {
            sendBadges(id, stats.addRef(id, category));
            sendBadges(id, stats.addMins(id, mins));
        }

        log.info("Комната {}: запущен раунд на {} мин., категория '{}'", room.getCode(), mins, category);

        return BotResponse.broadcast(
                new ArrayList<>(room.getUsers()),
                photo,
                "🎨 Комната #" + room.getCode() + " | Категория: " + category +
                        "\n⏱ Время пошло: " + mins + " мин. Рисуем!",
                "room:next"
        );
    }

    private void timeUp(Room room) {
        if (room.isEmpty() || room.getState() != RoomState.DRAWING) {
            return;
        }
        room.startShare();
        log.info("Комната {}: время истекло, переход в режим обмена артами", room.getCode());

        if (sender != null) {
            sender.accept(BotResponse.sendAllText(
                    new ArrayList<>(room.getUsers()),
                    "⏰ Время вышло!\nСкиньте фото своих скетчей в этот чат, чтобы показать остальным в комнате.\n" +
                            "Когда все отправят рисунки, автоматически придёт следующий референс.",
                    "room:skip"
            ));
        }
    }

    private BotResponse getRef(long chatId, String category, String caption) {
        PhotoData photo = storage.get(chatId, category);
        if (photo == null) {
            return BotResponse.text("В закрытом хранилище нет фото для этой категории.");
        }
        sendBadges(chatId, stats.addRef(chatId, category));
        return BotResponse.photo(photo, caption, "ref:" + category);
    }

    private void sendBadges(long chatId, List<Achievement> news) {
        if (news == null || news.isEmpty() || sender == null) return;

        StringBuilder sb = new StringBuilder("🎉 Новое достижение!\n");
        for (Achievement a : news) {
            sb.append("• ").append(a.name).append(" (").append(a.hint).append(")\n");
        }
        sender.accept(BotResponse.sendAllText(List.of(chatId), sb.toString().trim(), null));
    }
}