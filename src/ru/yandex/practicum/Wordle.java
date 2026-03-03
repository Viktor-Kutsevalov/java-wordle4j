package ru.yandex.practicum;

import java.io.FileOutputStream;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;

/*
в главном классе нам нужно:
    создать лог-файл (он должен передаваться во все классы)
    создать загрузчик словарей WordleDictionaryLoader
    загрузить словарь WordleDictionary с помощью класса WordleDictionaryLoader
    затем создать игру WordleGame и передать ей словарь
    вызвать игровой метод в котором в цикле опрашивать пользователя и передавать информацию в игру
    вывести состояние игры и конечный результат
 */
public class Wordle {

    public static final String WORDS_FILE_NAME = "src/resources/words_ru.txt";
    private static final String LOG_FILE_NAME = "src/resources/log.txt";

    public static void main(String[] args) {
        PrintWriter logger = null;

        try {
            FileOutputStream fos = new FileOutputStream(LOG_FILE_NAME);
            OutputStreamWriter writer = new OutputStreamWriter(fos, StandardCharsets.UTF_8);
            logger = new PrintWriter(writer, true);

            logger.println("Запуск игры Wordle...");

            WordleDictionaryLoader loader = new WordleDictionaryLoader(logger);
            WordleDictionary dictionary = loader.loadFromFile(WORDS_FILE_NAME);
            logger.println("Словарь загружен. Количество слов: " + dictionary.size());

            WordleGame game = new WordleGame(dictionary, logger);
            WordleGameStarter starter = new WordleGameStarter(logger);
            starter.start(game);

            logger.println("Игра завершена.");
            if (game.isWon()) {
                logger.println("Победа! Слово угадано за " + game.getSteps() + " попыток.");
            } else {
                logger.println("Поражение. Загаданное слово: " + game.getAnswer());
            }

        } catch (Exception e) {
            System.err.println("Произошла ошибка при запуске игры: " + e.getMessage());
            if (logger != null) {
                logger.println("КРИТИЧЕСКАЯ ОШИБКА: " + e.getMessage());
                logger.close();
            }
        } finally {
            if (logger != null && !logger.checkError()) {
                logger.close();
            }
        }
    }
}
