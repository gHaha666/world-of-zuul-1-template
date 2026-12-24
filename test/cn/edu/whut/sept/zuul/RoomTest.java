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
}
