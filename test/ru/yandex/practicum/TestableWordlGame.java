package ru.yandex.practicum;

import java.io.PrintWriter;

public class TestableWordlGame extends WordleGame {

    public TestableWordlGame(WordleDictionary dictionary, PrintWriter logger, String answer) {
        super(dictionary, logger);
        setAnswer(answer);
    }
}
