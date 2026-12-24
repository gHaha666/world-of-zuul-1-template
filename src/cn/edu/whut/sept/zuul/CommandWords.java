package cn.edu.whut.sept.zuul;

/**
 * 维护原版允许的命令及其展示顺序。
 */
public class CommandWords {
    /**
     * 按帮助列表顺序排列的命令词。
     */
    private static final String[] validCommands = {
            "go", "quit", "help"
    };

    /**
     * 创建使用共享命令表的查询对象。
     */
    public CommandWords() {
    }

    /**
     * 按大小写精确匹配命令词。
     * @param aString 候选词，允许为 null
     * @return 候选词在命令表中时返回 true
     */
    public boolean isCommand(String aString) {
        for (int i = 0; i < validCommands.length; i++) {
            if (validCommands[i].equals(aString)) {
                return true;
            }
        }
        return false;
    }

    /**
     * 按定义顺序输出所有命令词并换行。
     */
    public void showAll() {
        for (String command : validCommands) {
            System.out.print(command + "  ");
        }
        System.out.println();
    }
}
