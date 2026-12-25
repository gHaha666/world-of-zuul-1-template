package cn.edu.whut.sept.zuul.command;

import cn.edu.whut.sept.zuul.Command;
import cn.edu.whut.sept.zuul.Player;
import java.io.PrintStream;

/** 沿指定方向移动。 */
final class GoCommand implements CommandHandler {
    /** {@inheritDoc} */
    @Override
    public boolean execute(Command command, Player player, PrintStream out) {
        out.println(command.hasSecondWord() ? player.move(command.getSecondWord()) : "Go where?");
        return false;
    }
}
