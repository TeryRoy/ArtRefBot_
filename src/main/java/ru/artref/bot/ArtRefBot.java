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
import ru.artref.source.Category;
import ru.artref.source.IPhotoData;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class ArtRefBot extends TelegramLongPollingBot implements IResponseSender {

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
            reply(logic.onButton(chatId, data), chatId);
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

            reply(logic.onPhoto(chatId, userName, best.getFileId()), chatId);
            return;
        }

        if (!update.getMessage().hasText()) return;

        String text = update.getMessage().getText();
        String userName = getUserName(update.getMessage().getFrom());
        log.info("Сообщение от {} ({}): {}", userName, chatId, text);

        reply(logic.handleMessage(chatId, userName, text), chatId);
    }

    private void reply(IBotResponse res) {
        reply(res, 0L);
    }

    private void reply(IBotResponse res, long chatId) {
        if (res != null) {
            res.deliver(this, chatId);
        }
    }

    private InlineKeyboardMarkup makeButtons(String tag) {
        if (tag == null) return null;

        List<InlineKeyboardButton> row = new ArrayList<>();

        if (tag.startsWith("ref:")) {
            Category cat = Category.fromId(tag.substring(4)).orElse(Category.RANDOM);
            InlineKeyboardButton more = new InlineKeyboardButton("➡️ Ещё (" + cat.getTitle() + ")");
            more.setCallbackData("ref:" + cat.getId());
            row.add(more);

            if (cat != Category.RANDOM) {
                InlineKeyboardButton rnd = new InlineKeyboardButton(Category.RANDOM.getButton());
                rnd.setCallbackData("ref:" + Category.RANDOM.getId());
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

    private String getUserName(User user) {
        if (user == null) return "Художник";
        if (user.getUserName() != null && !user.getUserName().isBlank()) {
            return "@" + user.getUserName();
        }
        return user.getFirstName() != null ? user.getFirstName() : "Художник";
    }

    @Override
    public void sendText(long chatId, String text, String buttonTag) {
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

    @Override
    public void sendKeyboard(long chatId) {
        ReplyKeyboardMarkup kb = new ReplyKeyboardMarkup();
        kb.setResizeKeyboard(true);

        List<KeyboardRow> rows = new ArrayList<>();
        KeyboardRow current = new KeyboardRow();
        for (Category cat : Category.values()) {
            current.add(cat.getButton());
            if (current.size() == 2) {
                rows.add(current);
                current = new KeyboardRow();
            }
        }
        current.add("👥 Скетч-комната");
        rows.add(current);

        KeyboardRow statsRow = new KeyboardRow();
        statsRow.add("📊 Статистика");
        rows.add(statsRow);

        kb.setKeyboard(rows);

        SendMessage msg = new SendMessage(String.valueOf(chatId), "Выбери категорию:");
        msg.setReplyMarkup(kb);

        try {
            execute(msg);
        } catch (TelegramApiException e) {
            log.error("Ошибка отправки клавиатуры для {}", chatId, e);
        }
    }

    @Override
    public void sendPhoto(long chatId, IPhotoData photo, String caption, String buttonTag) {
        if (photo == null) {
            sendText(chatId, "Картинка не найдена.", null);
            return;
        }

        SendPhoto msg = new SendPhoto();
        msg.setChatId(String.valueOf(chatId));
        msg.setCaption(caption);
        msg.setPhoto(photo.toInputFile());

        InlineKeyboardMarkup buttons = makeButtons(buttonTag);
        if (buttons != null) {
            msg.setReplyMarkup(buttons);
        }

        try {
            execute(msg);
            log.info("Фото отправлено для {}", chatId);
        } catch (Exception e) {
            log.error("Ошибка отправки фото для {}", chatId, e);
            sendText(chatId, "Не удалось отправить картинку.", null);
        }
    }

    @Override
    public void sendArt(long chatId, String fileId, String caption) {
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