package dut.pd3.practics.calculator;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class CalculatorTest {

    private static final double DELTA = 1e-9;
    private final Calculator calculator = new Calculator();

    @Test
    void addsTwoNumbers() throws InvalidInputException {
        assertEquals(5.5, calculator.add(2.0, 3.5), DELTA);
    }

    @Test
    void subtractsTwoNumbers() throws InvalidInputException {
        assertEquals(-1.5, calculator.subtract(2.0, 3.5), DELTA);
    }

    @Test
    void multipliesTwoNumbers() throws InvalidInputException {
        assertEquals(-7.0, calculator.multiply(2.0, -3.5), DELTA);
    }

    @Test
    void dividesTwoNumbers() throws InvalidInputException {
        assertEquals(2.5, calculator.divide(5.0, 2.0), DELTA);
    }

    @Test
    void divisionByZeroThrowsArithmeticException() {
        ArithmeticException e = assertThrows(ArithmeticException.class, () -> calculator.divide(10.0, 0.0));
        assertTrue(e.getMessage().contains("нуль"), e.getMessage());
    }

    @Test
    void divisionByNegativeZeroThrowsArithmeticException() {
        assertThrows(ArithmeticException.class, () -> calculator.divide(10.0, -0.0));
    }

    @Test
    void zeroDividedByNumberIsZero() throws InvalidInputException {
        assertEquals(0.0, calculator.divide(0.0, 5.0), DELTA);
    }

    @Test
    void overflowThrowsArithmeticException() {
        assertThrows(ArithmeticException.class, () -> calculator.multiply(Double.MAX_VALUE, 2.0));
        assertThrows(ArithmeticException.class, () -> calculator.add(Double.MAX_VALUE, Double.MAX_VALUE));
    }

    @Test
    void sqrtOfNonNegativeNumber() throws InvalidInputException {
        assertEquals(3.0, calculator.sqrt(9.0), DELTA);
        assertEquals(0.0, calculator.sqrt(0.0), DELTA);
    }

    @Test
    void sqrtOfNegativeNumberThrowsInvalidInputException() {
        InvalidInputException e = assertThrows(InvalidInputException.class, () -> calculator.sqrt(-4.0));
        assertTrue(e.getMessage().contains("від'ємного"), e.getMessage());
    }

    @Test
    void nanInputThrowsInvalidInputExceptionForEveryOperation() {
        double nan = Double.NaN;
        assertThrows(InvalidInputException.class, () -> calculator.add(nan, 1));
        assertThrows(InvalidInputException.class, () -> calculator.subtract(1, nan));
        assertThrows(InvalidInputException.class, () -> calculator.multiply(nan, nan));
        assertThrows(InvalidInputException.class, () -> calculator.divide(1, nan));
        assertThrows(InvalidInputException.class, () -> calculator.sqrt(nan));
    }

    @Test
    void infiniteInputThrowsInvalidInputException() {
        assertThrows(InvalidInputException.class, () -> calculator.add(Double.POSITIVE_INFINITY, 1));
        assertThrows(InvalidInputException.class, () -> calculator.divide(1, Double.NEGATIVE_INFINITY));
        assertThrows(InvalidInputException.class, () -> calculator.sqrt(Double.POSITIVE_INFINITY));
    }
}
