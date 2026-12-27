package store;

import java.util.Map;
import java.util.NoSuchElementException;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

class CartTest {
    private ShoppingCart cart;
    private Product keyboard;
    private Product mouse;
    private Product mousepad;

    @BeforeEach
    void init() {
        cart = new ShoppingCart();
        keyboard = new Product("item_101", "Механическая клавиатура", 450000L, 4);
        mouse = new Product("item_102", "Беспроводная мышь", 220000L, 8);
        mousepad = new Product("item_103", "Коврик для мыши", 80000L, 0);
    }

    @Test
    void testProductValidation() {
        Product monitor = new Product("item_1", "Монитор", 1500000L, 3);
        assertEquals("item_1", monitor.id());
        assertEquals("Монитор", monitor.name());
        assertEquals(1500000L, monitor.price());
        assertEquals(3, monitor.stock());

        assertThrows(IllegalArgumentException.class, () -> new Product("p_bad1", "Брак", -100L, 1));
        assertThrows(IllegalArgumentException.class, () -> new Product("p_bad2", "Ошибка", 100L, -5));
    }

    @Test
    void testAddItemsSuccessfully() {
        cart.addItem(keyboard);
        cart.addItem(mouse, 2);
        cart.addItem(keyboard, 2);

        assertEquals(Map.of("item_101", 3, "item_102", 2), cart.getItems());
    }

    @Test
    void testAddItemErrors() {
        assertThrows(IllegalArgumentException.class, () -> cart.addItem(null, 1));
        assertThrows(IllegalArgumentException.class, () -> cart.addItem(keyboard, 0));
        assertThrows(IllegalArgumentException.class, () -> cart.addItem(keyboard, -2));
        assertThrows(IllegalArgumentException.class, () -> cart.addItem(mousepad, 1));

        cart.addItem(keyboard, 3);
        assertThrows(IllegalArgumentException.class, () -> cart.addItem(keyboard, 2));
    }

    @Test
    void testRemoveItems() {
        cart.addItem(keyboard, 4);
        cart.addItem(mouse, 2);

        cart.removeItem("item_101", 1);
        assertEquals(3, cart.getItems().get("item_101"));

        cart.removeItem("item_101", 3);
        assertFalse(cart.getItems().containsKey("item_101"));

        cart.removeItem("item_102");
        assertTrue(cart.getItems().isEmpty());
    }

    @Test
    void testRemoveItemErrors() {
        assertThrows(NoSuchElementException.class, () -> cart.removeItem("missing"));

        cart.addItem(keyboard, 2);
        assertThrows(IllegalArgumentException.class, () -> cart.removeItem("item_101", 0));
        assertThrows(IllegalArgumentException.class, () -> cart.removeItem("item_101", -1));
        assertThrows(IllegalArgumentException.class, () -> cart.removeItem("item_101", 5));
    }

    @Test
    void testCalculateTotalAndPromocodes() {
        assertEquals(0L, cart.calculateTotal());

        cart.addItem(keyboard, 1);
        cart.addItem(mouse, 2);
        assertEquals(890000L, cart.calculateTotal());

        assertEquals(756500L, cart.calculateTotal(" welcome15 "));
        assertEquals(667500L, cart.calculateTotal("MEGA25"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"EXPIRED50", "", "   "})
    void testInvalidPromoCodes(String invalidCode) {
        assertThrows(IllegalArgumentException.class, () -> cart.calculateTotal(invalidCode));
    }
}
