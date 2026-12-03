package ru.artref;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import ru.artref.bot.BotLogic;
import ru.artref.bot.BotResponse;
import ru.artref.room.Rooms;
import ru.artref.source.AiGenerator;
import ru.artref.source.LocalStorage;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class BotLogicTest {

    @TempDir
    Path tempDir;

    private BotLogic createLogic() {
        return new BotLogic(
                new LocalStorage(tempDir.toString()),
                new AiGenerator("key"),
                new Rooms()
        );
    }

    @Test
    void testStartAndHelp() {
        BotLogic logic = createLogic();
        assertEquals(BotResponse.Type.START_WITH_KEYBOARD, logic.handleMessage(1L, "/start").getType());
        assertTrue(logic.handleMessage(1L, "/help").getText().contains("/room create"));
    }

    @Test
    void testGenerate() {
        BotLogic logic = createLogic();
        BotResponse res = logic.handleMessage(1L, "/generate дракон");
        assertEquals(BotResponse.Type.PHOTO, res.getType());
        assertFalse(res.getPhoto().isFile());
    }

    @Test
    void testRooms() throws Exception {
        BotLogic logic = createLogic();
        Files.writeString(tempDir.resolve("portrait").resolve("1.jpg"), "img");

        String code = logic.handleMessage(10L, "/room create").getText().replaceAll(".*Код: (\\d{4}).*", "$1");
        assertTrue(logic.handleMessage(20L, "/room join " + code).getText().contains("участников: 2"));

        BotResponse next = logic.handleMessage(10L, "/room next portrait");
        assertEquals(BotResponse.Type.BROADCAST, next.getType());
        assertEquals(2, next.getChatIds().size());
        assertTrue(next.getPhoto().isFile());
    }
}