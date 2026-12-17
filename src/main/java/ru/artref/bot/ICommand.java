package ru.artref.bot;
@FunctionalInterface
public interface ICommand {
    IBotResponse execute(long chatId, String[] args);
}