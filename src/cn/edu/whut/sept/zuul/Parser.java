package cn.edu.whut.sept.zuul;

import java.util.Scanner;

/**
 * 从标准输入读取一行并识别前两个词。
 */
public class Parser {
    /**
     * 用于校验命令词的词表。
     */
    private CommandWords commands;
    /**
     * 从标准输入读取整行的扫描器。
     */
    private Scanner reader;

    /**
     * 初始化命令表并绑定当前标准输入。
     */
    public Parser() {
        commands = new CommandWords();
        reader = new Scanner(System.in);
    }

    /**
     * 输出提示符，读取一行并保留前两个词。
     * @return 解析结果，空行和未知词均产生未知命令
     * @throws java.util.NoSuchElementException 输入流已结束时抛出
     */
    public Command getCommand() {
        String inputLine;
        String word1 = null;
        String word2 = null;

        System.out.print("> ");

        inputLine = reader.nextLine();

        Scanner tokenizer = new Scanner(inputLine);
        if (tokenizer.hasNext()) {
            word1 = tokenizer.next();
            if (tokenizer.hasNext()) {
                word2 = tokenizer.next();
            }
        }

        // 未知命令仍保留第二个词，便于区分空行和带参数的输入。
        if (commands.isCommand(word1)) {
            return new Command(word1, word2);
        } else {
            return new Command(null, word2);
        }
    }

    /**
     * 输出可用的命令列表。
     */
    public void showCommands() {
        commands.showAll();
    }
}
