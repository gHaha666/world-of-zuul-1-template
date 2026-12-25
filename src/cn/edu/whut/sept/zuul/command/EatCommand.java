package cn.edu.whut.sept.zuul.command;

import cn.edu.whut.sept.zuul.Command;
import cn.edu.whut.sept.zuul.Player;
import java.io.PrintStream;

/** 使用魔法饼干。 */
final class EatCommand implements CommandHandler {
    /** {@inheritDoc} */
    @Override
    public boolean execute(Command command, Player player, PrintStream out) {
        out.println(command.hasSecondWord() ? player.eat(command.getSecondWord()) : "Usage: eat cookie");
        return false;
    }
}
