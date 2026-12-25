package cn.edu.whut.sept.zuul;

import java.util.LinkedHashMap;

/**
 * 表示一个地点，保存房间说明和按方向索引的相邻房间。
 */
public class Room {
    /** 留在此处的物品。 */
    private final Inventory items = new Inventory();

    /**
     * 描述玩家所在地点的短语。
     */
    private String description;
    /**
     * 方向到目标房间的映射。
     */
    private LinkedHashMap<String, Room> exits;

    /**
     * 创建没有出口的房间。
     * @param description 地点描述
     */
    public Room(String description) {
        this.description = description;
        exits = new LinkedHashMap<>();
    }

    /**
     * 设置单向出口。相同方向的新目标会覆盖旧目标。
     * @param direction 出口方向
     * @param neighbor 该方向通往的房间
     */
    public void setExit(String direction, Room neighbor) {
        exits.put(direction, neighbor);
    }

    /**
     * 读取地点描述。
     * @return 不含出口的房间说明
     */
    public String getShortDescription() {
        return description;
    }

    /**
     * 组合当前位置和出口提示。
     * @return 分行显示的地点及可用方向
     */
    public String getLongDescription() {
        return "You are " + description + ".\n" + getExitString() + "\nRoom items:" + items.describe();
    }

    /**
     * 从出口表中提取方向，按设置顺序排列。
     * @return 以 Exits: 开头的方向列表
     */
    private String getExitString() {
        StringBuilder text = new StringBuilder("Exits:");
        for (String exit : exits.keySet()) {
            text.append(" ").append(exit);
        }
        return text.toString();
    }

    /**
     * 查询一个方向的出口。
     * @param direction 要查询的方向
     * @return 相邻房间，无出口时为 null
     */
    public Room getExit(String direction) {
        return exits.get(direction);
    }

    /**
     * 访问地面物品。
     * @return 本房间的清单
     */
    public Inventory items() {
        return items;
    }


    /**
     * 解析进入这个房间后的实际位置。
     * @param source 移动前所在的房间
     * @return 普通房间返回自身，无法抵达时返回 null
     */
    public Room enterFrom(Room source) {
        return this;
    }

}
