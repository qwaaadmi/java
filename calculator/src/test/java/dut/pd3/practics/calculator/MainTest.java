package dut.pd3.practics.calculator;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

import org.junit.jupiter.api.Test;

class MainTest {

    /** Проганяє один запит із заданим введенням і повертає все, що програма вивела. */
    private static String runWithInput(String input) {
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        PrintStream out = new PrintStream(buffer, true, StandardCharsets.UTF_8);
        Scanner in = new Scanner(new ByteArrayInputStream(input.getBytes(StandardCharsets.UTF_8)), StandardCharsets.UTF_8);
        Main.run(in, out);
        return buffer.toString(StandardCharsets.UTF_8);
    }

    private static void assertFinishedMessagePrinted(String output) {
        assertTrue(output.trim().endsWith(Main.DONE_MESSAGE), "finally має виконатися останнім: " + output);
    }

    @Test
    void successfulRequestPrintsResultAndFinishedMessage() {
        String output = runWithInput("10\n4\n/\n");

        assertTrue(output.contains("Результат: 2.5"), output);
        assertFinishedMessagePrinted(output);
    }

    @Test
    void divisionByZeroPrintsFriendlyMessageAndFinishedMessage() {
        String output = runWithInput("10\n0\n/\n");

        assertTrue(output.contains("Помилка обчислення: Ділення на нуль неможливе"), output);
        assertFinishedMessagePrinted(output);
    }

    @Test
    void stringsInsteadOfNumbersPrintFriendlyMessage() {
        String output = runWithInput("abc\n2\n+\n");

        assertTrue(output.contains("Некоректні вхідні дані: «abc» не є числом"), output);
        assertFinishedMessagePrinted(output);
    }

    @Test
    void sqrtOfNegativeNumberPrintsFriendlyMessage() {
        String output = runWithInput("-9\n0\nsqrt\n");

        assertTrue(output.contains("Некоректні вхідні дані: Квадратний корінь з від'ємного"), output);
        assertFinishedMessagePrinted(output);
    }

    @Test
    void sqrtIgnoresSecondNumber() {
        String output = runWithInput("16\nне важливо\nsqrt\n");

        assertTrue(output.contains("Результат: 4"), output);
        assertFinishedMessagePrinted(output);
    }

    @Test
    void unknownOperationPrintsFriendlyMessage() {
        String output = runWithInput("1\n2\n%\n");

        assertTrue(output.contains("Невідома операція «%»"), output);
        assertFinishedMessagePrinted(output);
    }

    @Test
    void endOfInputIsHandledWithoutCrash() {
        String output = runWithInput("5\n");

        assertTrue(output.contains("Введення завершено"), output);
        assertFinishedMessagePrinted(output);
    }

    @Test
    void computeThrowsInvalidInputExceptionForText() {
        assertThrows(InvalidInputException.class, () -> Main.compute("2", "two", "*"));
    }

    @Test
    void computeThrowsArithmeticExceptionForDivisionByZero() {
        assertThrows(ArithmeticException.class, () -> Main.compute("1", "0", "/"));
    }

    @Test
    void formatDropsFractionOnlyForWholeNumbers() {
        assertEquals("5", Main.format(5.0));
        assertEquals("-3", Main.format(-3.0));
        assertEquals("2.5", Main.format(2.5));
    }
}
