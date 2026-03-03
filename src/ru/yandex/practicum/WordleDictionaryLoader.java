package ru.yandex.practicum;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/*
этот класс содержит в себе всю рутину по работе с файлами словарей и с кодировками
    ему нужны методы по загрузке списка слов из файла по имени файла
    на выходе должен быть класс WordleDictionary
 */
public class WordleDictionaryLoader {
    private final PrintWriter logger;

    public WordleDictionaryLoader(PrintWriter logger) {
        this.logger = logger;
    }

    public WordleDictionary loadFromFile(String filename) throws DictionaryLoadException {
        logger.println("Начато чтение файла для загрузки словаря: " + filename);

        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(new FileInputStream(filename), StandardCharsets.UTF_8))) {
            List<String> loadedWords = new ArrayList<>();
            String line;
            int lineCount = 0;
            int validWords = 0;

            while ((line = reader.readLine()) != null) {
                lineCount++;
                String normalizedWord = normalizeWord(line.trim());

                if (isValidWord(normalizedWord)) {
                    loadedWords.add(normalizedWord);
                    validWords++;
                }
            }

            if (loadedWords.isEmpty()) {
                String errorMsg = "В словаре нет подходящих слов (длиной 5 букв)";
                logger.println(errorMsg);
                throw new DictionaryLoadException(errorMsg);
            }

            WordleDictionary dictionary = new WordleDictionary();
            dictionary.addAll(loadedWords);

            logger.println("Файл " + filename + " обработан: " + lineCount + " строк, " +
                    validWords + " подходящих слов");

            return dictionary;

        } catch (FileNotFoundException e) {
            String errorMsg = "Файл словаря не найден: " + filename;
            logger.println(errorMsg);
            throw new DictionaryLoadException(errorMsg, e);
        } catch (IOException e) {
            String errorMsg = "Ошибка чтения файла: " + filename;
            logger.println(errorMsg + ". Причина: " + e.getMessage());
            throw new DictionaryLoadException(errorMsg, e);
        }
    }

    public String normalizeWord(String word) {
        if (word == null || word.isEmpty()) {
            return "";
        }
        return word.toLowerCase().replace('ё', 'е');
    }

    public boolean isValidWord(String word) {
        return word != null && word.length() == 5 && word.matches("[а-я]+");
    }
}
