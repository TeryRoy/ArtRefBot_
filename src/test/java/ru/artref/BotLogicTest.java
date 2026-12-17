package ru.artref;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import ru.artref.bot.BotLogic;
import ru.artref.bot.IBotResponse;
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
        try {
            assertInstanceOf(IBotResponse.StartResponse.class, logic.handleMessage(1L, "/start"));
            IBotResponse help = logic.handleMessage(1L, "/help");
            assertInstanceOf(IBotResponse.TextResponse.class, help);
            assertTrue(((IBotResponse.TextResponse) help).text().contains("/room create"));
        } finally {
            logic.shutdown();
        }
    }

    @Test
    void testRoomsAndStatus() throws Exception {
        BotLogic logic = createLogic();
        try {
            Files.writeString(tempDir.resolve("portrait").resolve("1.jpg"), "img");

            IBotResponse create = logic.handleMessage(10L, "@artist1", "/room create");
            String code = ((IBotResponse.TextResponse) create).text().replaceAll("(?s).*Код: (\\d{4}).*", "$1");

            IBotResponse join = logic.handleMessage(20L, "@artist2", "/room join " + code);
            assertTrue(((IBotResponse.TextResponse) join).text().contains("участников: 2"));

            IBotResponse next = logic.handleMessage(10L, "@artist1", "/room next portrait");
            assertInstanceOf(IBotResponse.BroadcastPhotoResponse.class, next);
            IBotResponse.BroadcastPhotoResponse broadcast = (IBotResponse.BroadcastPhotoResponse) next;
            assertEquals(2, broadcast.chatIds().size());
            assertNotNull(broadcast.photo());

            IBotResponse statusResp = logic.handleMessage(10L, "@artist1", "/room status");
            assertInstanceOf(IBotResponse.TextResponse.class, statusResp);
            String statusText = ((IBotResponse.TextResponse) statusResp).text();
            assertTrue(statusText.contains("Идёт рисование"));
            assertTrue(statusText.contains("@artist1"));
            assertTrue(statusText.contains("@artist2"));
        } finally {
            logic.shutdown();
        }
    }

    @Test
    void testTimerAndArtSharing() throws Exception {
        BotLogic logic = createLogic();
        try {
            Files.writeString(tempDir.resolve("portrait").resolve("1.jpg"), "img1");

            IBotResponse create = logic.handleMessage(10L, "/room create");
            String code = ((IBotResponse.TextResponse) create).text().replaceAll("(?s).*Код: (\\d{4}).*", "$1");
            logic.handleMessage(20L, "/room join " + code);

            IBotResponse timerResp = logic.handleMessage(10L, "/room timer 3");
            assertInstanceOf(IBotResponse.BroadcastTextResponse.class, timerResp);
            assertTrue(((IBotResponse.BroadcastTextResponse) timerResp).text().contains("3 мин"));

            IBotResponse startResp = logic.handleMessage(10L, "/room next portrait");
            assertInstanceOf(IBotResponse.BroadcastPhotoResponse.class, startResp);

            IBotResponse earlyPhoto = logic.onPhoto(10L, "@user1", "file_1");
            assertInstanceOf(IBotResponse.TextResponse.class, earlyPhoto);
            assertTrue(((IBotResponse.TextResponse) earlyPhoto).text().contains("Время ещё идёт"));

            logic.handleMessage(10L, "/room skip");
            IBotResponse statsResp = logic.handleMessage(10L, "/stats");
            assertTrue(((IBotResponse.TextResponse) statsResp).text().contains("Минут в комнатах: 0"));
        } finally {
            logic.shutdown();
        }
    }

    @Test
    void testStatsAndBadges() throws Exception {
        BotLogic logic = createLogic();
        try {
            Files.writeString(tempDir.resolve("pose").resolve("1.jpg"), "img1");

            logic.handleMessage(1L, "/pose");
            IBotResponse statsResp = logic.handleMessage(1L, "/stats");
            String statsText = ((IBotResponse.TextResponse) statsResp).text();

            assertTrue(statsText.contains("Всего референсов: 1"));
            assertTrue(statsText.contains("Привет, я новенький"));
        } finally {
            logic.shutdown();
        }
    }
}