package cn.edu.whut.sept.zuul;

/**
 * 管理校园地图、玩家当前位置和命令循环。
 * @author Michael Kölling and David J. Barnes
 * @version 1.0
 */
public class Game {
    /**
     * 读取控制台命令的解析器。
     */
    private Parser parser;
    /**
     * 玩家当前所在的房间。
     */
    private Room currentRoom;

    /**
     * 创建地图并连接控制台输入。
     */
    public Game() {
        createRooms();
        parser = new Parser();
    }

    /**
     * 建立五个房间的有向出口，并将校门设为起点。
     */
    private void createRooms() {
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

        currentRoom = outside;
    }

    /**
     * 显示欢迎信息并逐条执行命令，直到收到有效的退出指令。
     */
    public void play() {
        printWelcome();

        boolean finished = false;
        while (!finished) {
            Command command = parser.getCommand();
            finished = processCommand(command);
        }
        System.out.println("Thank you for playing.  Good bye.");
    }

    /**
     * 显示操作提示和起点的房间描述。
     */
    private void printWelcome() {
        System.out.println();
        System.out.println("Welcome to the World of Zuul!");
        System.out.println("World of Zuul is a new, incredibly boring adventure game.");
        System.out.println("Type 'help' if you need help.");
        System.out.println();
        System.out.println(currentRoom.getLongDescription());
    }

    /**
     * 执行一条命令，未知命令只显示提示。
     * @param command 解析器产生的命令
     * @return 仅当玩家确认退出（quit 不带参数）时返回 true
     */
    private boolean processCommand(Command command) {
        boolean wantToQuit = false;

        if (command.isUnknown()) {
            System.out.println("I don't know what you mean...");
            return false;
        }

        String commandWord = command.getCommandWord();
        if (commandWord.equals("help")) {
            printHelp();
        } else if (commandWord.equals("go")) {
            goRoom(command);
        } else if (commandWord.equals("quit")) {
            wantToQuit = quit(command);
        }
        return wantToQuit;
    }

    /**
     * 输出游戏背景和当前支持的命令。
     */
    private void printHelp() {
        System.out.println("You are lost. You are alone. You wander");
        System.out.println("around at the university.");
        System.out.println();
        System.out.println("Your command words are:");
        parser.showCommands();
    }

    /**
     * 尝试沿指定出口移动。缺少方向或出口不存在时保留当前位置。
     * @param command 第二个词表示方向的移动命令
     */
    private void goRoom(Command command) {
        if (!command.hasSecondWord()) {
            System.out.println("Go where?");
            return;
        }

        String direction = command.getSecondWord();

        Room nextRoom = currentRoom.getExit(direction);

        if (nextRoom == null) {
            System.out.println("There is no door!");
        } else {
            currentRoom = nextRoom;
            System.out.println(currentRoom.getLongDescription());
        }
    }

    /**
     * 检查退出命令。携带参数时提示错误并继续游戏。
     * @param command 待检查的退出命令
     * @return 没有附加参数时返回 true
     */
    private boolean quit(Command command) {
        if (command.hasSecondWord()) {
            System.out.println("Quit what?");
            return false;
        } else {
            return true;
        }
    }
}
