package store;

public record Product(String id, String name, long price, int stock) {
    public Product {
        if (price < 0) {
            throw new IllegalArgumentException("Цена товара не может быть отрицательной");
        }
        if (stock < 0) {
            throw new IllegalArgumentException("Остаток на складе не может быть отрицательным");
        }
    }
}
