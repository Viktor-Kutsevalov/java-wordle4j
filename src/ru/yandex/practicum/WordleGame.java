package ru.yandex.practicum;

import java.io.PrintWriter;
import java.util.*;
/*
в этом классе хранится словарь и состояние игры
    текущий шаг
    всё что пользователь вводил
    правильный ответ

в этом классе нужны методы, которые
    проанализируют совпадение слова с ответом
    предложат слово-подсказку с учётом всего, что вводил пользователь ранее

не забудьте про специальные типы исключений для игровых и неигровых ошибок
 */
public class WordleGame {
    //Добавляю константы
    public static final int MAX_ATTEMPTS = 6;
    public static final int WORD_LENGTH = 5;
    public static final String WIN_FEEDBACK = "+++++";
    public static final String LETTER_NOT_FOUND = "-";
    public static final String RIGHT_POSITION = "+";
    public static final String WRONG_POSITION = "^";

    private String answer;
    private int steps = 0;
    private final WordleDictionary dictionary;
    private final List<String> guesses = new ArrayList<>();
    private final List<String> feedbacks = new ArrayList<>();
    private boolean won = false;
    private final PrintWriter logger;
    private final Set<String> usedHints = new HashSet<>();

    public WordleGame(WordleDictionary dictionary, PrintWriter logger) {
        if (dictionary == null || dictionary.isEmpty()) {
            throw new IllegalStateException("Словарь не может быть пустым");
        }
        this.dictionary = dictionary;
        this.answer = dictionary.getRandomWord();
        this.logger = logger;
        logger.println("Игра инициализирована. Новая игра начата.");
    }

    public String makeGuess(String guess) throws InvalidWordException, WordNotFoundInDictionary  {
        if (steps >= MAX_ATTEMPTS) {
            throw new IllegalStateException("Игра уже завершена");
        }
        if (guesses.contains(guess)) {
            throw new InvalidWordException("Это слово уже было введено ранее");
        }
        if (guess.length() != WORD_LENGTH) {
            throw new InvalidWordException("Слово должно быть длиной ровно 5 букв");
        }
        if (!guess.matches("[а-я]+")) {
            throw new InvalidWordException("Слово должно содержать только русские буквы");
        }
        if (!dictionary.containsWord(guess)) {
            throw new WordNotFoundInDictionary("Слово '" + guess + "' не найдено в словаре");
        }

        guesses.add(guess);
        steps++;

        String feedback = generateFeedback(guess);
        feedbacks.add(feedback);

        if (feedback.equals(WIN_FEEDBACK)) {
            won = true;
        }

        logger.println("Попытка " + steps + ": " + guess + " -> " + feedback);
        return feedback;
    }

    private String generateFeedback(String guess) {
        char[] feedback = new char[WORD_LENGTH];
        Arrays.fill(feedback, LETTER_NOT_FOUND.charAt(0));
        boolean[] answerUsed = new boolean[WORD_LENGTH];

        //точное свопадение
        for (int i = 0; i < WORD_LENGTH; i++) {
            if (guess.charAt(i) == answer.charAt(i)) {
                feedback[i] = RIGHT_POSITION.charAt(0);
                answerUsed[i] = true;
            }
        }

        //частичное совпадение
        for (int i = 0; i < WORD_LENGTH; i++) {
            if (feedback[i] != RIGHT_POSITION.charAt(0)) {
                char currentChar = guess.charAt(i);
                for (int j = 0; j < WORD_LENGTH; j++) {
                    if (!answerUsed[j] && answer.charAt(j) == currentChar) {
                        feedback[i] = WRONG_POSITION.charAt(0);
                        answerUsed[j] = true;
                        break;
                    }
                }
            }
        }

        return new String(feedback);
    }

    public String getHint() {
        List<String> allWords = dictionary.getWords();
        List<String> possibleWords = new ArrayList<>();

        for (String word : allWords) {
            boolean isPossible = true;

            for (int i = 0; i < guesses.size(); i++) {
                String guess = guesses.get(i);
                String fb = feedbacks.get(i);

                if (!isWordPossible(word, guess, fb)) {
                    isPossible = false;
                    break;
                }
            }

            if (isPossible && !usedHints.contains(word)) {
                possibleWords.add(word);
            }
        }

        if (possibleWords.isEmpty()) {
            usedHints.clear();
            possibleWords = allWords;
        }

        Random random = new Random();
        String hint = possibleWords.get(random.nextInt(possibleWords.size()));
        usedHints.add(hint);

        logger.println("Подсказка выдана: " + hint);
        return hint;
    }

    private boolean isWordPossible(String word, String guess, String feedback) {
        for (int i = 0; i < WORD_LENGTH; i++) {
            if (feedback.charAt(i) == RIGHT_POSITION.charAt(0) && word.charAt(i) != guess.charAt(i)) {
                return false;
            }
        }
//подсчет необходимых букв
        Map<Character, Integer> needed = new HashMap<>();
        for (int i = 0; i < WORD_LENGTH; i++) {
            char fbChar = feedback.charAt(i);
            if (fbChar == RIGHT_POSITION.charAt(0) || fbChar == WRONG_POSITION.charAt(0)) {
                char c = guess.charAt(i);
                needed.put(c, needed.getOrDefault(c, 0) + 1);
            }
        }

        for (int i = 0; i < WORD_LENGTH; i++) {
            if (feedback.charAt(i) == WRONG_POSITION.charAt(0)) {
                char c = guess.charAt(i);
                if (word.charAt(i) == c) {
                    return false;
                }
            }
        }
//подсчет имеющихся букв
        Map<Character, Integer> have = new HashMap<>();
        for (char c : word.toCharArray()) {
            have.put(c, have.getOrDefault(c, 0) + 1);
        }

        for (Map.Entry<Character, Integer> e : needed.entrySet()) {
            if (have.getOrDefault(e.getKey(), 0) < e.getValue()) {
                return false;
            }
        }
//проверка букв, которых нет в слове
        for (int i = 0; i < WORD_LENGTH; i++) {
            if (feedback.charAt(i) == LETTER_NOT_FOUND.charAt(0)) {
                char c = guess.charAt(i);
                if (!needed.containsKey(c) && word.indexOf(c) >= 0) {
                    return false;
                }
            }
        }
        return true;
    }

    public boolean isGameOver() {
        return steps >= MAX_ATTEMPTS || won;
    }

    public boolean isWon() {
        return won;
    }

    public int getRemainingAttempts() {
        return MAX_ATTEMPTS - steps;
    }

    public int getSteps() {
        return steps;
    }

    public String getAnswer() {
        return answer;
    }

    public void setAnswer(String answer) {
        this.answer = answer;
    }
}