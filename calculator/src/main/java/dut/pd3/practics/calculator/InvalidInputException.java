package dut.pd3.practics.calculator;

/**
 * Власне (перевірюване) виключення для некоректних вхідних даних:
 * не число, NaN/нескінченність, від'ємне число під коренем, невідома операція.
 */
public class InvalidInputException extends Exception {

    public InvalidInputException(String message) {
        super(message);
    }

    public InvalidInputException(String message, Throwable cause) {
        super(message, cause);
    }
}
