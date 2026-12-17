package ru.artref.room;
import ru.artref.source.Category;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ScheduledFuture;

public class Room {
    public record ArtSubmitResult(
            boolean accepted,
            int done,
            int total,
            boolean allDone,
            List<Long> recipients,
            Category category
    ) {
        public static ArtSubmitResult rejected() {
            return new ArtSubmitResult(false, 0, 0, false, List.of(), Category.RANDOM);
        }
    }

    private final String code;
    private final Set<Long> users = ConcurrentHashMap.newKeySet();
    private final Map<Long, String> userNames = new ConcurrentHashMap<>();
    private final Set<Long> doneUsers = ConcurrentHashMap.newKeySet();

    private volatile RoomState state = RoomState.IDLE;
    private volatile int minutes = 2;
    private volatile int roundMinutes = 2;
    private volatile Category category = Category.RANDOM;
    private volatile ScheduledFuture<?> timer;

    public Room(String code, long creatorId) {
        this(code, creatorId, "Художник #" + creatorId);
    }

    public Room(String code, long creatorId, String creatorName) {
        this.code = code;
        add(creatorId, creatorName);
    }

    public String getCode() {
        return code;
    }

    public synchronized void add(long userId) {
        add(userId, "Художник #" + userId);
    }

    public synchronized void add(long userId, String userName) {
        users.add(userId);
        if (userName != null && !userName.isBlank()) {
            userNames.put(userId, userName);
        } else {
            userNames.putIfAbsent(userId, "Художник #" + userId);
        }
    }

    public synchronized void remove(long userId) {
        users.remove(userId);
        userNames.remove(userId);
        doneUsers.remove(userId);
        if (users.isEmpty()) {
            stopTimer();
        }
    }

    public Set<Long> getUsers() {
        return Collections.unmodifiableSet(users);
    }

    public synchronized List<Long> snapshotUsers() {
        return new ArrayList<>(users);
    }

    public boolean isEmpty() {
        return users.isEmpty();
    }

    public RoomState getState() {
        return state;
    }

    public int getMinutes() {
        return minutes;
    }

    public int getRoundMinutes() {
        return roundMinutes;
    }

    public void setMinutes(int minutes) {
        this.minutes = minutes;
    }

    public Category getCategory() {
        return category;
    }

    public synchronized void startDraw(Category category, ScheduledFuture<?> timer) {
        stopTimer();
        this.category = category;
        this.roundMinutes = this.minutes;
        this.state = RoomState.DRAWING;
        this.doneUsers.clear();
        this.timer = timer;
    }

    public synchronized List<Long> tryFinishDrawing() {
        if (users.isEmpty() || state != RoomState.DRAWING) {
            return Collections.emptyList();
        }
        state = RoomState.SHARING;
        doneUsers.clear();
        return new ArrayList<>(users);
    }

    public synchronized ArtSubmitResult submitArt(long userId) {
        if (state != RoomState.SHARING) {
            return ArtSubmitResult.rejected();
        }
        doneUsers.add(userId);
        int done = doneUsers.size();
        int total = users.size();
        boolean allDone = !users.isEmpty() && doneUsers.containsAll(users);
        List<Long> others = users.stream().filter(id -> id != userId).toList();
        return new ArtSubmitResult(true, done, total, allDone, others, category);
    }

    public synchronized String getStatusText() {
        String stateText = switch (state) {
            case IDLE -> "Ожидание старта";
            case DRAWING -> "Идёт рисование";
            case SHARING -> "Обмен скетчами (" + doneUsers.size() + "/" + users.size() + ")";
        };

        int displayMinutes = (state == RoomState.IDLE) ? minutes : roundMinutes;

        StringBuilder sb = new StringBuilder()
                .append("🎨 Комната #").append(code).append("\n")
                .append("📌 Статус: ").append(stateText).append("\n")
                .append("⏱ Таймер: ").append(displayMinutes).append(" мин. | Категория: ").append(category.getTitle()).append("\n\n")
                .append("👥 Участники (").append(users.size()).append("):\n");

        for (Long id : users) {
            String name = userNames.getOrDefault(id, "Художник #" + id);
            if (state == RoomState.SHARING) {
                String mark = doneUsers.contains(id) ? "✅ " : "⏳ ";
                sb.append("• ").append(mark).append(name).append("\n");
            } else {
                sb.append("• ").append(name).append("\n");
            }
        }
        return sb.toString().trim();
    }

    public synchronized void stopTimer() {
        if (timer != null) {
            timer.cancel(false);
            timer = null;
        }
    }
}