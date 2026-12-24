package cn.edu.whut.sept.zuul;

/**
 * 启动校园探险游戏。
 */
public class Main {
    /**
     * 创建一局游戏并开始读取命令。
     * @param args 命令行参数，当前未使用
     */
    public static void main(String[] args) {
        Game game = new Game();
        game.play();
    }
}
