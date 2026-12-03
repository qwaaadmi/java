package dut.pd3.practics.practic_1;

import java.util.ArrayList;
import java.util.List;

/**
 * Кошик: зберігає товари, які користувач додав для замовлення.
 */
public class Cart {
    private final List<Product> products = new ArrayList<>();

    public void addProduct(Product product) {
        products.add(product);
    }

    /**
     * Видаляє одну одиницю товару за ID.
     *
     * @return true, якщо товар був у кошику й видалений
     */
    public boolean removeProductById(int id) {
        for (int i = 0; i < products.size(); i++) {
            if (products.get(i).getId() == id) {
                products.remove(i);
                return true;
            }
        }
        return false;
    }

    public boolean isEmpty() {
        return products.isEmpty();
    }

    /** Повертає копію списку, щоб запобігти змінам ззовні. */
    public List<Product> getProducts() {
        return new ArrayList<>(products);
    }

    public double getTotalPrice() {
        double total = 0;
        for (Product product : products) {
            total += product.getPrice();
        }
        return total;
    }

    public void clear() {
        products.clear();
    }

    @Override
    public String toString() {
        if (products.isEmpty()) {
            return "Кошик порожній.";
        }
        StringBuilder sb = new StringBuilder("Кошик містить:\n");
        for (Product product : products) {
            sb.append(product).append("\n");
        }
        sb.append(String.format("Загальна вартість: %.2f", getTotalPrice()));
        return sb.toString();
    }
}
