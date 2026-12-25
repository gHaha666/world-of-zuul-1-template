package cn.edu.whut.sept.zuul;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Random;
import org.junit.jupiter.api.Test;

/** 验证移动与回退的顺序。 */
class PlayerTest {
    private final Room start = new Room("start");
    private final Room lab = new Room("lab");
    private final Player player = new Player("Sam", start);

    PlayerTest() {
        start.setExit("south", lab);
    }

    @Test
    void startsAtEntrance() {
        assertEquals("Sam", player.getName());
        assertSame(start, player.getRoom());
    }

    @Test
    void successfulMove() {
        player.move("south");
        assertSame(lab, player.getRoom());
    }

    @Test
    void noHistory() {
        assertTrue(player.back().contains("nowhere"));
        assertSame(start, player.getRoom());
    }

    @Test
    void multipleSteps() {
        lab.setExit("east", new Room("office"));
        player.move("south");
        player.move("east");
        player.back();
        assertSame(lab, player.getRoom());
        player.back();
        assertSame(start, player.getRoom());
    }

    @Test
    void failedMoveDoesNotPush() {
        player.move("south");
        player.move("west");
        player.back();
        assertSame(start, player.getRoom());
    }

    @Test
    void repeatedVisit() {
        lab.setExit("north", start);
        player.move("south");
        player.move("north");
        player.back();
        assertSame(lab, player.getRoom());
    }

    @Test
    void returnsBeforeTransport() {
        Room pub = new Room("pub");
        lab.setExit("south", new TransporterRoom(List.of(pub), new Random()));
        player.move("south");
        player.move("south");
        assertSame(pub, player.getRoom());
        player.back();
        assertSame(lab, player.getRoom());
    }

    @Test
    void failedTransportPreservesLocationAndHistory() {
        player.move("south");
        lab.setExit("east", new TransporterRoom(List.of(lab), new Random(1)));
        assertTrue(player.move("east").contains("No available destination"));
        assertSame(lab, player.getRoom());
        player.back();
        assertSame(start, player.getRoom());
    }

}
