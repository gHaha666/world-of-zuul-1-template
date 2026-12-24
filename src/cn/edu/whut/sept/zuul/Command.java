package cn.edu.whut.sept.zuul;

/**
 * 保存一行输入中识别出的命令词和可选参数。
 */
public class Command {
    /**
     * 合法的命令词，无法识别时为 null。
     */
    private String commandWord;
    /**
     * 第二个词，缺省时为 null。
     */
    private String secondWord;

    /**
     * 保存解析结果。
     * @param firstWord 合法命令词，未知时为 null
     * @param secondWord 第二个词，没有时为 null
     */
    public Command(String firstWord, String secondWord) {
        commandWord = firstWord;
        this.secondWord = secondWord;
    }

    /**
     * 读取命令词。
     * @return 命令词或表示未知的 null
     */
    public String getCommandWord() {
        return commandWord;
    }

    /**
     * 读取参数。
     * @return 第二个词，缺省时为 null
     */
    public String getSecondWord() {
        return secondWord;
    }

    /**
     * 判断命令是否无法识别。
     * @return 命令词为 null 时返回 true
     */
    public boolean isUnknown() {
        return (commandWord == null);
    }

    /**
     * 检查输入是否包含第二个词。
     * @return 存在参数时返回 true
     */
    public boolean hasSecondWord() {
        return (secondWord != null);
    }
}
