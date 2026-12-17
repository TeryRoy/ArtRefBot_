package ru.artref;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import ru.artref.bot.BotLogic;
import ru.artref.bot.BotResponse;
import ru.artref.room.Rooms;
import ru.artref.source.LocalStorage;
import ru.artref.stats.StatsService;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class BotLogicTest {

    @TempDir
    Path tempDir;

    private BotLogic createLogic() {
        return new BotLogic(
                new LocalStorage(tempDir.toString()),
                new Rooms(),
                new StatsService(tempDir.resolve("stats.json").toString())
        );
    }

    @Test
    void testStartAndHelp() {
        BotLogic logic = createLogic();
        assertEquals(BotResponse.Type.START_WITH_KEYBOARD, logic.handleMessage(1L, "/start").getType());
        assertTrue(logic.handleMessage(1L, "/help").getText().contains("/room create"));
    }

    @Test
    void testRooms() throws Exception {
        BotLogic logic = createLogic();
        Files.writeString(tempDir.resolve("portrait").resolve("1.jpg"), "img");

        String code = logic.handleMessage(10L, "/room create").getText().replaceAll("(?s).*Код: (\\d{4}).*", "$1");
        assertTrue(logic.handleMessage(20L, "/room join " + code).getText().contains("участников: 2"));

        BotResponse next = logic.handleMessage(10L, "/room next portrait");
        assertEquals(BotResponse.Type.BROADCAST, next.getType());
        assertEquals(2, next.getChatIds().size());
        assertTrue(next.getPhoto().isFile());
    }

    @Test
    void testTimerAndArtSharing() throws Exception {
        BotLogic logic = createLogic();
        Files.writeString(tempDir.resolve("portrait").resolve("1.jpg"), "img1");

        String code = logic.handleMessage(10L, "/room create").getText().replaceAll("(?s).*Код: (\\d{4}).*", "$1");
        logic.handleMessage(20L, "/room join " + code);

        BotResponse timerResp = logic.handleMessage(10L, "/room timer 3");
        assertEquals(BotResponse.Type.BROADCAST_TEXT, timerResp.getType());
        assertTrue(timerResp.getText().contains("3 мин"));

        BotResponse startResp = logic.handleMessage(10L, "/room next portrait");
        assertEquals(BotResponse.Type.BROADCAST, startResp.getType());

        BotResponse earlyPhoto = logic.onPhoto(10L, "@user1", "file_1");
        assertEquals(BotResponse.Type.TEXT, earlyPhoto.getType());
        assertTrue(earlyPhoto.getText().contains("Время ещё идёт"));
    }

    @Test
    void testStatsAndBadges() throws Exception {
        BotLogic logic = createLogic();
        Files.writeString(tempDir.resolve("pose").resolve("1.jpg"), "img1");

        logic.handleMessage(1L, "/pose");
        String statsText = logic.handleMessage(1L, "/stats").getText();

        assertTrue(statsText.contains("Всего референсов: 1"));
        assertTrue(statsText.contains("Привет, я новенький"));
    }
}