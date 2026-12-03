package dut.pd3.practics.calculator;

import java.io.PrintStream;
import java.util.Scanner;

/**
 * Консольна взаємодія з користувачем: два числа й операція.
 * Операції: + - * / та sqrt (для sqrt береться лише перше число).
 */
public class Main {

    static final String DONE_MESSAGE = "Обробку запиту завершено.";

    public static void main(String[] args) {
        Scanner in = new Scanner(System.in);
        do {
            run(in, System.out);
        } while (askAgain(in, System.out));
    }

    /**
     * Обробляє один запит. Блок finally виконується завжди — і після результату, і після помилки.
     */
    static void run(Scanner in, PrintStream out) {
        try {
            String first = prompt(in, out, "Введіть перше число: ");
            String second = prompt(in, out, "Введіть друге число: ");
            String operation = prompt(in, out, "Введіть операцію (+, -, *, /, sqrt): ");

            double result = compute(first, second, operation);
            out.println("Результат: " + format(result));
        } catch (ArithmeticException e) {
            out.println("Помилка обчислення: " + e.getMessage());
        } catch (InvalidInputException e) {
            out.println("Некоректні вхідні дані: " + e.getMessage());
        } finally {
            out.println(DONE_MESSAGE);
        }
    }

    /** Виконує операцію над введеними рядками. */
    static double compute(String first, String second, String operation) throws InvalidInputException {
        Calculator calculator = new Calculator();
        String op = operation == null ? "" : operation.trim().toLowerCase();

        return switch (op) {
            case "+" -> calculator.add(InputParser.parseNumber(first), InputParser.parseNumber(second));
            case "-" -> calculator.subtract(InputParser.parseNumber(first), InputParser.parseNumber(second));
            case "*" -> calculator.multiply(InputParser.parseNumber(first), InputParser.parseNumber(second));
            case "/" -> calculator.divide(InputParser.parseNumber(first), InputParser.parseNumber(second));
            case "sqrt" -> calculator.sqrt(InputParser.parseNumber(first));
            default -> throw new InvalidInputException(
                    "Невідома операція «" + (operation == null ? "" : operation.trim()) + "». Доступні: +, -, *, /, sqrt");
        };
    }

    private static String prompt(Scanner in, PrintStream out, String message) throws InvalidInputException {
        out.print(message);
        if (!in.hasNextLine()) {
            throw new InvalidInputException("Введення завершено раніше, ніж потрібно");
        }
        return in.nextLine();
    }

    private static boolean askAgain(Scanner in, PrintStream out) {
        out.print("\nЩе один розрахунок? (т/н): ");
        if (!in.hasNextLine()) {
            return false;
        }
        String answer = in.nextLine().trim().toLowerCase();
        out.println();
        return answer.equals("т") || answer.equals("y") || answer.equals("так");
    }

    /** Цілі значення без ".0", решта — як є. */
    static String format(double value) {
        if (value == Math.rint(value) && Math.abs(value) < 1e15) {
            return String.valueOf((long) value);
        }
        return String.valueOf(value);
    }
}
