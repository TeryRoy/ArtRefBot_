package ru.artref.util;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

public class ShuffleBag {

    private final List<String> items = new ArrayList<>();
    private final List<String> remaining = new ArrayList<>();
    private final Random random = new Random();

    public synchronized void setItems(List<String> newItems) {
        this.items.clear();
        this.items.addAll(newItems);
        refill();
    }

    public synchronized String next() {
        if (items.isEmpty()) return null;
        if (remaining.isEmpty()) {
            refill();
        }
        return remaining.remove(remaining.size() - 1);
    }

    private void refill() {
        remaining.clear();
        remaining.addAll(items);
        Collections.shuffle(remaining, random);
    }

    public synchronized boolean isEmpty() {
        return items.isEmpty();
    }
}