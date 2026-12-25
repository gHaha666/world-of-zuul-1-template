package cn.edu.whut.sept.zuul.command;

import cn.edu.whut.sept.zuul.Command;
import cn.edu.whut.sept.zuul.Player;
import java.io.PrintStream;

/** 按完整名称拾取物品。 */
final class TakeCommand implements CommandHandler {
    /** {@inheritDoc} */
    @Override
    public boolean execute(Command command, Player player, PrintStream out) {
        out.println(command.hasSecondWord() ? player.take(command.getSecondWord()) : "Usage: take <item>");
        return false;
    }
}
