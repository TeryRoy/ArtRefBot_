package ru.artref.bot;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ru.artref.room.Room;
import ru.artref.room.Rooms;
import ru.artref.source.Category;
import ru.artref.source.IPhotoData;
import ru.artref.source.IPhotoSource;
import ru.artref.stats.Achievement;
import ru.artref.stats.StatsService;

import java.util.*;
import java.util.concurrent.*;
import java.util.function.Consumer;

public class BotLogic {
    private static final Logger log = LoggerFactory.getLogger(BotLogic.class);

    private static final String ROOM_HELP = """
            Команды комнат:
            /room create — создать комнату
            /room join [код] — войти в комнату
            /room status — статус комнаты и участники
            /room timer [минуты] — задать время (по умолчанию 2 мин., например: /room timer 5)
            /room next [категория] — начать раунд с таймером
            /room skip — пропустить обмен и взять новый референс
            /room leave — выйти""";

    private final IPhotoSource storage;
    private final Rooms rooms;
    private final StatsService stats;
    private final Map<String, ICommand> commands = new HashMap<>();
    private final Map<String, ICommand> roomCommands = new HashMap<>();
    private final Map<Long, String> userNames = new ConcurrentHashMap<>();

    private final ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(2, runnable -> {
        Thread thread = new Thread(runnable, "room-timer");
        thread.setDaemon(true);
        return thread;
    });
    private volatile Consumer<IBotResponse> sender;

    public BotLogic(IPhotoSource storage, Rooms rooms, StatsService stats) {
        this.storage = storage;
        this.rooms = rooms;
        this.stats = stats;
        registerCommands();
    }

    private void registerCommands() {
        register(this::cmdStart, "/start");
        register(this::cmdHelp, "/help");
        register(this::cmdStats, "/stats", "📊 Статистика");
        register((id, args) -> IBotResponse.text(ROOM_HELP), "👥 Скетч-комната");
        register(this::handleRoom, "/room");

        for (Category cat : Category.values()) {
            ICommand refCmd = (id, args) -> getRef(id, cat);
            register(refCmd, cat.getCommand().toLowerCase(), cat.getButton());
        }

        roomCommands.put("create", this::roomCreate);
        roomCommands.put("join", this::roomJoin);
        roomCommands.put("status", this::roomStatus);
        roomCommands.put("info", this::roomStatus);
        roomCommands.put("timer", this::roomTimer);
        roomCommands.put("next", this::roomNext);
        roomCommands.put("skip", this::roomNext);
        roomCommands.put("leave", this::roomLeave);
    }

    private void register(ICommand cmd, String... keys) {
        for (String key : keys) {
            commands.put(key, cmd);
        }
    }

    public void setSender(Consumer<IBotResponse> sender) {
        this.sender = sender;
    }

    public void shutdown() {
        scheduler.shutdownNow();
    }

    public IBotResponse onButton(long chatId, String data) {
        if (data == null) return null;

        if (data.startsWith("ref:")) {
            Category cat = Category.fromId(data.substring(4)).orElse(Category.RANDOM);
            return getRef(chatId, cat);
        }
        if ("room:next".equals(data)) {
            return roomNext(chatId, new String[]{"/room", "next"});
        }
        return null;
    }

    public IBotResponse handleMessage(long chatId, String rawText) {
        return handleMessage(chatId, null, rawText);
    }

    public IBotResponse handleMessage(long chatId, String userName, String rawText) {
        if (userName != null && !userName.isBlank()) {
            userNames.put(chatId, userName);
        }

        if (rawText == null || rawText.isBlank()) {
            return IBotResponse.text("Неправильная команда. Напиши /help.");
        }

        String text = rawText.trim();
        ICommand exact = commands.get(text);
        if (exact != null) {
            return exact.execute(chatId, text.split("\\s+"));
        }

        String[] parts = text.split("\\s+");
        ICommand byPrefix = commands.get(parts[0].toLowerCase());
        if (byPrefix != null) {
            return byPrefix.execute(chatId, parts);
        }

        log.debug("Неизвестная команда от {}: {}", chatId, text);
        return IBotResponse.text("Неправильная команда. Напиши /help.");
    }
    public IBotResponse onPhoto(long chatId, String userName, String fileId) {
        if (userName != null && !userName.isBlank()) {
            userNames.put(chatId, userName);
        }

        Room room = rooms.getForUser(chatId);
        if (room == null) {
            return IBotResponse.text("Чтобы делиться скетчами, сначала войди в комнату (/room create или /room join).");
        }

        Room.ArtSubmitResult res = room.submitArt(chatId);
        if (!res.accepted()) {
            return IBotResponse.text("⏳ Время ещё идёт! Дождись окончания таймера, чтобы обменяться артами.");
        }

        sendBadges(chatId, stats.addArt(chatId));

        String caption = "🖼 Скетч от " + userName + " (" + res.done() + "/" + res.total() + ")";
        IBotResponse nextRound = null;

        if (res.allDone()) {
            log.info("В комнате {} все участники ({}) обменялись артами. Запуск следующего референса.", room.getCode(), res.total());
            nextRound = startRound(room, chatId, res.category());
        }

        return IBotResponse.sendArt(res.recipients(), fileId, caption, nextRound);
    }

    private IBotResponse cmdStart(long chatId, String[] args) {
        return IBotResponse.start("Привет! Я присылаю референсы из закрытого хранилища.\n" +
                "Выбери категорию кнопками ниже или напиши /help.");
    }

    private IBotResponse cmdHelp(long chatId, String[] args) {
        StringBuilder sb = new StringBuilder("Команды:\n");
        for (Category cat : Category.values()) {
            sb.append(cat.getCommand()).append(" — ").append(cat.getPluralTitle().toLowerCase()).append("\n");
        }
        sb.append("/stats — твоя статистика и достижения\n\n").append(ROOM_HELP);
        return IBotResponse.text(sb.toString());
    }

    private IBotResponse cmdStats(long chatId, String[] args) {
        return IBotResponse.text(stats.showStats(chatId));
    }

    private IBotResponse handleRoom(long chatId, String[] parts) {
        if (parts.length < 2) {
            return IBotResponse.text("Напиши: /room create, /room join [код], /room status, /room timer [мин], /room next, /room skip или /room leave");
        }
        ICommand sub = roomCommands.get(parts[1].toLowerCase());
        if (sub == null) {
            return IBotResponse.text("Неизвестная команда комнаты. Напиши /help.");
        }
        return sub.execute(chatId, parts);
    }

    private IBotResponse roomCreate(long chatId, String[] parts) {
        Room room = rooms.create(chatId, userNames.get(chatId));
        sendBadges(chatId, stats.addRoom(chatId));
        return IBotResponse.text("🎨 Комната создана! Код: " + room.getCode() +
                "\nТаймер по умолчанию: " + room.getMinutes() + " мин. (изменить: /room timer [минуты])" +
                "\nВход для друзей: /room join " + room.getCode() +
                "\nНачать рисовать: /room next [категория]");
    }

    private IBotResponse roomJoin(long chatId, String[] parts) {
        if (parts.length < 3) return IBotResponse.text("Укажи код: /room join 1234");
        Room room = rooms.join(chatId, parts[2], userNames.get(chatId));
        if (room == null) return IBotResponse.text("Комната " + parts[2] + " не найдена.");
        sendBadges(chatId, stats.addRoom(chatId));
        return IBotResponse.text("✅ Ты в комнате #" + room.getCode() +
                " (участников: " + room.getUsers().size() + ", таймер: " + room.getMinutes() + " мин.)");
    }

    private IBotResponse roomStatus(long chatId, String[] parts) {
        Room room = rooms.getForUser(chatId);
        if (room == null) return IBotResponse.text("Ты не в комнате. Создай через /room create.");
        return IBotResponse.text(room.getStatusText());
    }

    private IBotResponse roomTimer(long chatId, String[] parts) {
        Room room = rooms.getForUser(chatId);
        if (room == null) return IBotResponse.text("Ты не в комнате. Создай через /room create.");
        if (parts.length < 3) return IBotResponse.text("Укажи время в минутах, например: /room timer 5");
        try {
            int mins = Integer.parseInt(parts[2]);
            if (mins < 1 || mins > 180) {
                return IBotResponse.text("Укажи время от 1 до 180 минут.");
            }
            room.setMinutes(mins);
            return IBotResponse.sendAllText(room.snapshotUsers(),
                    "⏱ Таймер в комнате #" + room.getCode() + " установлен на " + mins + " мин.", null);
        } catch (NumberFormatException e) {
            return IBotResponse.text("Введи целое число минут, например: /room timer 10");
        }
    }

    private IBotResponse roomNext(long chatId, String[] parts) {
        Room room = rooms.getForUser(chatId);
        if (room == null) return IBotResponse.text("Ты не в комнате. Создай через /room create.");
        Category cat = parts.length >= 3
                ? Category.fromId(parts[2]).orElse(null)
                : room.getCategory();
        if (cat == null) {
            return IBotResponse.text("Неизвестная категория: " + parts[2]);
        }
        return startRound(room, chatId, cat);
    }

    private IBotResponse roomLeave(long chatId, String[] parts) {
        return IBotResponse.text(rooms.leave(chatId) ? "Ты вышел из комнаты." : "Ты не в комнате.");
    }

    private IBotResponse startRound(Room room, long userId, Category category) {
        IPhotoData photo = storage.get(userId, category);
        if (photo == null) {
            return IBotResponse.text("В хранилище пусто для категории: " + category.getId());
        }

        int mins = room.getMinutes();
        ScheduledFuture<?> future = scheduler.schedule(
                () -> runTimeUpSafely(room),
                mins,
                TimeUnit.MINUTES
        );
        room.startDraw(category, future);

        List<Long> participants = room.snapshotUsers();
        for (Long id : participants) {
            sendBadges(id, stats.addRef(id, category));
        }

        log.info("Комната {}: запущен раунд на {} мин., категория '{}'", room.getCode(), mins, category.getId());

        return IBotResponse.broadcast(
                participants,
                photo,
                "🎨 Комната #" + room.getCode() + " | Категория: " + category.getTitle() +
                        "\n⏱ Время пошло: " + mins + " мин. Рисуем!",
                "room:next"
        );
    }

    private void runTimeUpSafely(Room room) {
        try {
            timeUp(room);
        } catch (Throwable t) {
            log.error("Ошибка при срабатывании таймера в комнате #{}", room.getCode(), t);
        }
    }

    private void timeUp(Room room) {
        List<Long> participants = room.tryFinishDrawing();
        if (participants.isEmpty()) {
            return;
        }

        int completedMins = room.getRoundMinutes();
        Map<Long, List<Achievement>> unlockedByUser = stats.addMinutesBatch(participants, completedMins);
        unlockedByUser.forEach(this::sendBadges);

        log.info("Комната {}: время истекло ({} мин.), переход в режим обмена артами", room.getCode(), completedMins);

        if (sender != null) {
            sender.accept(IBotResponse.sendAllText(
                    participants,
                    "⏰ Время вышло!\nСкиньте фото своих скетчей в этот чат, чтобы показать остальным в комнате.\n" +
                            "Когда все отправят рисунки, автоматически придёт следующий референс.",
                    "room:skip"
            ));
        }
    }

    private IBotResponse getRef(long chatId, Category category) {
        IPhotoData photo = storage.get(chatId, category);
        if (photo == null) {
            return IBotResponse.text("В закрытом хранилище нет фото для этой категории.");
        }
        sendBadges(chatId, stats.addRef(chatId, category));
        return IBotResponse.photo(photo, category.getTitle(), "ref:" + category.getId());
    }

    private void sendBadges(long chatId, List<Achievement> news) {
        if (news == null || news.isEmpty() || sender == null) return;

        StringBuilder sb = new StringBuilder("🎉 Новое достижение!\n");
        for (Achievement a : news) {
            sb.append("• ").append(a.name).append(" (").append(a.hint).append(")\n");
        }
        sender.accept(IBotResponse.sendAllText(List.of(chatId), sb.toString().trim(), null));
    }
}