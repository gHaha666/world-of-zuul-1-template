package cn.edu.whut.sept.zuul;

/** 持有玩家身份和当前位置。 */
public final class Player {
    /** 玩家姓名。 */
    private final String name;
    /** 玩家当前所在的房间。 */
    private Room room;

    /**
     * 放置玩家。
     * @param name 姓名
     * @param start 起点
     */
    public Player(String name, Room start) {
        this.name = name;
        room = start;
    }

    /**
     * 读取身份。
     * @return 玩家姓名
     */
    public String getName() {
        return name;
    }

    /**
     * 查询当前位置。
     * @return 所在房间
     */
    public Room getRoom() {
        return room;
    }

    /**
     * 尝试移动。
     * @param direction 出口方向
     * @return 新位置或失败提示
     */
    public String move(String direction) {
        Room next = room.getExit(direction);
        if (next == null) {
            return "There is no door!";
        }
        room = next;
        return room.getLongDescription();
    }
}
