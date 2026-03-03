package ru.yandex.practicum;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.util.Arrays;
import static org.junit.jupiter.api.Assertions.*;

class WordleTest {
    private WordleDictionary dictionary;
    private PrintWriter logger;
    private TestableWordlGame game;

    @BeforeEach
    void setUp() {
        dictionary = new WordleDictionary();
        dictionary.addAll(Arrays.asList("котик", "пакет", "дамба"));
        logger = new PrintWriter(new StringWriter());
        game = new TestableWordlGame(dictionary, logger, "котик"); // фиксируем "котик" как ответ
    }

    @Test
    void testCorrectGuess() {
        try {
            String feedback = game.makeGuess("котик");
            assertEquals("+++++", feedback, "Все буквы должны совпасть на своих местах");
            assertTrue(game.isWon(), "Игра должна быть выиграна после правильного угадывания");
        } catch (WordNotFoundInDictionary e) {
            fail("Слово 'котик' есть в словаре — исключение WordNotFoundInDictionary не должно возникать: " + e.getMessage());
        } catch (InvalidWordException e) {
            fail("Слово 'котик' валидно — исключение InvalidWordException не должно возникать: " + e.getMessage());
        }
    }

    @Test
    void testWrongGuess() {
        try {
            String feedback = game.makeGuess("пакет");
            assertNotEquals("+++++", feedback, "Неправильное слово не должно давать полный успех");
            assertFalse(game.isWon(), "Игра не должна быть выиграна при неверном слове");
        } catch (WordNotFoundInDictionary e) {
            fail("Слово 'пакет' есть в словаре — исключение WordNotFoundInDictionary не должно возникать: " + e.getMessage());
        } catch (InvalidWordException e) {
            fail("Слово 'пакет' валидно (5 русских букв) — исключение InvalidWordException не должно возникать: " + e.getMessage());
        }
    }
}
