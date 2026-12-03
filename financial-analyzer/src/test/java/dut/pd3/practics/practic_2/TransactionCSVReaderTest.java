package dut.pd3.practics.practic_2;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.UncheckedIOException;
import java.net.URISyntaxException;
import java.nio.file.Path;
import java.util.List;

import org.junit.jupiter.api.Test;

class TransactionCSVReaderTest {

    @Test
    void shouldReadTransactionsFromCsvFile() throws URISyntaxException {
        Path file = Path.of(getClass().getResource("/transactions.csv").toURI());

        List<Transaction> transactions = TransactionCSVReader.readTransactions(file.toString());

        assertEquals(14, transactions.size(), "Заголовок не повинен вважатися транзакцією");
        Transaction first = transactions.get(0);
        assertEquals("05-12-2023", first.getDate());
        assertEquals(-450.0, first.getAmount(), 0.0001);
        assertEquals("Сільпо", first.getDescription());
        assertEquals(6630.0, TransactionAnalyzer.calculateTotalBalance(transactions), 0.0001);
    }

    @Test
    void shouldParseOneCorrectLine() {
        List<Transaction> transactions = TransactionCSVReader.parse(List.of("10-12-2023,8000,Зарплата"));

        assertEquals(1, transactions.size());
        assertEquals(8000.0, transactions.get(0).getAmount(), 0.0001);
    }

    @Test
    void shouldSkipHeaderBomAndBlankLines() {
        List<Transaction> transactions = TransactionCSVReader.parse(List.of(
                "﻿Дата,Сума,Категорія", "", "07-12-2023,-120,Аптека", "   "));

        assertEquals(1, transactions.size());
        assertEquals("Аптека", transactions.get(0).getDescription());
    }

    @Test
    void shouldKeepCommasInsideDescription() {
        List<Transaction> transactions = TransactionCSVReader.parse(List.of("01-01-2024,-10,Кава, чай і цукор"));

        assertEquals("Кава, чай і цукор", transactions.get(0).getDescription());
    }

    @Test
    void shouldRejectMalformedLine() {
        assertThrows(IllegalArgumentException.class, () -> TransactionCSVReader.parse(List.of(
                "01-01-2024,-10,Кава", "02-01-2024,не_число,Чай")));
    }

    @Test
    void shouldFailClearlyWhenFileDoesNotExist() {
        assertThrows(UncheckedIOException.class,
                () -> TransactionCSVReader.readTransactions("no/such/file.csv"));
    }
}
