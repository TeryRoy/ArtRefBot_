package ru.artref.room;

import java.util.Collections;
import java.util.Set;
import java.util.TimerTask;
import java.util.concurrent.ConcurrentHashMap;

public class Room {
    private final String code;
    private final Set<Long> users = ConcurrentHashMap.newKeySet();
    private final Set<Long> doneUsers = ConcurrentHashMap.newKeySet();

    private volatile RoomState state = RoomState.IDLE;
    private volatile int minutes = 2;
    private volatile String category = "random";
    private volatile TimerTask timer;

    public Room(String code, long creatorId) {
        this.code = code;
        this.users.add(creatorId);
    }

    public String getCode() {
        return code;
    }

    public synchronized void add(long userId) {
        users.add(userId);
    }

    public synchronized void remove(long userId) {
        users.remove(userId);
        doneUsers.remove(userId);
        if (users.isEmpty()) {
            stopTimer();
        }
    }

    public Set<Long> getUsers() {
        return Collections.unmodifiableSet(users);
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

    public void setMinutes(int minutes) {
        this.minutes = minutes;
    }

    public String getCategory() {
        return category;
    }

    public synchronized void startDraw(String category, TimerTask timer) {
        stopTimer();
        this.category = category;
        this.state = RoomState.DRAWING;
        this.doneUsers.clear();
        this.timer = timer;
    }

    public synchronized void startShare() {
        this.state = RoomState.SHARING;
        this.doneUsers.clear();
    }

    public synchronized void markDone(long userId) {
        doneUsers.add(userId);
    }

    public synchronized boolean isAllDone() {
        return !users.isEmpty() && doneUsers.containsAll(users);
    }

    public int getDoneCount() {
        return doneUsers.size();
    }

    public synchronized void stopTimer() {
        if (timer != null) {
            timer.cancel();
            timer = null;
        }
    }
}