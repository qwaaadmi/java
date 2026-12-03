package dut.pd3.practics.practic_2;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
 * Модель банківської транзакції.
 * Конструктор, гетери, сетери та toString() генерує Lombok.
 */
@Getter
@Setter
@AllArgsConstructor
@ToString
public class Transaction {
    private String date;         // Дата у форматі dd-MM-yyyy
    private double amount;       // Сума: додатна — дохід, від'ємна — витрата
    private String description;  // Категорія / опис
}
