package ru.yandex.practicum;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.*;

public class WordleDictionaryTest {
    private WordleDictionary dictionary;

    @BeforeEach
    void setUp() {
        dictionary = new WordleDictionary();
        dictionary.addAll(Arrays.asList("кот", "дом", "лес"));
    }

    @Test
    void testSize() {
        assertEquals(3, dictionary.size());
    }

    @Test
    void testContainsWord() {
        assertTrue(dictionary.containsWord("кот"));
        assertFalse(dictionary.containsWord("слон"));
    }
}
