package cn.edu.whut.sept.zuul;

import cn.edu.whut.sept.zuul.command.CommandRegistry;
import java.util.Locale;

/** 解析单行输入，不直接读取控制台。 */
public final class Parser {
    /** 识别和执行共用的命令表。 */
    private final CommandRegistry registry;

    /**
     * 使用游戏的命令表。
     * @param registry 可用命令
     */
    public Parser(CommandRegistry registry) {
        this.registry = registry;
    }

    /**
     * 折叠空白并保留完整参数，允许多词名称。
     * @param line 不含换行符的输入
     * @return 空行或未注册词对应未知命令
     */
    public Command parseLine(String line) {
        String normalized = line.strip().toLowerCase(Locale.ROOT).replaceAll("\\s+", " ");
        String[] words = normalized.split(" ", 2);
        String verb = registry.find(words[0]) == null ? null : words[0];
        return new Command(verb, words.length == 2 ? words[1] : null);
    }
}
