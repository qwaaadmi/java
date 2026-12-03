package dut.pd3.practics.calculator;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class InputParserTest {

    private static final double DELTA = 1e-9;

    @Test
    void parsesIntegersAndDecimals() throws InvalidInputException {
        assertEquals(5.0, InputParser.parseNumber("5"), DELTA);
        assertEquals(-3.25, InputParser.parseNumber("-3.25"), DELTA);
        assertEquals(0.5, InputParser.parseNumber(".5"), DELTA);
    }

    @Test
    void acceptsCommaAsDecimalSeparatorAndSurroundingSpaces() throws InvalidInputException {
        assertEquals(2.5, InputParser.parseNumber("  2,5 "), DELTA);
    }

    @Test
    void parsesExponent() throws InvalidInputException {
        assertEquals(1000.0, InputParser.parseNumber("1e3"), DELTA);
    }

    @Test
    void stringInsteadOfNumberThrowsInvalidInputException() {
        InvalidInputException e = assertThrows(InvalidInputException.class, () -> InputParser.parseNumber("abc"));
        assertTrue(e.getMessage().contains("abc"), e.getMessage());
    }

    @Test
    void emptyOrNullThrowsInvalidInputException() {
        assertThrows(InvalidInputException.class, () -> InputParser.parseNumber(""));
        assertThrows(InvalidInputException.class, () -> InputParser.parseNumber("   "));
        assertThrows(InvalidInputException.class, () -> InputParser.parseNumber(null));
    }

    @Test
    void javaSpecificNumberSpellingsAreRejected() {
        for (String bad : new String[]{"NaN", "Infinity", "-Infinity", "5d", "5f", "0x10", "1..2", "1,2,3", "--5", "5-"}) {
            assertThrows(InvalidInputException.class, () -> InputParser.parseNumber(bad), "Має бути відхилено: " + bad);
        }
    }
}
