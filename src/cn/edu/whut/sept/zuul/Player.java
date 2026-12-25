package cn.edu.whut.sept.zuul;

import java.util.ArrayDeque;
import java.util.Deque;

/** 持有玩家身份和当前位置。 */
public final class Player {
    /** 背包在移动和回退中保持不变。 */
    private final Inventory bag = new Inventory();
    /** 本局最大负重，单位为千克。 */
    private int maxWeight = 5;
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

    /**
     * 拾取前先校验重量，失败时地面清单不变。
     * @param itemName 物品名
     * @return 操作提示
     */
    public String take(String itemName) {
        Item item = room.items().find(itemName);
        if (item == null) {
            return "Item not here.";
        }
        if (bag.weight() + item.getWeight() > maxWeight) {
            return "Too heavy! Drop something or eat a cookie.";
        }
        if (!bag.add(item)) {
            return "Already carrying that item.";
        }
        room.items().remove(itemName);
        return "Taken: " + item.getName();
    }

    /**
     * 在当前房间放下物品。
     * @param itemName 物品名，all 表示全部
     * @return 操作提示
     */
    public String drop(String itemName) {
        if ("all".equalsIgnoreCase(itemName)) {
            if (bag.isEmpty()) {
                return "Bag is empty.";
            }
            return bag.moveAllTo(room.items()) ? "Dropped all items." : "Duplicate item in room.";
        }
        Item item = bag.find(itemName);
        if (item == null) {
            return "You are not carrying that.";
        }
        if (!room.items().add(item)) {
            return "Duplicate item in room.";
        }
        bag.remove(itemName);
        return "Dropped: " + item.getName();
    }

    /**
     * 先吃背包中的饼干，满载时也可直接吃地上的饼干。
     * @param itemName 食物名
     * @return 新上限或失败提示
     */
    public String eat(String itemName) {
        if (!"cookie".equalsIgnoreCase(itemName)) {
            return "Only a cookie is edible.";
        }
        if (bag.remove("cookie") == null && room.items().remove("cookie") == null) {
            return "No cookie here or in your bag.";
        }
        maxWeight += 5;
        return "Cookie eaten. Capacity: " + maxWeight + " kg";
    }

    /**
     * 列出两处物品和负重。
     * @return 房间与背包清单
     */
    public String items() {
        return "Room items:" + room.items().describe() + "\nBag:" + bag.describe()
                + "\nLoad: " + bag.weight() + "/" + maxWeight + " kg";
    }

}
