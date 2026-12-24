from src.product import Product

class ShoppingCart:
    PROMO_DISCOUNTS = {
        "WELCOME15": 15,
        "MEGA25": 25,
    }

    def __init__(self):
        self._items: dict[str, int] = {}
        self._catalog: dict[str, Product] = {}

    @property
    def items(self) -> dict[str, int]:
        return self._items.copy()

    def add_item(self, product: Product, quantity: int = 1) -> None:
        if not isinstance(product, Product):
            raise TypeError("Ожидается объект класса Product")
        if type(quantity) is not int or quantity <= 0:
            raise ValueError("Количество должно быть положительным целым числом")

        current_qty = self._items.get(product.id, 0)
        if current_qty + quantity > product.stock:
            raise ValueError(f"На складе недостаточно товара '{product.name}'")

        self._catalog[product.id] = product
        self._items[product.id] = current_qty + quantity

    def remove_item(self, product_id: str, quantity: int | None = None) -> None:
        if product_id not in self._items:
            raise KeyError("Указанный товар отсутствует в корзине")

        if quantity is None:
            del self._items[product_id]
            del self._catalog[product_id]
            return

        if type(quantity) is not int or quantity <= 0:
            raise ValueError("Количество для удаления должно быть положительным целым числом")
        if quantity > self._items[product_id]:
            raise ValueError("Нельзя удалить больше товаров, чем есть в корзине")

        if quantity == self._items[product_id]:
            del self._items[product_id]
            del self._catalog[product_id]
        else:
            self._items[product_id] -= quantity

    def calculate_total(self, promo_code: str | None = None) -> int:
        subtotal = sum(
            self._catalog[pid].price * qty
            for pid, qty in self._items.items()
        )

        if promo_code is None:
            return subtotal

        normalized_code = promo_code.strip().upper()
        if normalized_code not in self.PROMO_DISCOUNTS:
            raise ValueError("Применен недействительный промокод")

        discount_percent = self.PROMO_DISCOUNTS[normalized_code]
        return round(subtotal * (100 - discount_percent) / 100)
