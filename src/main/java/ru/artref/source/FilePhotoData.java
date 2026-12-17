package ru.artref.source;
import org.telegram.telegrambots.meta.api.objects.InputFile;
import java.nio.file.Path;

public record FilePhotoData(Path file) implements IPhotoData {
    @Override
    public InputFile toInputFile() {
        return new InputFile(file.toFile(), file.getFileName().toString());
    }
}