package ru.artref.bot;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.telegram.telegrambots.bots.TelegramLongPollingBot;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.methods.send.SendPhoto;
import org.telegram.telegrambots.meta.api.objects.InputFile;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.ReplyKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.KeyboardRow;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import ru.artref.source.PhotoData;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

public class ArtRefBot extends TelegramLongPollingBot {

    private static final Logger log = LoggerFactory.getLogger(ArtRefBot.class);
    private final BotLogic logic;

    public ArtRefBot(BotLogic logic) {
        this.logic = logic;
    }

    @Override
    public String getBotUsername() {
        return BotConfig.BOT_USERNAME;
    }

    @Override
    public String getBotToken() {
        return BotConfig.BOT_TOKEN;
    }

    @Override
    public void onUpdateReceived(Update update) {
        if (!update.hasMessage() || !update.getMessage().hasText()) return;

        String text = update.getMessage().getText();
        long chatId = update.getMessage().getChatId();
        log.info("Сообщение от {}: {}", chatId, text);

        if (text.trim().startsWith("/generate") && !text.trim().equals("/generate")) {
            sendText(chatId, "Генерирую картинку...");
        }

        BotResponse res = logic.handleMessage(chatId, text);

        switch (res.getType()) {
            case START_WITH_KEYBOARD:
                sendText(chatId, res.getText());
                sendKeyboard(chatId);
                break;
            case PHOTO:
                sendPhoto(chatId, res.getPhoto(), res.getText());
                break;
            case BROADCAST:
                for (Long id : res.getChatIds()) {
                    sendPhoto(id, res.getPhoto(), res.getText());
                }
                break;
            case TEXT:
            default:
                sendText(chatId, res.getText());
                break;
        }
    }

    private void sendText(long chatId, String text) {
        SendMessage msg = new SendMessage(String.valueOf(chatId), text);
        try {
            execute(msg);
        } catch (TelegramApiException e) {
            log.error("Ошибка отправки текста для {}", chatId, e);
        }
    }

    private void sendKeyboard(long chatId) {
        ReplyKeyboardMarkup kb = new ReplyKeyboardMarkup();
        kb.setResizeKeyboard(true);

        List<KeyboardRow> rows = new ArrayList<>();
        KeyboardRow r1 = new KeyboardRow();
        r1.add("🎲 Случайный");
        r1.add("👤 Портрет");

        KeyboardRow r2 = new KeyboardRow();
        r2.add("🧍 Поза");
        r2.add("🏞 Пейзаж");

        KeyboardRow r3 = new KeyboardRow();
        r3.add("🐾 Животное");
        r3.add("🎨 Сгенерировать");

        KeyboardRow r4 = new KeyboardRow();
        r4.add("👥 Скетч-комната");

        rows.add(r1);
        rows.add(r2);
        rows.add(r3);
        rows.add(r4);
        kb.setKeyboard(rows);

        SendMessage msg = new SendMessage(String.valueOf(chatId), "Выбери категорию:");
        msg.setReplyMarkup(kb);

        try {
            execute(msg);
        } catch (TelegramApiException e) {
            log.error("Ошибка отправки клавиатуры для {}", chatId, e);
        }
    }

    private void sendPhoto(long chatId, PhotoData photo, String caption) {
        if (photo == null) {
            sendText(chatId, "Картинка не найдена.");
            return;
        }

        SendPhoto msg = new SendPhoto();
        msg.setChatId(String.valueOf(chatId));
        msg.setCaption(caption);

        try {
            if (photo.isFile()) {
                try (InputStream is = photo.getStream()) {
                    msg.setPhoto(new InputFile(is, photo.getName()));
                    execute(msg);
                }
            } else {
                msg.setPhoto(new InputFile(photo.getUrl()));
                execute(msg);
            }
            log.info("Фото отправлено для {}", chatId);
        } catch (Exception e) {
            log.error("Ошибка отправки фото для {}", chatId, e);
            sendText(chatId, "Не удалось отправить картинку.");
        }
    }
}