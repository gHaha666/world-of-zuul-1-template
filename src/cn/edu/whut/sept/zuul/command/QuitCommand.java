package cn.edu.whut.sept.zuul.command;

import cn.edu.whut.sept.zuul.Command;
import cn.edu.whut.sept.zuul.Player;
import java.io.PrintStream;

/** 只允许无参退出。 */
final class QuitCommand implements CommandHandler {
    /** {@inheritDoc} */
    @Override
    public boolean execute(Command command, Player player, PrintStream out) {
        if (!command.hasSecondWord()) {
            return true;
        }
        out.println("Quit what?");
        return false;
    }
}
