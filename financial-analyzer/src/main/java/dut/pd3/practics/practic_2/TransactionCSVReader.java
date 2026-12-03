package dut.pd3.practics.practic_2;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Читання транзакцій з CSV.
 * <p>
 * Клас абстрактний і містить лише статичні методи, тому екземпляри не створюються.
 * Читання розділено на два рівні (задача 1.2*):
 * <ul>
 *     <li>отримання рядків з джерела (URL або файл) — {@link #readTransactions(String)};</li>
 *     <li>розбір рядків у {@link Transaction}, незалежний від джерела — {@link #parse(Iterable)}.</li>
 * </ul>
 */
public abstract class TransactionCSVReader {

    /** Читає транзакції з джерела: URL (http/https) або шлях до локального файлу. */
    public static List<Transaction> readTransactions(String source) {
        try (BufferedReader reader = open(source)) {
            return parse(reader.lines().toList());
        } catch (IOException e) {
            throw new UncheckedIOException("Не вдалося прочитати джерело: " + source, e);
        }
    }

    /**
     * Розбирає рядки CSV у транзакції. Не залежить від того, звідки взято рядки.
     * Перший непорожній рядок пропускається, якщо це заголовок (сума не є числом).
     *
     * @throws IllegalArgumentException якщо будь-який інший рядок має некоректний формат
     */
    public static List<Transaction> parse(Iterable<String> lines) {
        List<Transaction> transactions = new ArrayList<>();
        int lineNumber = 0;
        boolean firstDataLine = true;

        for (String rawLine : lines) {
            lineNumber++;
            String line = stripBom(rawLine).trim();
            if (line.isEmpty()) {
                continue;
            }

            // Категорія може містити коми, тому ділимо максимум на 3 частини
            String[] values = line.split(",", 3);
            Double amount = values.length == 3 ? tryParseAmount(values[1]) : null;

            if (amount == null) {
                if (firstDataLine) {
                    firstDataLine = false; // це заголовок "Дата,Сума,Категорія"
                    continue;
                }
                throw new IllegalArgumentException("Некоректний рядок " + lineNumber + ": " + line);
            }
            firstDataLine = false;
            transactions.add(new Transaction(values[0].trim(), amount, values[2].trim()));
        }
        return transactions;
    }

    private static BufferedReader open(String source) throws IOException {
        String lower = source.toLowerCase();
        if (lower.startsWith("http://") || lower.startsWith("https://")) {
            return new BufferedReader(new InputStreamReader(
                    URI.create(source).toURL().openStream(), StandardCharsets.UTF_8));
        }
        return Files.newBufferedReader(Path.of(source), StandardCharsets.UTF_8);
    }

    private static Double tryParseAmount(String text) {
        try {
            return Double.parseDouble(text.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private static String stripBom(String line) {
        return line.startsWith("﻿") ? line.substring(1) : line;
    }
}
