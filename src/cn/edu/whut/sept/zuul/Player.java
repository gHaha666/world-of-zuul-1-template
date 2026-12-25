package cn.edu.whut.sept.zuul;

import java.util.ArrayDeque;
import java.util.Deque;

/** 持有玩家身份和当前位置。 */
public final class Player {
    /** 栈顶保存最近一次成功移动的出发点。 */
    private final Deque<Room> history = new ArrayDeque<>();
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
        Room destination = next.enterFrom(room);
        if (destination == null) {
            return "No available destination.";
        }
        // 确认最终落点后只记录一次，传送入口不会进入历史。
        history.push(room);
        room = destination;
        String notice = next == destination ? "" : "Transported!\n";
        return notice + room.getLongDescription();
    }

    /**
     * 回退不产生新的移动记录。
     * @return 上一位置或空栈提示
     */
    public String back() {
        if (history.isEmpty()) {
            return "There is nowhere to go back to.";
        }
        room = history.pop();
        return room.getLongDescription();
    }
}
