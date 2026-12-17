package ru.artref.stats;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class StatsService {
    private static final Logger log = LoggerFactory.getLogger(StatsService.class);
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private final Path file;
    private final Map<Long, UserStats> data = new ConcurrentHashMap<>();

    public StatsService(String path) {
        this.file = Paths.get(path);
        load();
    }

    public synchronized List<Achievement> addRef(long userId, String cat) {
        UserStats s = get(userId);
        s.refs++;
        String key = cat.toLowerCase();
        s.cats.put(key, s.count(key) + 1);
        List<Achievement> news = check(s);
        save();
        return news;
    }

    public synchronized List<Achievement> addRoom(long userId) {
        UserStats s = get(userId);
        s.rooms++;
        List<Achievement> news = check(s);
        save();
        return news;
    }

    public synchronized List<Achievement> addMins(long userId, int mins) {
        UserStats s = get(userId);
        s.mins += mins;
        List<Achievement> news = check(s);
        save();
        return news;
    }

    public synchronized List<Achievement> addArt(long userId) {
        UserStats s = get(userId);
        s.arts++;
        List<Achievement> news = check(s);
        save();
        return news;
    }

    public synchronized String showStats(long userId) {
        UserStats s = get(userId);
        String text = "📊 Твоя статистика:\n\n" +
                "🖼 Всего референсов: " + s.refs + "\n" +
                "• 👤 Портреты: " + s.count("portrait") + "\n" +
                "• 🧍 Позы: " + s.count("pose") + "\n" +
                "• 🏞 Пейзажи: " + s.count("landscape") + "\n" +
                "• 🐾 Животные: " + s.count("animal") + "\n" +
                "• 🎲 Случайные: " + s.count("random") + "\n\n" +
                "👥 Входов в комнаты: " + s.rooms + "\n" +
                "⏳ Минут в комнатах: " + s.mins + "\n" +
                "🎨 Скетчей отправлено: " + s.arts + "\n\n" +
                "🏆 Достижения (" + s.badges.size() + "/" + Achievement.values().length + "):\n";

        StringBuilder sb = new StringBuilder(text);
        for (Achievement a : Achievement.values()) {
            if (s.badges.contains(a.name())) {
                sb.append("✅ ").append(a.name).append(" — ").append(a.hint).append("\n");
            } else {
                sb.append("🔒 Секретное достижение\n");
            }
        }
        return sb.toString().trim();
    }

    private List<Achievement> check(UserStats s) {
        List<Achievement> news = new ArrayList<>();
        give(s, news, Achievement.NEWBIE, s.refs >= 1);
        give(s, news, Achievement.MORE, s.refs >= 50);
        give(s, news, Achievement.BOSS, s.refs >= 200);

        give(s, news, Achievement.PORTRAIT, s.count("portrait") >= 20);
        give(s, news, Achievement.ANATOMY, s.count("pose") >= 20);
        give(s, news, Achievement.LANDSCAPE, s.count("landscape") >= 20);
        give(s, news, Achievement.ANIMAL, s.count("animal") >= 20);

        boolean all4 = s.count("portrait") >= 5 && s.count("pose") >= 5
                && s.count("landscape") >= 5 && s.count("animal") >= 5;
        give(s, news, Achievement.UNIVERSAL, all4);

        give(s, news, Achievement.COMPANY, s.rooms >= 1);
        give(s, news, Achievement.ZEN, s.mins >= 60);
        give(s, news, Achievement.SHOW_ART, s.arts >= 10);
        return news;
    }

    private void give(UserStats s, List<Achievement> news, Achievement a, boolean ok) {
        if (ok && s.badges.add(a.name())) {
            news.add(a);
        }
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
