package com.shop.fsm;

/**
 * Дослівна реалізація діаграми. Має помилку: у станах 1 і 2 символ 'T' (який
 * не збігається з очікуваним) скидає автомат у S, хоча він має початися нове слово ("T" -> 1).
 */
public final class NaiveTestAutomaton {
    private NaiveTestAutomaton() {}

    public static State run(String input) {
        State state = State.S;
        for (char c : input.toCharArray()) state = next(state, c);
        return state;
    }

    static State next(State s, char c) {
        return switch (s) {
            case S     -> c == 'T' ? State.ONE : State.S;
            case ONE   -> c == 'E' ? State.TWO : State.S;      // !E -> S  (BUG для 'T')
            case TWO   -> c == 'S' ? State.THREE : State.S;    // !S -> S  (BUG для 'T')
            case THREE -> c == 'T' ? State.F : State.S;
            case F     -> State.F;
        };
    }
}
