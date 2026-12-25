package cn.edu.whut.sept.zuul;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

/** 物品构造边界。 */
class ItemTest {
    @Test
    void showsDescription() {
        assertEquals("key (1 kg) - brass", new Item("key", "brass", 1).toString());
    }

    @Test
    void normalizesSpaces() {
        assertEquals("tool kit", new Item(" tool   kit ", "tools", 3).getName());
    }

    @Test
    void negativeWeight() {
        assertThrows(IllegalArgumentException.class, () -> new Item("a", "b", -1));
    }

    @Test
    void blankName() {
        assertThrows(IllegalArgumentException.class, () -> new Item(" ", "b", 0));
    }

    @Test
    void nullNameIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> new Item(null, "spare", 0));
    }

}
