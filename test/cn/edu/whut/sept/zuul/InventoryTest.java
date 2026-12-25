package cn.edu.whut.sept.zuul;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/** 背包边界和地面物品归属。 */
class InventoryTest {
    private final Room lab = new Room("lab");
    private final Player player = new Player("Sam", lab);
    private final Item key = new Item("key", "Office key", 1);

    InventoryTest() {
        lab.items().add(key);
        lab.items().add(new Item("tool kit", "Tools", 3));
        lab.items().add(new Item("book", "Java", 2));
    }

    @Test
    void successfulPickup() {
        player.take("tool kit");
        assertNull(lab.items().find("tool kit"));
        assertTrue(player.items().contains("Load: 3/5 kg"));
    }

    @Test
    void exactLimit() {
        player.take("tool kit");
        player.take("book");
        assertTrue(player.items().contains("Load: 5/5 kg"));
    }

    @Test
    void overweightLeavesKey() {
        player.take("tool kit");
        player.take("book");
        assertTrue(player.take("key").contains("Too heavy"));
        assertSame(key, lab.items().find("key"));
    }

    @Test
    void missingItem() {
        assertTrue(player.take("coin").contains("not here"));
    }

    @Test
    void cannotDuplicate() {
        player.take("key");
        player.take("key");
        assertTrue(player.items().contains("Load: 1/5 kg"));
    }

    @Test
    void dropsAtDestination() {
        Room office = new Room("office");
        lab.setExit("east", office);
        player.take("key");
        player.move("east");
        player.drop("key");
        player.back();
        assertSame(key, office.items().find("key"));
        assertNull(lab.items().find("key"));
    }

    @Test
    void dropsAll() {
        player.take("key");
        player.take("book");
        player.drop("all");
        assertEquals(6, lab.items().weight());
        assertTrue(player.items().contains("Load: 0/5 kg"));
    }

    @Test
    void emptyBag() {
        assertTrue(player.drop("all").contains("empty"));
        assertTrue(player.drop("key").contains("not carrying"));
    }

    @Test
    void cookieFromBagOnlyOnce() {
        lab.items().add(new Item("cookie", "Magic", 1));
        player.take("cookie");
        player.eat("cookie");
        assertTrue(player.eat("cookie").contains("No cookie"));
        assertTrue(player.items().contains("Load: 0/10 kg"));
    }

    @Test
    void duplicateNamesCannotOverwriteEitherItem() {
        player.take("key");
        Item other = new Item("KEY", "Spare", 2);
        lab.items().add(other);
        assertTrue(player.take("key").contains("Already carrying"));
        assertTrue(player.drop("key").contains("Duplicate"));
        assertSame(other, lab.items().find("key"));
        lab.items().remove("key");
        player.drop("key");
        assertSame(key, lab.items().find("key"));
    }

    @Test
    void dropAllChecksConflictsBeforeMovingAnything() {
        player.take("book");
        player.take("key");
        lab.items().add(new Item("key", "Spare", 0));
        assertTrue(player.drop("all").contains("Duplicate"));
        assertNull(lab.items().find("book"));
        assertTrue(player.items().contains("Load: 3/5 kg"));
    }

}
