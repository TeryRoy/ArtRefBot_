package ru.artref.source;

public interface PhotoSource {
    PhotoData get(long userId, String query);
}