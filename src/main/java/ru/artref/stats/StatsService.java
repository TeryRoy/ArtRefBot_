package ru.artref.stats;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ru.artref.source.Category;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;

public class StatsService {
    private static final Logger log = LoggerFactory.getLogger(StatsService.class);
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private final Path file;
    private final Map<Long, UserStats> data = new ConcurrentHashMap<>();

    public StatsService(String path) {
        this.file = Paths.get(path);
        load();
    }

    public synchronized List<Achievement> addRef(long userId, Category category) {
        return update(userId, s -> {
            s.refs++;
            String key = category.getId();
            s.cats.put(key, s.count(key) + 1);
        });
    }

    public synchronized List<Achievement> addRoom(long userId) {
        return update(userId, s -> s.rooms++);
    }

    public synchronized List<Achievement> addArt(long userId) {
        return update(userId, s -> s.arts++);
    }

    public synchronized Map<Long, List<Achievement>> addMinutesBatch(Collection<Long> userIds, int mins) {
        Map<Long, List<Achievement>> result = new LinkedHashMap<>();
        boolean changed = false;

        for (Long userId : userIds) {
            UserStats s = get(userId);
            s.mins += mins;
            List<Achievement> unlocked = check(s);
            if (!unlocked.isEmpty()) {
                result.put(userId, unlocked);
            }
            changed = true;
        }

        if (changed) {
            save();
        }
        return result;
    }

    public synchronized String showStats(long userId) {
        UserStats s = get(userId);
        StringBuilder sb = new StringBuilder("📊 Твоя статистика:\n\n")
                .append("🖼 Всего референсов: ").append(s.refs).append("\n");

        for (Category cat : Category.folders()) {
            sb.append("• ").append(cat.getButton()).append(" (").append(cat.getPluralTitle()).append("): ")
                    .append(s.count(cat)).append("\n");
        }
        sb.append("• ").append(Category.RANDOM.getButton()).append(": ")
                .append(s.count(Category.RANDOM)).append("\n\n");

        sb.append("👥 Входов в комнаты: ").append(s.rooms).append("\n")
                .append("⏳ Минут в комнатах: ").append(s.mins).append("\n")
                .append("🎨 Скетчей отправлено: ").append(s.arts).append("\n\n")
                .append("🏆 Достижения (").append(s.badges.size()).append("/").append(Achievement.values().length).append("):\n");

        for (Achievement a : Achievement.values()) {
            if (s.badges.contains(a.name())) {
                sb.append("✅ ").append(a.name).append(" — ").append(a.hint).append("\n");
            } else {
                sb.append("🔒 Секретное достижение\n");
            }
        }
        return sb.toString().trim();
    }

    private List<Achievement> update(long userId, Consumer<UserStats> action) {
        UserStats s = get(userId);
        action.accept(s);
        List<Achievement> unlocked = check(s);
        save();
        return unlocked;
    }

    private List<Achievement> check(UserStats s) {
        List<Achievement> unlocked = new ArrayList<>();
        for (Achievement a : Achievement.values()) {
            if (a.isUnlocked(s) && s.badges.add(a.name())) {
                unlocked.add(a);
            }
        }
        return unlocked;
    }

    private UserStats get(long userId) {
        return data.computeIfAbsent(userId, id -> new UserStats());
    }

    private void load() {
        if (!Files.exists(file)) return;
        try {
            String json = Files.readString(file);
            var type = new TypeToken<Map<Long, UserStats>>() {}.getType();
            Map<Long, UserStats> loaded = GSON.fromJson(json, type);
            if (loaded != null) {
                data.putAll(loaded);
            }
        } catch (Exception e) {
            log.error("Ошибка загрузки статистики", e);
        }
    }

    private void save() {
        try {
            if (file.getParent() != null) {
                Files.createDirectories(file.getParent());
            }
            Files.writeString(file, GSON.toJson(data));
        } catch (Exception e) {
            log.error("Ошибка сохранения статистики", e);
        }
    }
}