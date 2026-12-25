package cn.edu.whut.sept.zuul.command;

import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;

/** 识别、分派和帮助共用一张有序命令表。 */
public final class CommandRegistry {
    /** 命令名与执行对象的映射。 */
    private final Map<String, CommandHandler> handlers = new LinkedHashMap<>();

    /** 注册游戏内置命令。 */
    public CommandRegistry() {
        register("go", new GoCommand());
        register("quit", new QuitCommand());
        register("help", new HelpCommand(this));
        register("take", new TakeCommand());
        register("drop", new DropCommand());
        register("items", new ItemsCommand());
        register("eat", new EatCommand());
        register("back", new BackCommand());
        register("look", new LookCommand());
    }

    /**
     * 添加单词命令，忽略大小写。
     * @param word 命令名
     * @param handler 处理器
     * @throws IllegalArgumentException 命令名不合法或已存在
     */
    public void register(String word, CommandHandler handler) {
        if (!word.matches("[a-zA-Z]+")
                || handlers.putIfAbsent(word.toLowerCase(Locale.ROOT), Objects.requireNonNull(handler)) != null) {
            throw new IllegalArgumentException("Invalid or duplicate command: " + word);
        }
    }

    /**
     * 查找处理器。
     * @param word 输入的命令名
     * @return 未知命令返回 null，否则返回对应处理器
     */
    public CommandHandler find(String word) {
        return word == null ? null : handlers.get(word.toLowerCase(Locale.ROOT));
    }

    /**
     * 列出命令。
     * @return 按注册顺序排列的命令名
     */
    public String names() {
        return String.join("  ", handlers.keySet());
    }
}
