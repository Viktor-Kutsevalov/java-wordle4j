package ru.yandex.practicum;

import java.io.PrintWriter;
import java.util.Scanner;

public class WordleGameStarter {
    private final PrintWriter logger;

    public WordleGameStarter(PrintWriter logger) {
        this.logger = logger;
    }

    public static String normalizeInput(String input) {
        if (input == null || input.isEmpty()) {
            return "";
        }
        return input.trim().toLowerCase().replace("ё", "е");
    }


    public void start(WordleGame game) {
        try (Scanner scanner = new Scanner(System.in)) {
            System.out.println("Добро пожаловать в Wordle!");
            System.out.println("У вас есть 6 попыток, чтобы угадать слово из 5 букв.");
            System.out.println("Правила:");
            System.out.println("- '-' — буквы нет в слове");
            System.out.println("- '+' — буква есть и на правильной позиции");
            System.out.println("- '^' — буква есть, но не на своём месте");
            System.out.println("Для подсказки нажмите Enter без ввода слова");

            while (!game.isGameOver()) {
                System.out.print("\nВведите слово (" + game.getRemainingAttempts() + " попыток осталось): ");
                String input = normalizeInput(scanner.nextLine());

                if (input.isEmpty()) {
                    String hint = game.getHint();
                    System.out.println("Подсказка: " + hint);
                    continue;
                }

                try {
                    String feedback = game.makeGuess(input);
                    System.out.println("Результат: " + feedback);

                    if (game.isWon()) {
                        System.out.println("Поздравляем! Вы угадали слово за " + game.getSteps() + " попыток!");
                        break;
                    }
                } catch (InvalidWordException | WordNotFoundInDictionary e) {
                    System.out.println("Ошибка: " + e.getMessage());
                } catch (Exception e) {
                    System.out.println("Произошла внутренняя ошибка");
                    logger.println("Ошибка в игровом цикле: " + e.getMessage());
                    break;
                }
            }

            if (!game.isWon()) {
                System.out.println("Игра окончена! Загаданное слово: " + game.getAnswer());
            }
        }
    }
}
