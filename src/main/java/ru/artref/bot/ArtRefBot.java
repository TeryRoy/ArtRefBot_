package ru.artref.bot;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.telegram.telegrambots.bots.TelegramLongPollingBot;
import org.telegram.telegrambots.meta.api.methods.AnswerCallbackQuery;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.methods.send.SendPhoto;
import org.telegram.telegrambots.meta.api.objects.CallbackQuery;
import org.telegram.telegrambots.meta.api.objects.InputFile;
import org.telegram.telegrambots.meta.api.objects.PhotoSize;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.api.objects.User;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.InlineKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.ReplyKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.InlineKeyboardButton;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.KeyboardRow;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import ru.artref.source.PhotoData;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class ArtRefBot extends TelegramLongPollingBot {

    private static final Logger log = LoggerFactory.getLogger(ArtRefBot.class);
    private final BotLogic logic;

    public ArtRefBot(BotLogic logic) {
        this.logic = logic;
        this.logic.setSender(this::reply);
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
        if (update.hasCallbackQuery()) {
            CallbackQuery cb = update.getCallbackQuery();
            long chatId = cb.getMessage().getChatId();
            String data = cb.getData();

            try {
                execute(new AnswerCallbackQuery(cb.getId()));
            } catch (TelegramApiException e) {
                log.debug("Не удалось закрыть уведомление кнопки", e);
            }

            log.info("Нажата кнопка от {}: {}", chatId, data);
            BotResponse res = logic.onButton(chatId, data);
            reply(res, chatId);
            return;
        }

        if (!update.hasMessage()) return;

        long chatId = update.getMessage().getChatId();

        if (update.getMessage().hasPhoto()) {
            List<PhotoSize> photos = update.getMessage().getPhoto();
            PhotoSize best = photos.stream()
                    .max(Comparator.comparingInt(PhotoSize::getFileSize))
                    .orElse(photos.get(photos.size() - 1));

            String userName = getUserName(update.getMessage().getFrom());
            log.info("Фото скетча от {} ({})", userName, chatId);

            BotResponse res = logic.onPhoto(chatId, userName, best.getFileId());
            reply(res, chatId);
            return;
        }

        if (!update.getMessage().hasText()) return;

        String text = update.getMessage().getText();
        log.info("Сообщение от {}: {}", chatId, text);

        BotResponse res = logic.handleMessage(chatId, text);
        reply(res, chatId);
    }

    private void reply(BotResponse res) {
        reply(res, 0L);
    }

    private void reply(BotResponse res, long chatId) {
        if (res == null) return;

        switch (res.getType()) {
            case START_WITH_KEYBOARD:
                sendText(chatId, res.getText(), null);
                sendKeyboard(chatId);
                break;
            case PHOTO:
                sendPhoto(chatId, res.getPhoto(), res.getText(), res.getButtonTag());
                break;
            case BROADCAST:
                for (Long id : res.getChatIds()) {
                    sendPhoto(id, res.getPhoto(), res.getText(), res.getButtonTag());
                }
                break;
            case BROADCAST_TEXT:
                for (Long id : res.getChatIds()) {
                    sendText(id, res.getText(), res.getButtonTag());
                }
                break;
            case SHARE_ART:
                if (chatId != 0L) {
                    sendText(chatId, "✅ Скетч отправлен в комнату!", null);
                }
                for (Long id : res.getChatIds()) {
                    sendArt(id, res.getFileId(), res.getText());
                }
                break;
            case TEXT:
            default:
                if (chatId != 0L) {
                    sendText(chatId, res.getText(), res.getButtonTag());
                }
                break;
        }

        if (res.getNext() != null) {
            reply(res.getNext(), chatId);
        }
    }

    private InlineKeyboardMarkup makeButtons(String tag) {
        if (tag == null) return null;

        List<InlineKeyboardButton> row = new ArrayList<>();

        if (tag.startsWith("ref:")) {
            String cat = tag.substring(4);
            InlineKeyboardButton more = new InlineKeyboardButton("➡️ Ещё (" + catName(cat) + ")");
            more.setCallbackData("ref:" + cat);
            row.add(more);

            if (!"random".equals(cat)) {
                InlineKeyboardButton rnd = new InlineKeyboardButton("🎲 Случайный");
                rnd.setCallbackData("ref:random");
                row.add(rnd);
            }
        } else if ("room:next".equals(tag)) {
            InlineKeyboardButton next = new InlineKeyboardButton("⏭ Следующий референс");
            next.setCallbackData("room:next");
            row.add(next);
        } else if ("room:skip".equals(tag)) {
            InlineKeyboardButton skip = new InlineKeyboardButton("⏭ Пропустить обмен");
            skip.setCallbackData("room:next");
            row.add(skip);
        } else {
            return null;
        }

        InlineKeyboardMarkup markup = new InlineKeyboardMarkup();
        markup.setKeyboard(List.of(row));
        return markup;
    }

    private String catName(String cat) {
        return switch (cat) {
            case "portrait" -> "Портрет";
            case "pose" -> "Поза";
            case "landscape" -> "Пейзаж";
            case "animal" -> "Животное";
            default -> "Случайный";
        };
    }

    private String getUserName(User user) {
        if (user == null) return "Художник";
        if (user.getUserName() != null && !user.getUserName().isBlank()) {
            return "@" + user.getUserName();
        }
        return user.getFirstName() != null ? user.getFirstName() : "Художник";
    }

    private void sendText(long chatId, String text, String buttonTag) {
        SendMessage msg = new SendMessage(String.valueOf(chatId), text);
        InlineKeyboardMarkup buttons = makeButtons(buttonTag);
        if (buttons != null) {
            msg.setReplyMarkup(buttons);
        }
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
        r3.add("👥 Скетч-комната");

        KeyboardRow r4 = new KeyboardRow();
        r4.add("📊 Статистика");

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

    private void sendPhoto(long chatId, PhotoData photo, String caption, String buttonTag) {
        if (photo == null) {
            sendText(chatId, "Картинка не найдена.", null);
            return;
        }

        SendPhoto msg = new SendPhoto();
        msg.setChatId(String.valueOf(chatId));
        msg.setCaption(caption);

        InlineKeyboardMarkup buttons = makeButtons(buttonTag);
        if (buttons != null) {
            msg.setReplyMarkup(buttons);
        }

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
            sendText(chatId, "Не удалось отправить картинку.", null);
        }
    }

    private void sendArt(long chatId, String fileId, String caption) {
        SendPhoto msg = new SendPhoto();
        msg.setChatId(String.valueOf(chatId));
        msg.setPhoto(new InputFile(fileId));
        msg.setCaption(caption);
        try {
            execute(msg);
        } catch (TelegramApiException e) {
            log.error("Ошибка пересылки скетча для {}", chatId, e);
        }
    }
}
