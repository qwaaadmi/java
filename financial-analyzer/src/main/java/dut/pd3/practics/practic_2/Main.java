package dut.pd3.practics.practic_2;

import java.time.LocalDate;
import java.util.List;

/**
 * Точка входу: лише читає дані та запускає аналіз і звіти.
 * Джерело даних: перший аргумент командного рядка (URL або шлях до файлу),
 * інакше — посилання з презентації.
 */
public class Main {

    private static final String DEFAULT_SOURCE = "https://informer.com.ua/dut/java/pr2.csv";

    public static void main(String[] args) {
        String source = args.length > 0 ? args[0] : DEFAULT_SOURCE;

        List<Transaction> transactions;
        try {
            transactions = TransactionCSVReader.readTransactions(source);
        } catch (RuntimeException e) {
            System.err.println("Помилка читання даних: " + e.getMessage());
            System.err.println("Передайте шлях до локального файлу першим аргументом, напр. data/pr2-sample.csv");
            return;
        }
        System.out.println("Прочитано транзакцій: " + transactions.size() + "\n");

        // Баланс
        TransactionReportGenerator.printBalanceReport(TransactionAnalyzer.calculateTotalBalance(transactions));

        // Кількість транзакцій за місяць
        String monthYear = "01-2024";
        TransactionReportGenerator.printTransactionsCountByMonth(
                monthYear, TransactionAnalyzer.countTransactionsByMonth(transactions, monthYear));

        // 10 найбільших витрат
        System.out.println();
        TransactionReportGenerator.printTopExpensesReport(TransactionAnalyzer.findTopExpenses(transactions));

        // Найбільша і найменша витрата за період (самостійна робота)
        LocalDate from = LocalDate.of(2023, 12, 1);
        LocalDate to = LocalDate.of(2023, 12, 31);
        System.out.println();
        TransactionReportGenerator.printLargestAndSmallestExpense(
                from + " — " + to,
                TransactionAnalyzer.findLargestExpense(transactions, from, to),
                TransactionAnalyzer.findSmallestExpense(transactions, from, to));

        // Текстові діаграми (самостійна робота)
        System.out.println();
        TransactionReportGenerator.printExpensesByCategoryChart(TransactionAnalyzer.sumExpensesByCategory(transactions));
        System.out.println();
        TransactionReportGenerator.printExpensesByMonthChart(TransactionAnalyzer.sumExpensesByMonth(transactions));
    }
}
