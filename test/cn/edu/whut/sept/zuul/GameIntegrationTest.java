package cn.edu.whut.sept.zuul;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Test;

/** 从真实入口执行命令脚本，检查输出的先后关系。 */
class GameIntegrationTest {
    private String play(String... commands) {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        String script = String.join("\n", commands) + "\n";
        try (PrintStream capture = new PrintStream(bytes, true, StandardCharsets.UTF_8)) {
            new Game(new ByteArrayInputStream(script.getBytes(StandardCharsets.UTF_8)), capture).play();
        }
        return bytes.toString(StandardCharsets.UTF_8);
    }

    private void assertSequence(String text, String... fragments) {
        int from = 0;
        for (String fragment : fragments) {
            int index = text.indexOf(fragment, from);
            assertTrue(index >= 0, "缺少预期输出或顺序不对：" + fragment + "\n" + text);
            from = index + fragment.length();
        }
    }

    @Test
    void invalidMovesLeavePlayerAtEntrance() {
        String text = play("go", "go north", "go south", "go east", "quit");
        assertSequence(text, "outside the main entrance", "Go where?", "There is no door!",
                "in a computing lab", "in the computing admin office", "Good bye.");
    }

    @Test
    void quitWithArgumentKeepsLoopRunning() {
        String text = play("quit now", "help", "quit");
        assertSequence(text, "Quit what?", "Your command words are:", "go", "quit", "help", "Good bye.");
    }

    @Test
    void unknownCommandDoesNotEndGame() {
        String text = play("xyz", "go west", "go east", "go east", "quit");
        assertSequence(text, "I don't know", "in the campus pub", "outside the main entrance",
                "in a lecture theater", "Good bye.");
    }

    @Test
    void endOfInputStopsCleanly() {
        assertSequence(play("help"), "Your command words", "Good bye.");
    }


    @Test
    void fullBagCanUseGroundCookieThenReturnFromTransport() {
        String script = String.join("\n", "go south", "LOOK", "take Tool Kit", "take book", "take key",
                "items", "eat cookie", "eat cookie", "take key", "items", "go east", "drop book", "drop all",
                "items", "go north", "back", "go south", "back", "back", "back", "quit");
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (PrintStream out = new PrintStream(bytes, true, StandardCharsets.UTF_8)) {
            new Game(new ByteArrayInputStream(script.getBytes(StandardCharsets.UTF_8)), out,
                    new java.util.Random(2)).play();
        }
        assertSequence(bytes.toString(StandardCharsets.UTF_8), "Taken: tool kit", "Too heavy", "key (1 kg)",
                "Load: 5/5", "Capacity: 10", "No cookie", "Taken: key", "Load: 6/10", "Dropped: book",
                "Dropped all", "Total: 6 kg", "Load: 0/10", "no door", "computing lab", "Transported!",
                "computing lab", "main entrance", "nowhere", "Good bye.");
    }

}
