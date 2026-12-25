package cn.edu.whut.sept.zuul.command;

import cn.edu.whut.sept.zuul.Command;
import cn.edu.whut.sept.zuul.Player;
import java.io.PrintStream;

/** 只读查看房间及物品。 */
final class LookCommand implements CommandHandler {
    /** {@inheritDoc} */
    @Override
    public boolean execute(Command command, Player player, PrintStream out) {
        out.println(command.hasSecondWord() ? "Usage: look" : player.getRoom().getLongDescription());
        return false;
    }
}
