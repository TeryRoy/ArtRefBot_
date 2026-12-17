package ru.artref.stats;

import ru.artref.source.Category;

import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;

public class UserStats {
    public int refs = 0;
    public Map<String, Integer> cats = new HashMap<>();
    public int rooms = 0;
    public int mins = 0;
    public int arts = 0;
    public Set<String> badges = new LinkedHashSet<>();

    public int count(Category category) {
        return count(category.getId());
    }

    public int count(String cat) {
        return cats.getOrDefault(cat, 0);
    }
}