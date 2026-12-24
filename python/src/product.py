from dataclasses import dataclass


@dataclass(frozen=True)
class Product:
    id: str
    name: str
    price: int  # стоимость в копейках для точных расчетов
    stock: int

    def __post_init__(self):
        if self.price < 0:
            raise ValueError("Цена товара не может быть отрицательной")
        if self.stock < 0:
            raise ValueError("Остаток на складе не может быть отрицательным")
