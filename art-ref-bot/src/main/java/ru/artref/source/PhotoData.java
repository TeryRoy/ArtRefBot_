package ru.artref.source;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;

public class PhotoData {
    private final String url;
    private final Path file;
    private final byte[] bytes;

    private PhotoData(String url, Path file, byte[] bytes) {
        this.url = url;
        this.file = file;
        this.bytes = bytes;
    }

    public static PhotoData ofUrl(String url) {
        return new PhotoData(url, null, null);
    }

    public static PhotoData ofFile(Path file) {
        return new PhotoData(null, file, null);
    }

    public static PhotoData ofBytes(byte[] bytes) {
        return new PhotoData(null, null, bytes);
    }

    public boolean isFile() {
        return file != null || bytes != null;
    }

    public String getUrl() {
        return url;
    }

    public InputStream getStream() throws Exception {
        if (bytes != null) {
            return new ByteArrayInputStream(bytes);
        }
        return Files.newInputStream(file);
    }

    public String getName() {
        return file != null ? file.getFileName().toString() : "ai_generated.jpg";
    }
}