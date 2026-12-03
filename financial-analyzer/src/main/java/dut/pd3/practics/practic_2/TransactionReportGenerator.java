package dut.pd3.practics.practic_2;

import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Виведення звітів. Абстрактний клас зі статичними методами.
 * Методи build* повертають текст (зручно тестувати), методи print* виводять його в консоль.
 */
public abstract class TransactionReportGenerator {

    /** Скільком гривням відповідає один символ у текстовій діаграмі. */
    public static final double UAH_PER_SYMBOL = 1000.0;
    private static final String SYMBOL = "*";
    private static final DateTimeFormatter MONTH_YEAR_FORMAT = DateTimeFormatter.ofPattern("MM-yyyy");

    public static void printBalanceReport(double totalBalance) {
        System.out.println("Загальний баланс: " + totalBalance);
    }

    public static void printTransactionsCountByMonth(String monthYear, int count) {
        System.out.println("Кількість транзакцій за " + monthYear + ": " + count);
    }

    public static void printTopExpensesReport(List<Transaction> topExpenses) {
        System.out.println(buildTopExpensesReport(topExpenses));
    }

    public static void printLargestAndSmallestExpense(String period,
                                                      Optional<Transaction> largest,
                                                      Optional<Transaction> smallest) {
        System.out.println(buildLargestAndSmallestReport(period, largest, smallest));
    }

    public static void printExpensesByCategoryChart(Map<String, Double> expensesByCategory) {
        System.out.println("Витрати по категоріях:");
        System.out.println(buildBarChart(expensesByCategory));
    }

    public static void printExpensesByMonthChart(Map<YearMonth, Double> expensesByMonth) {
        Map<String, Double> labeled = expensesByMonth.entrySet().stream()
                .collect(Collectors.toMap(e -> e.getKey().format(MONTH_YEAR_FORMAT), Map.Entry::getValue,
                        Double::sum, java.util.LinkedHashMap::new));
        System.out.println("Витрати по місяцях:");
        System.out.println(buildBarChart(labeled));
    }

    public static String buildTopExpensesReport(List<Transaction> topExpenses) {
        StringBuilder sb = new StringBuilder("10 найбільших витрат:");
        for (Transaction expense : topExpenses) {
            sb.append('\n').append(expense.getDescription()).append(": ").append(expense.getAmount());
        }
        return sb.toString();
    }

    public static String buildLargestAndSmallestReport(String period,
                                                       Optional<Transaction> largest,
                                                       Optional<Transaction> smallest) {
        if (largest.isEmpty() || smallest.isEmpty()) {
            return "За період " + period + " витрат немає.";
        }
        return "Витрати за період " + period + ":\n"
                + "Найбільша: " + describe(largest.get()) + "\n"
                + "Найменша: " + describe(smallest.get());
    }

    /**
     * Текстова діаграма: один символ '*' = {@link #UAH_PER_SYMBOL} грн
     * (кількість символів округлюється до найближчого цілого).
     * Позначки вирівнюються за найдовшою.
     */
    public static String buildBarChart(Map<String, Double> values) {
        if (values.isEmpty()) {
            return "(немає даних)";
        }
        int labelWidth = values.keySet().stream().mapToInt(String::length).max().orElse(0);
        StringBuilder sb = new StringBuilder();
        values.forEach((label, amount) -> {
            int symbols = (int) Math.round(amount / UAH_PER_SYMBOL);
            sb.append(String.format("%-" + labelWidth + "s | %s %s%n",
                    label, SYMBOL.repeat(symbols), formatAmount(amount)));
        });
        sb.append(String.format("(1 %s = %.0f грн)", SYMBOL, UAH_PER_SYMBOL));
        return sb.toString();
    }

    private static String describe(Transaction t) {
        return t.getDate() + " " + t.getDescription() + ": " + t.getAmount();
    }

    private static String formatAmount(double amount) {
        return String.format(Locale.ROOT, "%.2f", amount);
    }
}
