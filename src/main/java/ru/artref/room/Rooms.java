package ru.artref.room;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.ConcurrentHashMap;

public class Rooms {
    private static final Logger log = LoggerFactory.getLogger(Rooms.class);
    private final Map<String, Room> byCode = new ConcurrentHashMap<>();
    private final Map<Long, String> userRoom = new ConcurrentHashMap<>();
    private final Random random = new Random();

    public Room create(long userId) {
        return create(userId, null);
    }

    public Room create(long userId, String userName) {
        leave(userId);
        String code;
        do {
            code = String.valueOf(1000 + random.nextInt(9000));
        } while (byCode.containsKey(code));

        Room room = new Room(code, userId, userName);
        byCode.put(code, room);
        userRoom.put(userId, code);
        log.info("User {} ({}) создал комнату {}", userId, userName, code);
        return room;
    }

    public Room join(long userId, String code) {
        return join(userId, code, null);
    }

    public Room join(long userId, String code, String userName) {
        Room room = byCode.get(code);
        if (room == null) return null;

        leave(userId);
        room.add(userId, userName);
        userRoom.put(userId, code);
        log.info("User {} ({}) вошел в комнату {}", userId, userName, code);
        return room;
    }

    public Room getForUser(long userId) {
        String code = userRoom.get(userId);
        return code == null ? null : byCode.get(code);
    }

    public boolean leave(long userId) {
        String code = userRoom.remove(userId);
        if (code == null) return false;

        Room room = byCode.get(code);
        if (room != null) {
            room.remove(userId);
            log.info("User {} вышел из комнаты {}", userId, code);
            if (room.isEmpty()) {
                byCode.remove(code);
                log.info("Пустая комната {} удалена", code);
            }
        }
        return true;
    }
}