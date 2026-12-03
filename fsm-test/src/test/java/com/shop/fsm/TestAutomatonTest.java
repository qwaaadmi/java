package com.shop.fsm;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

class TestAutomatonTest {

    /** Функціональні кейси: кожен перехід діаграми. */
    @ParameterizedTest(name = "\"{0}\" -> {1}")
    @CsvSource(value = {
            "abcTESTabc, F",   // слово всередині
            "TEST,       F",   // рівно слово
            "TESTabc,    F",   // на початку, F поглинає все
            "abcTEST,    F",   // в кінці
            "abcTES,     THREE",
            "abcTE,      TWO",
            "abcT,       ONE",
            "abc,        S",   // S --!T--> S
            "TabcTEST,   F",   // 1 --!E--> S, потім слово
            "TEabc,      S",   // 2 --!S--> S
            "TESabc,     S",   // 3 --!T--> S
            "test,       S",   // регістр має значення
            "TeSt,       S",
            "TESTTEST,   F"
    })
    void functionalCases(String input, State expected) {
        assertEquals(expected, TestAutomaton.run(input));
    }

    @ParameterizedTest(name = "порожній рядок -> S")
    @EmptySource
    void emptyString(String input) {
        assertEquals(State.S, TestAutomaton.run(input));
    }

    @Test
    void nullInputRejected() {
        assertThrows(IllegalArgumentException.class, () -> TestAutomaton.run(null));
    }

    /** Завдання 3*: рядки, на яких наївна реалізація помилково не доходить до F. */
    @ParameterizedTest(name = "regression \"{0}\" -> F")
    @ValueSource(strings = {
            "TTEST",       // 1 --T--> (S у наївній) ; треба залишитись у 1
            "TETEST",      // 2 --T--> (S у наївній)
            "TTTEST",
            "TETTEST",
            "TESTEST",     // контроль: працює в обох
            "abcTTESTabc",
            "TETESTxyz"
    })
    void overlappingPrefixesReachF(String input) {
        assertEquals(State.F, TestAutomaton.run(input));
    }

    @ParameterizedTest(name = "наївна реалізація помилилась на \"{0}\"")
    @ValueSource(strings = {"TTEST", "TETEST", "abcTTESTabc", "TETESTxyz"})
    void naiveImplementationIsWrong(String input) {
        assertNotEquals(State.F, NaiveTestAutomaton.run(input));
    }

    @ParameterizedTest(name = "\"{0}\" -> {1}")
    @CsvSource({
            "TT,     ONE",   // T після 1 лишає в 1
            "TET,    ONE"    // T після 2 лишає в 1
    })
    void restartOnT(String input, State expected) {
        assertEquals(expected, TestAutomaton.run(input));
    }

    @ParameterizedTest(name = "\"{0}\" -> {1}")
    @CsvSource({
            "TESTT,  F",
            "TEST,   F",
            "TES,    THREE",
            "TEST1,  F"
    })
    void stateFIsAbsorbing(String input, State expected) {
        assertEquals(expected, TestAutomaton.run(input));
    }
}
