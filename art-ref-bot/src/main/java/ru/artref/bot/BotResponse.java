package ru.artref.bot;

import ru.artref.source.PhotoData;

import java.util.Collections;
import java.util.List;

public class BotResponse {
    public enum Type {
        TEXT,
        PHOTO,
        BROADCAST,
        START_WITH_KEYBOARD
    }

    private final Type type;
    private final String text;
    private final PhotoData photo;
    private final List<Long> chatIds;

    private BotResponse(Type type, String text, PhotoData photo, List<Long> chatIds) {
        this.type = type;
        this.text = text;
        this.photo = photo;
        this.chatIds = chatIds;
    }

    public static BotResponse text(String text) {
        return new BotResponse(Type.TEXT, text, null, Collections.emptyList());
    }

    public static BotResponse photo(PhotoData photo, String caption) {
        return new BotResponse(Type.PHOTO, caption, photo, Collections.emptyList());
    }

    public static BotResponse broadcast(List<Long> chatIds, PhotoData photo, String caption) {
        return new BotResponse(Type.BROADCAST, caption, photo, chatIds);
    }

    public static BotResponse start(String greeting) {
        return new BotResponse(Type.START_WITH_KEYBOARD, greeting, null, Collections.emptyList());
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

    public List<Long> getChatIds() {
        return chatIds;
    }
}