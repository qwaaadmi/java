package dut.pd3.practics.practic_2;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.junit.jupiter.api.Test;

class TransactionAnalyzerTest {

    @Test
    void testCalculateTotalBalance() {
        List<Transaction> transactions = Arrays.asList(
                new Transaction("2023-01-01", 100.0, "Дохід"),
                new Transaction("2023-01-02", -50.0, "Витрата"),
                new Transaction("2023-01-03", 150.0, "Дохід"));

        double result = TransactionAnalyzer.calculateTotalBalance(transactions);

        assertEquals(200.0, result, 0.0001, "Розрахунок загального балансу неправильний");
    }

    @Test
    void testCalculateTotalBalanceOfEmptyList() {
        assertEquals(0.0, TransactionAnalyzer.calculateTotalBalance(List.of()), 0.0001);
    }

    @Test
    void testCountTransactionsByMonth() {
        List<Transaction> transactions = Arrays.asList(
                new Transaction("01-02-2023", 50.0, "Дохід"),
                new Transaction("15-02-2023", -20.0, "Витрата"),
                new Transaction("05-03-2023", 100.0, "Дохід"));

        assertEquals(2, TransactionAnalyzer.countTransactionsByMonth(transactions, "02-2023"),
                "Кількість транзакцій за лютий неправильна");
        assertEquals(1, TransactionAnalyzer.countTransactionsByMonth(transactions, "03-2023"),
                "Кількість транзакцій за березень неправильна");
        assertEquals(0, TransactionAnalyzer.countTransactionsByMonth(transactions, "02-2024"),
                "Той самий місяць іншого року не повинен враховуватись");
    }

    @Test
    void testCountTransactionsByMonthRejectsBadFormat() {
        assertThrows(DateTimeParseException.class,
                () -> TransactionAnalyzer.countTransactionsByMonth(List.of(), "2023/02"));
    }

    @Test
    void testFindTopExpensesReturnsTenLargestInOrder() {
        List<Transaction> transactions = new ArrayList<>();
        transactions.add(new Transaction("01-01-2024", 5000.0, "Зарплата")); // дохід — не враховується
        for (int i = 1; i <= 12; i++) {
            transactions.add(new Transaction("01-01-2024", -100.0 * i, "Витрата " + i));
        }

        List<Transaction> top = TransactionAnalyzer.findTopExpenses(transactions);

        assertEquals(10, top.size(), "Має бути рівно 10 витрат");
        assertEquals(-1200.0, top.get(0).getAmount(), 0.0001, "Перша — найбільша витрата");
        assertEquals(-300.0, top.get(9).getAmount(), 0.0001, "Остання — десята за розміром");
        assertTrue(top.stream().allMatch(t -> t.getAmount() < 0), "Доходи не повинні потрапляти до списку");
    }

    @Test
    void testFindTopExpensesWithFewerThanLimit() {
        List<Transaction> transactions = Arrays.asList(
                new Transaction("01-01-2024", -10.0, "A"),
                new Transaction("02-01-2024", 20.0, "B"));

        assertEquals(1, TransactionAnalyzer.findTopExpenses(transactions).size());
    }

    @Test
    void testFindLargestAndSmallestExpenseInPeriod() {
        List<Transaction> transactions = Arrays.asList(
                new Transaction("05-12-2023", -450.0, "Сільпо"),
                new Transaction("14-12-2023", -3200.0, "Оренда"),
                new Transaction("20-12-2023", -120.0, "Аптека"),
                new Transaction("10-12-2023", 8000.0, "Зарплата"),
                new Transaction("05-01-2024", -9999.0, "Поза періодом"));
        LocalDate from = LocalDate.of(2023, 12, 1);
        LocalDate to = LocalDate.of(2023, 12, 31);

        assertEquals("Оренда", TransactionAnalyzer.findLargestExpense(transactions, from, to)
                .orElseThrow().getDescription());
        assertEquals("Аптека", TransactionAnalyzer.findSmallestExpense(transactions, from, to)
                .orElseThrow().getDescription());
    }

    @Test
    void testPeriodBoundsAreInclusiveAndEmptyPeriodGivesEmptyResult() {
        List<Transaction> transactions = List.of(new Transaction("01-12-2023", -100.0, "Межа"));

        Optional<Transaction> onBound = TransactionAnalyzer.findLargestExpense(
                transactions, LocalDate.of(2023, 12, 1), LocalDate.of(2023, 12, 1));
        Optional<Transaction> empty = TransactionAnalyzer.findLargestExpense(
                transactions, LocalDate.of(2024, 1, 1), LocalDate.of(2024, 1, 31));

        assertTrue(onBound.isPresent(), "Межі періоду включаються");
        assertTrue(empty.isEmpty());
    }

    @Test
    void testSumExpensesByCategorySortedDescending() {
        List<Transaction> transactions = Arrays.asList(
                new Transaction("05-12-2023", -450.0, "Сільпо"),
                new Transaction("14-12-2023", -3200.0, "Оренда"),
                new Transaction("05-01-2024", -500.0, "Сільпо"),
                new Transaction("10-12-2023", 8000.0, "Зарплата"));

        Map<String, Double> byCategory = TransactionAnalyzer.sumExpensesByCategory(transactions);

        assertEquals(List.of("Оренда", "Сільпо"), List.copyOf(byCategory.keySet()));
        assertEquals(950.0, byCategory.get("Сільпо"), 0.0001);
    }

    @Test
    void testSumExpensesByMonthIsChronological() {
        List<Transaction> transactions = Arrays.asList(
                new Transaction("05-01-2024", -500.0, "Сільпо"),
                new Transaction("05-12-2023", -450.0, "Сільпо"),
                new Transaction("14-12-2023", -3200.0, "Оренда"),
                new Transaction("10-12-2023", 8000.0, "Зарплата"));

        Map<YearMonth, Double> byMonth = TransactionAnalyzer.sumExpensesByMonth(transactions);

        assertEquals(List.of(YearMonth.of(2023, 12), YearMonth.of(2024, 1)), List.copyOf(byMonth.keySet()));
        assertEquals(3650.0, byMonth.get(YearMonth.of(2023, 12)), 0.0001);
        assertEquals(500.0, byMonth.get(YearMonth.of(2024, 1)), 0.0001);
    }
}
