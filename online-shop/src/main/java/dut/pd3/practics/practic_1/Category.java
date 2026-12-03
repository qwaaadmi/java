package dut.pd3.practics.practic_1;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
 * Категорія товару (наприклад, "Електроніка", "Одяг").
 * Конструктор, гетери, сетери та toString() генерує Lombok.
 */
@Getter
@Setter
@AllArgsConstructor
@ToString
public class Category {
    private int id;        // Унікальний ідентифікатор категорії
    private String name;   // Назва категорії
}
