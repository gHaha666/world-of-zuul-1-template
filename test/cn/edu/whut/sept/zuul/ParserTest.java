package cn.edu.whut.sept.zuul;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Test;

/** 原版解析器构造时绑定标准输入，测试结束后必须恢复。 */
class ParserTest {
    private Command parse(String line) {
        InputStream original = System.in;
        try {
            System.setIn(new ByteArrayInputStream((line + "\n").getBytes(StandardCharsets.UTF_8)));
            return new Parser().getCommand();
        } finally {
            System.setIn(original);
        }
    }

    @Test
    void ignoresSurroundingWhitespace() {
        Command command = parse("  go   south  ");
        assertEquals("go", command.getCommandWord());
        assertEquals("south", command.getSecondWord());
    }

    @Test
    void helpNeedsNoArgument() {
        Command command = parse("help");
        assertFalse(command.isUnknown());
        assertFalse(command.hasSecondWord());
    }

    @Test
    void blankInputIsUnknown() {
        assertTrue(parse("   ").isUnknown());
    }

    @Test
    void unknownVerbPreservesArgument() {
        Command command = parse("xyz north");
        assertTrue(command.isUnknown());
        assertEquals("north", command.getSecondWord());
    }
}
