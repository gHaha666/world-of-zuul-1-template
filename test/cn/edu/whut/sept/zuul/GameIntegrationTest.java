package cn.edu.whut.sept.zuul;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Test;

/** 从真实入口执行命令脚本，检查输出的先后关系。 */
class GameIntegrationTest {
    private String play(String... commands) {
        InputStream input = System.in;
        PrintStream output = System.out;
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        String script = String.join("\n", commands) + "\n";
        try (PrintStream capture = new PrintStream(bytes, true, StandardCharsets.UTF_8)) {
            System.setIn(new ByteArrayInputStream(script.getBytes(StandardCharsets.UTF_8)));
            System.setOut(capture);
            Main.main(new String[0]);
        } finally {
            System.setIn(input);
            System.setOut(output);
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
}
