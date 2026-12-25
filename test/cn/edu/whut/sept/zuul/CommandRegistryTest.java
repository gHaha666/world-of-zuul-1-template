package cn.edu.whut.sept.zuul;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import cn.edu.whut.sept.zuul.command.CommandRegistry;
import org.junit.jupiter.api.Test;

/** 注册与帮助必须同步。 */
class CommandRegistryTest {
    private final CommandRegistry registry = new CommandRegistry();

    @Test
    void additionalHandlerCanRun() {
        registry.register("stop", (command, player, out) -> true);
        assertTrue(registry.find("stop").execute(new Command("stop", null), null, System.out));
    }

    @Test
    void duplicateDoesNotReplaceHandler() {
        assertThrows(IllegalArgumentException.class, () -> registry.register("Go", registry.find("help")));
    }

    @Test
    void unknownHasNoHandler() {
        assertNull(registry.find("xyz"));
    }

    @Test
    void helpIncludesNewName() {
        registry.register("info", registry.find("help"));
        assertTrue(registry.names().endsWith("  info"));
    }

    @Test
    void ignoresCase() {
        assertEquals(registry.find("go"), registry.find("GO"));
    }

    @Test
    void invalidNameDoesNotChangeHelp() {
        String before = registry.names();
        assertThrows(IllegalArgumentException.class, () -> registry.register("go north", registry.find("go")));
        assertEquals(before, registry.names());
    }

}
