package ru.artref.source;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public abstract class BaseSource implements PhotoSource {
    protected final Logger log = LoggerFactory.getLogger(getClass());

    @Override
    public final PhotoData get(long userId, String query) {
        if (query == null || query.isBlank()) {
            log.warn("Пустой запрос от user={}", userId);
            return null;
        }
        log.info("Запрос фото: user={}, query='{}'", userId, query.trim());
        return fetch(userId, query.trim());
    }

    protected abstract PhotoData fetch(long userId, String query);
}
