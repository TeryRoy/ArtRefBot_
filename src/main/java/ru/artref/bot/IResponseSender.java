package ru.artref.bot;
import ru.artref.source.IPhotoData;
import java.util.List;

public interface IResponseSender {
    void sendText(long chatId, String text, String buttonTag);
    void sendKeyboard(long chatId);
    void sendPhoto(long chatId, IPhotoData photo, String caption, String buttonTag);
    void sendArt(long chatId, String fileId, String caption);

    default void sendAllText(List<Long> chatIds, String text, String buttonTag) {
        for (Long id : chatIds) {
            sendText(id, text, buttonTag);
        }
    }
    default void sendAllPhoto(List<Long> chatIds, IPhotoData photo, String caption, String buttonTag) {
        for (Long id : chatIds) {
            sendPhoto(id, photo, caption, buttonTag);
        }
    }
}