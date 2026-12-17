package ru.artref.stats;

import ru.artref.source.Category;

import java.util.function.Predicate;

public enum Achievement {
    NEWBIE("✏️ Привет, я новенький", "Открыть первый референс", s -> s.refs >= 1),
    MORE("🎨 Дальше-больше", "Просмотреть 50 референсов", s -> s.refs >= 50),
    BOSS("🏆 Просто Босс, просто Начальник", "Просмотреть 200 референсов", s -> s.refs >= 200),
    PORTRAIT("👤 Портретист", "20 референсов в категории «Портреты»", s -> s.count(Category.PORTRAIT) >= 20),
    ANATOMY("🧍 Анатомист", "20 референсов в категории «Позы»", s -> s.count(Category.POSE) >= 20),
    LANDSCAPE("🏞 Пейзажист", "20 референсов в категории «Пейзажи»", s -> s.count(Category.LANDSCAPE) >= 20),
    ANIMAL("🐾 Анималист", "20 референсов в категории «Животные»", s -> s.count(Category.ANIMAL) >= 20),
    UNIVERSAL("🌈 Универсал", "Минимум по 5 референсов в каждой из 4 категорий", s -> Category.folders().stream().allMatch(c -> s.count(c) >= 5)),
    COMPANY("👥 В компании веселее", "Впервые создать или войти в скетч-комнату", s -> s.rooms >= 1),
    ZEN("⏳ В дзене", "Провести 60 минут за рисованием в комнатах", s -> s.mins >= 60),
    SHOW_ART("🖼 Ребята, как вам?", "Отправить 10 скетчей в обмен после таймера", s -> s.arts >= 10);

    public final String name;
    public final String hint;
    private final Predicate<UserStats> condition;

    Achievement(String name, String hint, Predicate<UserStats> condition) {
        this.name = name;
        this.hint = hint;
        this.condition = condition;
    }

    public boolean isUnlocked(UserStats stats) {
        return condition.test(stats);
    }
}