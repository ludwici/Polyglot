package com.ludwici.polyglot.client;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class ResLoaderTest {

    @TempDir
    Path root;

    @Test
    void loadsNestedTranslationsAndLegacyFile() throws Exception {
        Files.writeString(root.resolve("ru_ru.json"), """
                {"test.legacy":"Старый ключ","test.override":"Старое значение"}
                """);
        Path nested = Files.createDirectories(root.resolve("ru_ru/handcrafted"));
        Files.writeString(nested.resolve("tooltips.json"), """
                {"tooltip.handcrafted.shift_description":"Удерживайте SHIFT для подробностей","test.override":"Новое значение","item.test.example.polyglot.desc1":"Original_&_Перевод"}
                """);

        Map<String, String> result = ResLoader.load(root, "ru_ru");
        assertEquals("Удерживайте SHIFT для подробностей", result.get("tooltip.handcrafted.shift_description"));
        assertEquals("Старый ключ", result.get("test.legacy"));
        assertEquals("Новое значение", result.get("test.override"));
        assertEquals("Original_&_Перевод", result.get("item.test.example.polyglot.desc1"));
    }

    @Test
    void reloadsEditsAndDoesNotLeakAcrossLanguages() throws Exception {
        Path file = root.resolve("ru_ru.json");
        Files.writeString(file, """
                {"test.key":"Первый перевод"}
                """);
        Files.writeString(root.resolve("uk_ua.json"), """
                {"test.key":"Український переклад"}
                """);

        assertEquals("Первый перевод", ResLoader.load(root, "ru_ru").get("test.key"));
        assertEquals("Український переклад", ResLoader.load(root, "uk_ua").get("test.key"));
        assertTrue(ResLoader.load(root, "en_us").isEmpty());
        Files.writeString(file, """
                {"test.key":"Второй перевод"}
                """);
        assertEquals("Второй перевод", ResLoader.load(root, "ru_ru").get("test.key"));
        Files.delete(file);
        assertTrue(ResLoader.load(root, "ru_ru").isEmpty());
    }

    @Test
    void ignoresInvalidFilesAndEntries() throws Exception {
        Path nested = Files.createDirectories(root.resolve("ru_ru"));
        Files.writeString(nested.resolve("broken.json"), "{broken");
        Files.writeString(nested.resolve("ignored.txt"), """
                {"ignored":"value"}
                """);
        Files.writeString(nested.resolve("valid.json"), """
                {"test.valid":"Перевод","test.invalid":42,"test.null":null}
                """);

        assertEquals(Map.of("test.valid", "Перевод"), ResLoader.load(root, "ru_ru"));
    }
}
