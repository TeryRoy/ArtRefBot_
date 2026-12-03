package ru.artref.source;

import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;

public class PhotoData {
    private final String url;
    private final Path file;

    private PhotoData(String url, Path file) {
        this.url = url;
        this.file = file;
    }

    public static PhotoData ofUrl(String url) {
        return new PhotoData(url, null);
    }

    public static PhotoData ofFile(Path file) {
        return new PhotoData(null, file);
    }

    public boolean isFile() {
        return file != null;
    }

    public String getUrl() {
        return url;
    }

    public InputStream getStream() throws Exception {
        return Files.newInputStream(file);
    }

    public String getName() {
        return file.getFileName().toString();
    }
}