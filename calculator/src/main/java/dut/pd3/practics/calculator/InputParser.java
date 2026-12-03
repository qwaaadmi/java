package dut.pd3.practics.calculator;

import java.util.regex.Pattern;

/**
 * Перетворення тексту користувача на число.
 * Суворіша за {@code Double.parseDouble}, яка пропускає "NaN", "Infinity", "5d", "0x1p3" тощо.
 */
public abstract class InputParser {

    private static final Pattern NUMBER = Pattern.compile("[+-]?(\\d+(\\.\\d*)?|\\.\\d+)([eE][+-]?\\d+)?");

    /**
     * Приймає десятковий запис із крапкою або комою ("2,5"), а також експоненту ("1e3").
     *
     * @throws InvalidInputException якщо текст порожній або не є числом
     */
    public static double parseNumber(String text) throws InvalidInputException {
        if (text == null || text.isBlank()) {
            throw new InvalidInputException("Число не введено");
        }
        String normalized = text.trim().replace(',', '.');
        if (!NUMBER.matcher(normalized).matches()) {
            throw new InvalidInputException("«" + text.trim() + "» не є числом");
        }
        try {
            return Double.parseDouble(normalized);
        } catch (NumberFormatException e) { // недосяжно після перевірки, але лишаємо для безпеки
            throw new InvalidInputException("«" + text.trim() + "» не є числом", e);
        }
    }
}
