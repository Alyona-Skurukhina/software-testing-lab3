import pytest
from src.product import Product
from src.cart import ShoppingCart


@pytest.fixture
def sample_products():
    return {
        "kb": Product("item_101", "Механическая клавиатура", 450000, 4),
        "mouse": Product("item_102", "Беспроводная мышь", 220000, 8),
        "pad": Product("item_103", "Коврик для мыши", 80000, 0),
    }


def test_product_creation_and_validation():
    item = Product("item_1", "Монитор", 1500000, 3)
    assert item.id == "item_1"
    assert item.name == "Монитор"
    assert item.price == 1500000
    assert item.stock == 3

    with pytest.raises(ValueError):
        Product("item_2", "Брак", -100, 1)

    with pytest.raises(ValueError):
        Product("item_3", "Ошибка склада", 100, -5)


def test_add_items_successfully(sample_products):
    cart = ShoppingCart()
    cart.add_item(sample_products["kb"])
    cart.add_item(sample_products["mouse"], 2)
    cart.add_item(sample_products["kb"], 2)

    assert cart.items == {"item_101": 3, "item_102": 2}


def test_add_item_errors(sample_products):
    cart = ShoppingCart()

    with pytest.raises(TypeError):
        cart.add_item("item_101", 1)

    with pytest.raises(ValueError):
        cart.add_item(sample_products["kb"], 0)

    with pytest.raises(ValueError):
        cart.add_item(sample_products["kb"], -2)

    with pytest.raises(ValueError):
        cart.add_item(sample_products["kb"], True)

    with pytest.raises(ValueError):
        cart.add_item(sample_products["pad"], 1)

    cart.add_item(sample_products["kb"], 3)
    with pytest.raises(ValueError):
        cart.add_item(sample_products["kb"], 2)


def test_remove_items(sample_products):
    cart = ShoppingCart()
    cart.add_item(sample_products["kb"], 4)
    cart.add_item(sample_products["mouse"], 2)

    # Частичное удаление
    cart.remove_item("item_101", 1)
    assert cart.items["item_101"] == 3

    # Удаление оставшегося точного количества
    cart.remove_item("item_101", 3)
    assert "item_101" not in cart.items

    # Полное удаление позиции без указания количества
    cart.remove_item("item_102")
    assert cart.items == {}


def test_remove_item_errors(sample_products):
    cart = ShoppingCart()

    with pytest.raises(KeyError):
        cart.remove_item("non_existent")

    cart.add_item(sample_products["kb"], 2)

    with pytest.raises(ValueError):
        cart.remove_item("item_101", 0)

    with pytest.raises(ValueError):
        cart.remove_item("item_101", 1.5)

    with pytest.raises(ValueError):
        cart.remove_item("item_101", 5)


def test_calculate_total_and_promocodes(sample_products):
    cart = ShoppingCart()
    assert cart.calculate_total() == 0

    cart.add_item(sample_products["kb"], 1)      # 4500.00
    cart.add_item(sample_products["mouse"], 2)   # 4400.00
    assert cart.calculate_total() == 890000

    # Проверка скидки 15% и нечувствительности к регистру/пробелам
    assert cart.calculate_total(" welcome15 ") == 756500
    # Проверка скидки 25%
    assert cart.calculate_total("MEGA25") == 667500

    with pytest.raises(ValueError):
        cart.calculate_total("EXPIRED50")
