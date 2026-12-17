package ru.artref.bot;
import ru.artref.source.IPhotoData;
import java.util.List;

public sealed interface IBotResponse permits
        IBotResponse.TextResponse,
        IBotResponse.PhotoResponse,
        IBotResponse.BroadcastPhotoResponse,
        IBotResponse.BroadcastTextResponse,
        IBotResponse.ShareArtResponse,
        IBotResponse.StartResponse,
        IBotResponse.ChainResponse {

    void deliver(IResponseSender sender, long chatId);

    default IBotResponse andThen(IBotResponse next) {
        return next == null ? this : new ChainResponse(this, next);
    }

    static IBotResponse text(String text) {
        return new TextResponse(text, null);
    }

    static IBotResponse text(String text, String buttonTag) {
        return new TextResponse(text, buttonTag);
    }

    static IBotResponse photo(IPhotoData photo, String caption, String buttonTag) {
        return new PhotoResponse(photo, caption, buttonTag);
    }

    static IBotResponse broadcast(List<Long> chatIds, IPhotoData photo, String caption, String buttonTag) {
        return new BroadcastPhotoResponse(List.copyOf(chatIds), photo, caption, buttonTag);
    }

    static IBotResponse sendAllText(List<Long> chatIds, String text, String buttonTag) {
        return new BroadcastTextResponse(List.copyOf(chatIds), text, buttonTag);
    }

    static IBotResponse sendArt(List<Long> users, String fileId, String caption, IBotResponse next) {
        IBotResponse art = new ShareArtResponse(List.copyOf(users), fileId, caption);
        return art.andThen(next);
    }

    static IBotResponse start(String greeting) {
        return new StartResponse(greeting);
    }

    record TextResponse(String text, String buttonTag) implements IBotResponse {
        @Override
        public void deliver(IResponseSender sender, long chatId) {
            if (chatId != 0L) {
                sender.sendText(chatId, text, buttonTag);
            }
        }
    }

    record PhotoResponse(IPhotoData photo, String caption, String buttonTag) implements IBotResponse {
        @Override
        public void deliver(IResponseSender sender, long chatId) {
            if (chatId != 0L) {
                sender.sendPhoto(chatId, photo, caption, buttonTag);
            }
        }
    }

    record BroadcastPhotoResponse(List<Long> chatIds, IPhotoData photo, String caption, String buttonTag) implements IBotResponse {
        @Override
        public void deliver(IResponseSender sender, long chatId) {
            sender.sendAllPhoto(chatIds, photo, caption, buttonTag);
        }
    }

    record BroadcastTextResponse(List<Long> chatIds, String text, String buttonTag) implements IBotResponse {
        @Override
        public void deliver(IResponseSender sender, long chatId) {
            sender.sendAllText(chatIds, text, buttonTag);
        }
    }

    record ShareArtResponse(List<Long> recipients, String fileId, String caption) implements IBotResponse {
        @Override
        public void deliver(IResponseSender sender, long chatId) {
            if (chatId != 0L) {
                sender.sendText(chatId, "✅ Скетч отправлен в комнату!", null);
            }
            for (Long id : recipients) {
                sender.sendArt(id, fileId, caption);
            }
        }
    }

    record StartResponse(String greeting) implements IBotResponse {
        @Override
        public void deliver(IResponseSender sender, long chatId) {
            if (chatId != 0L) {
                sender.sendText(chatId, greeting, null);
                sender.sendKeyboard(chatId);
            }
        }
    }

    record ChainResponse(IBotResponse first, IBotResponse second) implements IBotResponse {
        @Override
        public void deliver(IResponseSender sender, long chatId) {
            first.deliver(sender, chatId);
            second.deliver(sender, chatId);
        }
    }
}