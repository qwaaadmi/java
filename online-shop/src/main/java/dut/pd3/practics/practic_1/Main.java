package dut.pd3.practics.practic_1;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Scanner;

/**
 * Консольний інтернет-магазин: меню, кошик, замовлення, історія, пошук.
 */
public class Main {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        // Категорії
        Category electronics = new Category(1, "Електроніка");
        Category smartphones = new Category(2, "Смартфони");
        Category accessories = new Category(3, "Аксесуари");

        // Каталог товарів
        List<Product> catalog = List.of(
                new Product(1, "Ноутбук", 19999.99, "Високопродуктивний ноутбук для роботи та ігор", electronics),
                new Product(2, "Смартфон", 12999.50, "Смартфон з великим екраном та високою автономністю", smartphones),
                new Product(3, "Навушники", 2499.00, "Бездротові навушники з шумозаглушенням", accessories)
        );

        Cart cart = new Cart();
        List<Order> orderHistory = new ArrayList<>();

        while (true) {
            printMenu();
            int choice = readInt(scanner, "> ");

            switch (choice) {
                case 1 -> catalog.forEach(System.out::println);

                case 2 -> {
                    int id = readInt(scanner, "Введіть ID товару для додавання до кошика: ");
                    Product product = findById(catalog, id);
                    if (product == null) {
                        System.out.println("Товар з таким ID не знайдено.");
                    } else {
                        cart.addProduct(product);
                        System.out.println("Додано: " + product.getName());
                    }
                }

                case 3 -> System.out.println(cart);

                case 4 -> {
                    if (cart.isEmpty()) {
                        System.out.println("Кошик порожній.");
                    } else {
                        int id = readInt(scanner, "Введіть ID товару для видалення з кошика: ");
                        System.out.println(cart.removeProductById(id)
                                ? "Товар видалено з кошика."
                                : "Такого товару немає в кошику.");
                    }
                }

                case 5 -> {
                    if (cart.isEmpty()) {
                        System.out.println("Кошик порожній. Додайте товари перед оформленням замовлення.");
                    } else {
                        Order order = new Order(cart);
                        orderHistory.add(order);
                        System.out.println("Замовлення оформлено:");
                        System.out.println(order);
                        cart.clear();
                    }
                }

                case 6 -> {
                    if (orderHistory.isEmpty()) {
                        System.out.println("Історія замовлень порожня.");
                    } else {
                        for (int i = 0; i < orderHistory.size(); i++) {
                            System.out.println("--- Замовлення №" + (i + 1) + " ---");
                            System.out.println(orderHistory.get(i));
                        }
                    }
                }

                case 7 -> {
                    System.out.print("Введіть назву товару або категорії: ");
                    String query = scanner.nextLine().trim().toLowerCase(Locale.ROOT);
                    boolean found = false;
                    for (Product p : catalog) {
                        boolean byName = p.getName().toLowerCase(Locale.ROOT).contains(query);
                        boolean byCategory = p.getCategory().getName().toLowerCase(Locale.ROOT).contains(query);
                        if (!query.isEmpty() && (byName || byCategory)) {
                            System.out.println(p);
                            found = true;
                        }
                    }
                    if (!found) {
                        System.out.println("Нічого не знайдено.");
                    }
                }

                case 0 -> {
                    System.out.println("Дякуємо, що використовували наш магазин!");
                    return;
                }

                default -> System.out.println("Невідома опція. Спробуйте ще раз.");
            }
        }
    }

    private static void printMenu() {
        System.out.println("\nВиберіть опцію:");
        System.out.println("1 - Переглянути список товарів");
        System.out.println("2 - Додати товар до кошика");
        System.out.println("3 - Переглянути кошик");
        System.out.println("4 - Видалити товар з кошика");
        System.out.println("5 - Зробити замовлення");
        System.out.println("6 - Історія замовлень");
        System.out.println("7 - Пошук товару (за назвою або категорією)");
        System.out.println("0 - Вийти");
    }

    /** Читає ціле число; при некоректному вводі просить повторити (програма не падає). */
    private static int readInt(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            if (!scanner.hasNextLine()) {
                return 0; // кінець вводу — вихід
            }
            String line = scanner.nextLine().trim();
            try {
                return Integer.parseInt(line);
            } catch (NumberFormatException e) {
                System.out.println("Будь ласка, введіть число.");
            }
        }
    }

    private static Product findById(List<Product> products, int id) {
        for (Product p : products) {
            if (p.getId() == id) {
                return p;
            }
        }
        return null;
    }
}
