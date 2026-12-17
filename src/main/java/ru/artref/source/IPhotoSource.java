package ru.artref.source;
public interface IPhotoSource {
    IPhotoData get(long userId, Category category);
}