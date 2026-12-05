package com.ludwici.polyglot.client;

import com.google.gson.JsonParser;
import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Stream;

public final class ResLoader {
    private static final Logger LOGGER = LoggerFactory.getLogger("Polyglot");

    private ResLoader() {
    }

    public static Map<String, String> load(String language) {
        return load(FabricLoader.getInstance().getGameDir().resolve("polyglot"), language);
    }

    static Map<String, String> load(Path root, String language) {
        Map<String, String> translations = new LinkedHashMap<>();

        if (!language.matches("[a-z0-9_]+")) {
            return translations;
        }

        try {
            Files.createDirectories(root);
        } catch (IOException exception) {
            LOGGER.error("Could not create Polyglot directory {}", root, exception);
            return translations;
        }

        Path languageFile = root.resolve(language + ".json");
        if (Files.isRegularFile(languageFile)) {
            readFile(languageFile, translations);
        }

        Path languageDirectory = root.resolve(language);
        if (Files.isDirectory(languageDirectory)) {
            try (Stream<Path> paths = Files.walk(languageDirectory)) {
                paths.filter(Files::isRegularFile)
                        .filter(path -> path.getFileName().toString().toLowerCase(Locale.ROOT).endsWith(".json"))
                        .sorted()
                        .forEach(path -> readFile(path, translations));
            } catch (IOException | RuntimeException exception) {
                LOGGER.error("Could not scan Polyglot directory {}", languageDirectory, exception);
            }
        }

        LOGGER.info("Loaded {} Polyglot translations for {}", translations.size(), language);
        return translations;
    }

    private static void readFile(Path path, Map<String, String> translations) {
        try (var reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            var json = JsonParser.parseReader(reader).getAsJsonObject();
            for (var entry : json.entrySet()) {
                var value = entry.getValue();
                if (!value.isJsonPrimitive() || !value.getAsJsonPrimitive().isString()) {
                    LOGGER.warn("Ignoring non-string Polyglot entry {} in {}", entry.getKey(), path);
                    continue;
                }

                String previous = translations.put(entry.getKey(), value.getAsString());
                if (previous != null) {
                    LOGGER.warn("Duplicate Polyglot key {} in {}", entry.getKey(), path);
                }
            }
        } catch (IOException | RuntimeException exception) {
            LOGGER.error("Could not read Polyglot file {}", path, exception);
        }
    }
}
