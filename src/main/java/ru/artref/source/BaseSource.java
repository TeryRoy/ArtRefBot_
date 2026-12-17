package ru.artref.source;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public abstract class BaseSource implements IPhotoSource {
    protected final Logger log = LoggerFactory.getLogger(getClass());

    @Override
    public final IPhotoData get(long userId, Category category) {
        if (category == null) {
            log.warn("Пустая категория от user={}", userId);
            return null;
        }
        log.info("Запрос фото: user={}, category='{}'", userId, category.getId());
        return fetch(userId, category);
    }

    protected abstract IPhotoData fetch(long userId, Category category);
}