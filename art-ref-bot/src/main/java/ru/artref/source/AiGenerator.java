package ru.artref.source;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

public class AiGenerator extends BaseSource {

    private static final String BASE_URL = "https://pollinations.ai";
    private final String apiKey;

    public AiGenerator(String apiKey) {
        this.apiKey = apiKey;
    }

    @Override
    protected PhotoData fetch(long userId, String prompt) {
        String encoded = URLEncoder.encode(prompt, StandardCharsets.UTF_8);
        String url = BASE_URL + encoded
                + "?nologo=true&width=1024&height=1024&seed=" + System.currentTimeMillis();

        if (apiKey != null && !apiKey.isEmpty()) {
            url += "&key=" + apiKey;
        }
        return PhotoData.ofUrl(url);
    }
}