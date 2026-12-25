package cn.edu.whut.sept.zuul;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/** 验证出口的方向性及房间描述。 */
class RoomTest {
    @Test
    void exitDoesNotCreateReturnPath() {
        Room start = new Room("outside");
        Room lab = new Room("in lab");
        start.setExit("south", lab);
        assertSame(lab, start.getExit("south"));
        assertNull(lab.getExit("north"));
    }

    @Test
    void changingOneExitPreservesOthers() {
        Room room = new Room("outside");
        Room lab = new Room("in lab");
        room.setExit("east", lab);
        room.setExit("south", lab);
        Room theater = new Room("in theater");
        room.setExit("east", theater);
        assertSame(theater, room.getExit("east"));
        assertSame(lab, room.getExit("south"));
    }

    @Test
    void descriptionIncludesBothDirectionsInAnyOrder() {
        Room room = new Room("outside");
        room.setExit("east", new Room("in theater"));
        room.setExit("west", new Room("in pub"));
        assertEquals("outside", room.getShortDescription());
        String text = room.getLongDescription();
        assertTrue(text.startsWith("You are outside.\nExits:"));
        assertTrue(text.contains("east") && text.contains("west"));
    }

    @Test
    void emptyRoomShowsZero() {
        assertTrue(new Room("lab").getLongDescription().contains("Total: 0 kg"));
    }

    @Test
    void findsAndRemovesIgnoringCase() {
        Inventory items = new Room("lab").items();
        Item key = new Item("Key", "brass", 1);
        items.add(key);
        assertSame(key, items.find("KEY"));
        assertSame(key, items.remove("key"));
        assertNull(items.find("key"));
    }

    @Test
    void lookingTwiceKeepsBothItems() {
        Room lab = new Room("lab");
        lab.items().add(new Item("book", "Java", 2));
        lab.items().add(new Item("tool kit", "Tools", 3));
        String first = lab.getLongDescription();
        assertTrue(first.contains("Total: 5 kg"));
        assertEquals(first, lab.getLongDescription());
    }

}
