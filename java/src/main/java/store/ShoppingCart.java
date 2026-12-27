package store;

import java.util.HashMap;
import java.util.Map;
import java.util.NoSuchElementException;

public class ShoppingCart {
    private static final Map<String, Integer> PROMO_DISCOUNTS = Map.of(
            "WELCOME15", 15,
            "MEGA25", 25
    );

    private final Map<String, Integer> items = new HashMap<>();
    private final Map<String, Product> catalog = new HashMap<>();

    public Map<String, Integer> getItems() {
        return Map.copyOf(items);
    }

    public void addItem(Product product) {
        addItem(product, 1);
    }

    public void addItem(Product product, int quantity) {
        if (product == null) {
            throw new IllegalArgumentException("Товар не может быть null");
        }
        if (quantity <= 0) {
            throw new IllegalArgumentException("Количество должно быть положительным");
        }

        int currentQty = items.getOrDefault(product.id(), 0);
        if ((long) currentQty + quantity > product.stock()) {
            throw new IllegalArgumentException("На складе недостаточно товара: " + product.name());
        }

        catalog.put(product.id(), product);
        items.put(product.id(), currentQty + quantity);
    }

    public void removeItem(String productId) {
        removeItem(productId, null);
    }

    public void removeItem(String productId, Integer quantity) {
        if (!items.containsKey(productId)) {
            throw new NoSuchElementException("Указанный товар отсутствует в корзине");
        }

        if (quantity == null) {
            items.remove(productId);
            catalog.remove(productId);
            return;
        }

        if (quantity <= 0) {
            throw new IllegalArgumentException("Количество для удаления должно быть положительным");
        }

        int currentQty = items.get(productId);
        if (quantity > currentQty) {
            throw new IllegalArgumentException("Нельзя удалить больше товаров, чем есть в корзине");
        }

        if (quantity == currentQty) {
            items.remove(productId);
            catalog.remove(productId);
        } else {
            items.put(productId, currentQty - quantity);
        }
    }

    public long calculateTotal() {
        return calculateTotal(null);
    }

    public long calculateTotal(String promoCode) {
        long subtotal = 0L;
        for (Map.Entry<String, Integer> entry : items.entrySet()) {
            subtotal += catalog.get(entry.getKey()).price() * entry.getValue();
        }

        if (promoCode == null) {
            return subtotal;
        }

        String normalized = promoCode.trim().toUpperCase();
        if (!PROMO_DISCOUNTS.containsKey(normalized)) {
            throw new IllegalArgumentException("Применен недействительный промокод");
        }

        int discountPercent = PROMO_DISCOUNTS.get(normalized);
        return Math.round(subtotal * (100.0 - discountPercent) / 100.0);
    }
}
