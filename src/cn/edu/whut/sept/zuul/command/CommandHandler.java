package cn.edu.whut.sept.zuul.command;

import cn.edu.whut.sept.zuul.Command;
import cn.edu.whut.sept.zuul.Player;
import java.io.PrintStream;

/** 一条命令的行为。 */
@FunctionalInterface
public interface CommandHandler {
    /**
     * 执行解析后的输入。
     * @param command 命令及其完整参数
     * @param player 当前玩家
     * @param out 本局的输出流
     * @return 是否结束本局
     */
    boolean execute(Command command, Player player, PrintStream out);
}
