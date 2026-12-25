package cn.edu.whut.sept.zuul;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import cn.edu.whut.sept.zuul.command.CommandRegistry;
import org.junit.jupiter.api.Test;

/** 单行解析不需要替换系统输入。 */
class ParserTest {
    private Command parse(String line) {
        return new Parser(new CommandRegistry()).parseLine(line);
    }

    @Test
    void preservesMultiWordArgument() {
        assertEquals("tool kit", parse("GO Tool   Kit").getSecondWord());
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
