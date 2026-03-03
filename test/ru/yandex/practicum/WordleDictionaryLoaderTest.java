package ru.yandex.practicum;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class WordleDictionaryLoaderTest {
    private WordleDictionaryLoader loader;

    @BeforeEach
    void setUp() {
        loader = new WordleDictionaryLoader(null);
    }

    @Test
    void testNormalizeWord() {
        assertEquals("елка", loader.normalizeWord("ЁЛКА"));
        assertEquals("елка", loader.normalizeWord("Ёлка"));
        assertEquals("", loader.normalizeWord(null));
        assertEquals("", loader.normalizeWord(""));
    }

    @Test
    void testIsValidWord() {
        assertTrue(loader.isValidWord("котик"));
        assertTrue(loader.isValidWord("астра"));
        assertTrue(loader.isValidWord("книга"));

        assertFalse(loader.isValidWord("кот"));
        assertFalse(loader.isValidWord("слоник"));
        assertFalse(loader.isValidWord("12345"));
        assertFalse(loader.isValidWord(""));
        assertFalse(loader.isValidWord("abcde"));
        assertFalse(loader.isValidWord("ст0л"));
        assertFalse(loader.isValidWord("ёжик"));
    }
}
