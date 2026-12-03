package com.shop.fsm;

/** Виправлений автомат: розпізнає наявність підрядка "TEST" (регістрозалежно). */
public final class TestAutomaton {
    private TestAutomaton() {}

    public static State run(String input) {
        if (input == null) throw new IllegalArgumentException("input must not be null");
        State state = State.S;
        for (int i = 0; i < input.length() && state != State.F; i++) {
            state = next(state, input.charAt(i));
        }
        return state;
    }

    static State next(State s, char c) {
        return switch (s) {
            case S     -> c == 'T' ? State.ONE : State.S;
            case ONE   -> c == 'E' ? State.TWO : restart(c);
            case TWO   -> c == 'S' ? State.THREE : restart(c);
            case THREE -> c == 'T' ? State.F : restart(c);
            case F     -> State.F;
        };
    }

    /** Невдалий символ: якщо це 'T' — він може бути початком нового слова. */
    private static State restart(char c) {
        return c == 'T' ? State.ONE : State.S;
    }
}
