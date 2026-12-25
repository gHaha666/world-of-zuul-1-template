package cn.edu.whut.sept.zuul;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

import java.util.List;
import java.util.Random;
import org.junit.jupiter.api.Test;

/** 随机传送的目标约束。 */
class TransporterRoomTest {
    @Test
    void fixedSeed() {
        Room a = new Room("a");
        Room b = new Room("b");
        Room entry = new TransporterRoom(List.of(a, b), new Random(1));
        assertSame(b, entry.enterFrom(new Room("outside")));
    }

    @Test
    void noValidTarget() {
        Room start = new Room("start");
        Room empty = new TransporterRoom(List.of(), new Random());
        assertNull(empty.enterFrom(start));
        assertNull(new TransporterRoom(List.of(start, empty), new Random()).enterFrom(start));
    }

    @Test
    void drawsOnEachVisit() {
        Room start = new Room("start");
        Room entry = new TransporterRoom(List.of(new Room("a"), new Room("b")), new Random(1));
        assertEquals("b", entry.enterFrom(start).getShortDescription());
        assertEquals("a", entry.enterFrom(start).getShortDescription());
    }

    @Test
    void ordinaryRoomKeepsVisitor() {
        Room room = new Room("lab");
        assertSame(room, room.enterFrom(new Room("outside")));
    }
}
