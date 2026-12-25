package cn.edu.whut.sept.zuul.command;

import cn.edu.whut.sept.zuul.Command;
import cn.edu.whut.sept.zuul.Player;
import java.io.PrintStream;

/** 实时显示命令表。 */
final class HelpCommand implements CommandHandler {
    /** 识别和执行共用的命令表。 */
    private final CommandRegistry registry;

    /**
     * 共享当前命令表。
     * @param registry 游戏正在使用的注册表
     */
    HelpCommand(CommandRegistry registry) {
        this.registry = registry;
    }

    /** {@inheritDoc} */
    @Override
    public boolean execute(Command command, Player player, PrintStream out) {
        out.println("You are lost. You are alone. You wander");
        out.println("around at the university.");
        out.println("Your command words are:");
        out.println(registry.names());
        return false;
    }
}
