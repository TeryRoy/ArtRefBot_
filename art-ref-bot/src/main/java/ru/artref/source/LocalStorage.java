package ru.artref.source;

import ru.artref.util.ShuffleBag;

import java.io.IOException;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class LocalStorage extends BaseSource {

    private static final Set<String> EXTENSIONS = Set.of(".jpg", ".jpeg", ".png", ".webp", ".jfif");
    private final Path rootDir;
    private final Map<String, ShuffleBag> bags = new ConcurrentHashMap<>();

    public LocalStorage(String path) {
        this.rootDir = Paths.get(path).toAbsolutePath().normalize();
        initFolders();
    }

    private void initFolders() {
        try {
            Files.createDirectories(rootDir);
            for (String cat : List.of("portrait", "pose", "landscape", "animal")) {
                Files.createDirectories(rootDir.resolve(cat));
            }
            log.info("Закрытое хранилище готово: {}", rootDir);
        } catch (IOException e) {
            log.error("Ошибка создания папок хранилища", e);
        }
    }

    @Override
    protected PhotoData fetch(long userId, String category) {
        String key = userId + ":" + category;
        ShuffleBag bag = bags.computeIfAbsent(key, k -> new ShuffleBag());

        if (bag.isEmpty()) {
            List<String> files = findFiles(category);
            if (files.isEmpty()) {
                log.warn("Нет фото в категории '{}'", category);
                return null;
            }
            bag.setItems(files);
        }

        String nextFile = bag.next();
        if (nextFile == null) return null;

        Path path = Paths.get(nextFile).toAbsolutePath().normalize();
        if (!path.startsWith(rootDir) || !Files.isRegularFile(path)) {
            log.error("Доступ запрещен или файл не найден: {}", path);
            return null;
        }

        return PhotoData.ofFile(path);
    }

    private List<String> findFiles(String category) {
        if ("random".equalsIgnoreCase(category)) {
            return scan(rootDir, 2);
        }
        Path dir = rootDir.resolve(category).normalize();
        if (!dir.startsWith(rootDir)) {
            log.warn("Небезопасное имя категории: {}", category);
            return Collections.emptyList();
        }
        return scan(dir, 1);
    }

    private List<String> scan(Path dir, int depth) {
        if (!Files.isDirectory(dir)) return Collections.emptyList();
        try (Stream<Path> stream = Files.walk(dir, depth)) {
            return stream
                    .filter(Files::isRegularFile)
                    .filter(this::isImage)
                    .map(Path::toString)
                    .collect(Collectors.toList());
        } catch (IOException e) {
            log.error("Ошибка чтения папки {}", dir, e);
            return Collections.emptyList();
        }
    }

    private boolean isImage(Path path) {
        String name = path.getFileName().toString().toLowerCase();
        return EXTENSIONS.stream().anyMatch(name::endsWith);
    }
}