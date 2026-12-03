package dut.pd3.practics.practic_2;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.junit.jupiter.api.Test;

class TransactionReportGeneratorTest {

    @Test
    void barChartUsesOneSymbolPerThousand() {
        Map<String, Double> values = new LinkedHashMap<>();
        values.put("Оренда", 3000.0);
        values.put("Кава", 1000.0);

        String chart = TransactionReportGenerator.buildBarChart(values);

        assertTrue(chart.contains("Оренда | *** 3000.00"), chart);
        assertTrue(chart.contains("Кава   | * 1000.00"), chart);
        assertTrue(chart.endsWith("(1 * = 1000 грн)"), chart);
    }

    @Test
    void barChartOfEmptyDataIsExplicit() {
        assertEquals("(немає даних)", TransactionReportGenerator.buildBarChart(Map.of()));
    }

    @Test
    void topExpensesReportListsEachExpense() {
        String report = TransactionReportGenerator.buildTopExpensesReport(
                List.of(new Transaction("14-12-2023", -3200.0, "Оренда")));

        assertEquals("10 найбільших витрат:\nОренда: -3200.0", report);
    }

    @Test
    void largestAndSmallestReportHandlesEmptyPeriod() {
        String report = TransactionReportGenerator.buildLargestAndSmallestReport(
                "січень", Optional.empty(), Optional.empty());

        assertEquals("За період січень витрат немає.", report);
    }
}
