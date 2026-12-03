package ru.artref.room;

import java.util.Collections;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public class Room {
    private final String code;
    private final Set<Long> users = ConcurrentHashMap.newKeySet();

    public Room(String code, long creatorId) {
        this.code = code;
        this.users.add(creatorId);
    }

    public String getCode() {
        return code;
    }

    public void add(long userId) {
        users.add(userId);
    }

    public void remove(long userId) {
        users.remove(userId);
    }

    public Set<Long> getUsers() {
        return Collections.unmodifiableSet(users);
    }

    public boolean isEmpty() {
        return users.isEmpty();
    }
}