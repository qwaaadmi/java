package dut.pd3.practics.practic_1;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

/**
 * Товар інтернет-магазину.
 * Конструктор з усіма полями, гетери та сетери генерує Lombok;
 * toString() залишено власним, щоб виводити назву категорії, а не весь об'єкт.
 */
@Getter
@Setter
@AllArgsConstructor
public class Product {
    private int id;               // Унікальний ідентифікатор товару
    private String name;          // Назва товару
    private double price;         // Ціна товару
    private String description;   // Опис товару
    private Category category;    // Категорія товару

    @Override
    public String toString() {
        return "Товар{" +
                "id=" + id +
                ", назва='" + name + '\'' +
                ", ціна=" + price +
                ", опис='" + description + '\'' +
                ", категорія='" + (category != null ? category.getName() : "—") + '\'' +
                '}';
    }
}
