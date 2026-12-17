package ru.artref.bot;

import ru.artref.source.PhotoData;

import java.util.Collections;
import java.util.List;

public class BotResponse {
    public enum Type {
        TEXT,
        PHOTO,
        BROADCAST,
        BROADCAST_TEXT,
        SHARE_ART,
        START_WITH_KEYBOARD
    }

    private final Type type;
    private final String text;
    private final PhotoData photo;
    private final String fileId;
    private final List<Long> chatIds;
    private final BotResponse next;
    private final String buttonTag;

    private BotResponse(Type type, String text, PhotoData photo, String fileId, List<Long> chatIds, BotResponse next, String buttonTag) {
        this.type = type;
        this.text = text;
        this.photo = photo;
        this.fileId = fileId;
        this.chatIds = chatIds;
        this.next = next;
        this.buttonTag = buttonTag;
    }

    public static BotResponse text(String text) {
        return new BotResponse(Type.TEXT, text, null, null, Collections.emptyList(), null, null);
    }

    public static BotResponse photo(PhotoData photo, String caption, String buttonTag) {
        return new BotResponse(Type.PHOTO, caption, photo, null, Collections.emptyList(), null, buttonTag);
    }

    public static BotResponse broadcast(List<Long> chatIds, PhotoData photo, String caption, String buttonTag) {
        return new BotResponse(Type.BROADCAST, caption, photo, null, chatIds, null, buttonTag);
    }

    public static BotResponse sendAllText(List<Long> chatIds, String text, String buttonTag) {
        return new BotResponse(Type.BROADCAST_TEXT, text, null, null, chatIds, null, buttonTag);
    }

    public static BotResponse sendArt(List<Long> users, String fileId, String caption, BotResponse next) {
        return new BotResponse(Type.SHARE_ART, caption, null, fileId, users, next, null);
    }

    public static BotResponse start(String greeting) {
        return new BotResponse(Type.START_WITH_KEYBOARD, greeting, null, null, Collections.emptyList(), null, null);
    }

    public Type getType() {
        return type;
    }

    public String getText() {
        return text;
    }

    public PhotoData getPhoto() {
        return photo;
    }

    public String getFileId() {
        return fileId;
    }

    public List<Long> getChatIds() {
        return chatIds;
    }

    public BotResponse getNext() {
        return next;
    }

    public String getButtonTag() {
        return buttonTag;
    }
}