package cn.edu.whut.sept.zuul;

import cn.edu.whut.sept.zuul.command.CommandHandler;
import cn.edu.whut.sept.zuul.command.CommandRegistry;
import java.io.InputStream;
import java.io.PrintStream;
import java.util.List;
import java.util.Random;
import java.util.Scanner;

/**
 * 管理校园地图、玩家当前位置和命令循环。
 * @author Michael Kölling and David J. Barnes
 * @version 1.0
 */
public class Game {
    /** 识别和执行共用的命令表。 */
    private final CommandRegistry registry = new CommandRegistry();
    /** 单行输入解析器。 */
    private final Parser parser = new Parser(registry);
    /** 本局玩家。 */
    private final Player player;
    /** 本局输入。 */
    private final Scanner input;
    /** 本局输出。 */
    private final PrintStream out;

    /** 使用控制台开始一局。 */
    public Game() {
        this(System.in, System.out);
    }

    /**
     * 由调用方管理两个流的生命周期。
     * @param input 输入流
     * @param out 输出流
     */
    public Game(InputStream input, PrintStream out) {
        this(input, out, new Random());
    }

    /**
     * 指定随机源以便重放同一局游戏。
     * @param input 输入流
     * @param out 输出流
     * @param random 随机源
     */
    public Game(InputStream input, PrintStream out, Random random) {
        this.input = new Scanner(input);
        this.out = out;
        player = new Player("Explorer", createRooms(random));
    }

    /**
     * 初始化校园地图。
     * @param random 随机源
     * @return 起点
     */
    private Room createRooms(Random random) {
        Room outside, theater, pub, lab, office;

        outside = new Room("outside the main entrance of the university");
        theater = new Room("in a lecture theater");
        pub = new Room("in the campus pub");
        lab = new Room("in a computing lab");
        office = new Room("in the computing admin office");

        // 每条出口只指向一个方向，返程需要单独设置。
        outside.setExit("east", theater);
        outside.setExit("south", lab);
        outside.setExit("west", pub);

        theater.setExit("west", outside);

        pub.setExit("east", outside);

        lab.setExit("north", outside);
        lab.setExit("east", office);

        office.setExit("west", lab);

        lab.items().add(new Item("tool kit", "Equipment for repairs", 3));
        lab.items().add(new Item("book", "Java handbook", 2));
        lab.items().add(new Item("key", "Office key", 1));
        pub.items().add(new Item("coffee", "A warm flask", 1));
        List<Room> rooms = List.of(outside, theater, pub, lab, office);
        Room bakery = rooms.get(random.nextInt(rooms.size()));
        bakery.items().add(new Item("cookie", "Magic cookie: eat to carry 5 kg more", 1));
        lab.setExit("south", new TransporterRoom(rooms, random));
        return outside;
    }

    /** 逐行分派，输入结束时正常退出。 */
    public void play() {
        out.println("Welcome to the World of Zuul!");
        out.println("Type 'help' if you need help.");
        out.println(player.getRoom().getLongDescription());
        while (true) {
            out.print("> ");
            out.flush();
            if (!input.hasNextLine()) {
                break;
            }
            Command command = parser.parseLine(input.nextLine());
            CommandHandler handler = registry.find(command.getCommandWord());
            if (handler == null) {
                out.println("I don't know what you mean...");
            } else if (handler.execute(command, player, out)) {
                break;
            }
        }
        out.println("Thank you for playing.  Good bye.");
    }
}
