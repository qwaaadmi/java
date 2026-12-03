package dut.pd3.practics.calculator;

/**
 * Базові арифметичні операції.
 * <ul>
 *     <li>Вхідні значення перевіряються: NaN і нескінченність — {@link InvalidInputException}.</li>
 *     <li>Ділення на нуль — {@link ArithmeticException}
 *         (для double Java сама його не кидає, а повертає Infinity, тому перевірка явна).</li>
 *     <li>Результат, що переповнив діапазон double, — {@link ArithmeticException}.</li>
 * </ul>
 */
public class Calculator {

    public double add(double a, double b) throws InvalidInputException {
        requireFinite(a, b);
        return checkResult(a + b);
    }

    public double subtract(double a, double b) throws InvalidInputException {
        requireFinite(a, b);
        return checkResult(a - b);
    }

    public double multiply(double a, double b) throws InvalidInputException {
        requireFinite(a, b);
        return checkResult(a * b);
    }

    public double divide(double a, double b) throws InvalidInputException {
        requireFinite(a, b);
        if (b == 0) {
            throw new ArithmeticException("Ділення на нуль неможливе");
        }
        return checkResult(a / b);
    }

    /** Квадратний корінь; аргумент має бути не менше нуля. */
    public double sqrt(double a) throws InvalidInputException {
        requireFinite(a);
        if (a < 0) {
            throw new InvalidInputException("Квадратний корінь з від'ємного числа (" + a + ") неможливий");
        }
        return Math.sqrt(a);
    }

    private static void requireFinite(double... values) throws InvalidInputException {
        for (double value : values) {
            if (Double.isNaN(value) || Double.isInfinite(value)) {
                throw new InvalidInputException("Значення має бути скінченним числом, отримано: " + value);
            }
        }
    }

    private static double checkResult(double result) {
        if (Double.isInfinite(result)) {
            throw new ArithmeticException("Результат виходить за межі допустимого діапазону");
        }
        return result;
    }
}
