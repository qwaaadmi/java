package dut.pd3.practics.practic_2;

import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;
import java.util.stream.Collectors;

/**
 * Аналіз транзакцій. Абстрактний клас зі статичними методами:
 * список транзакцій передається параметром, стану клас не має.
 */
public abstract class TransactionAnalyzer {

    /** Формат дати в CSV. */
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd-MM-yyyy");
    /** Формат "місяць-рік", який приймають методи. */
    private static final DateTimeFormatter MONTH_YEAR_FORMAT = DateTimeFormatter.ofPattern("MM-yyyy");

    public static final int TOP_EXPENSES_LIMIT = 10;

    /** Загальний баланс усіх транзакцій. */
    public static double calculateTotalBalance(List<Transaction> transactions) {
        double balance = 0;
        for (Transaction transaction : transactions) {
            balance += transaction.getAmount();
        }
        return balance;
    }

    /** Кількість транзакцій за місяць і рік у форматі "MM-yyyy". */
    public static int countTransactionsByMonth(List<Transaction> transactions, String monthYear) {
        YearMonth target = YearMonth.parse(monthYear, MONTH_YEAR_FORMAT);
        int count = 0;
        for (Transaction transaction : transactions) {
            if (YearMonth.from(parseDate(transaction)).equals(target)) {
                count++;
            }
        }
        return count;
    }

    /** 10 найбільших витрат (від найбільшої за модулем). */
    public static List<Transaction> findTopExpenses(List<Transaction> transactions) {
        return findTopExpenses(transactions, TOP_EXPENSES_LIMIT);
    }

    public static List<Transaction> findTopExpenses(List<Transaction> transactions, int limit) {
        return transactions.stream()
                .filter(t -> t.getAmount() < 0)                          // лише витрати
                .sorted(Comparator.comparingDouble(Transaction::getAmount)) // найбільші за модулем першими
                .limit(limit)
                .collect(Collectors.toList());
    }

    /** Найбільша витрата за період (обидві межі включно). */
    public static Optional<Transaction> findLargestExpense(List<Transaction> transactions,
                                                           LocalDate from, LocalDate to) {
        return expensesInPeriod(transactions, from, to)
                .min(Comparator.comparingDouble(Transaction::getAmount));
    }

    /** Найменша витрата за період (обидві межі включно). */
    public static Optional<Transaction> findSmallestExpense(List<Transaction> transactions,
                                                            LocalDate from, LocalDate to) {
        return expensesInPeriod(transactions, from, to)
                .max(Comparator.comparingDouble(Transaction::getAmount));
    }

    /** Сумарні витрати (додатні числа) по категоріях, від найбільших до найменших. */
    public static Map<String, Double> sumExpensesByCategory(List<Transaction> transactions) {
        Map<String, Double> totals = transactions.stream()
                .filter(t -> t.getAmount() < 0)
                .collect(Collectors.groupingBy(Transaction::getDescription,
                        Collectors.summingDouble(t -> -t.getAmount())));

        Map<String, Double> sorted = new LinkedHashMap<>();
        totals.entrySet().stream()
                .sorted(Map.Entry.<String, Double>comparingByValue().reversed())
                .forEach(e -> sorted.put(e.getKey(), e.getValue()));
        return sorted;
    }

    /** Сумарні витрати (додатні числа) по місяцях, у хронологічному порядку. */
    public static Map<YearMonth, Double> sumExpensesByMonth(List<Transaction> transactions) {
        Map<YearMonth, Double> totals = new TreeMap<>();
        for (Transaction transaction : transactions) {
            if (transaction.getAmount() < 0) {
                totals.merge(YearMonth.from(parseDate(transaction)), -transaction.getAmount(), Double::sum);
            }
        }
        return totals;
    }

    /** Розбирає дату у форматі dd-MM-yyyy. */
    public static LocalDate parseDate(String date) {
        return LocalDate.parse(date, DATE_FORMAT);
    }

    private static LocalDate parseDate(Transaction transaction) {
        return parseDate(transaction.getDate());
    }

    private static java.util.stream.Stream<Transaction> expensesInPeriod(List<Transaction> transactions,
                                                                         LocalDate from, LocalDate to) {
        return transactions.stream()
                .filter(t -> t.getAmount() < 0)
                .filter(t -> {
                    LocalDate date = parseDate(t);
                    return !date.isBefore(from) && !date.isAfter(to);
                });
    }
}
