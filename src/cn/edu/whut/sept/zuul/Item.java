package cn.edu.whut.sept.zuul;

/** 具有唯一名称和重量的物品。 */
public final class Item {
    /** 供玩家输入的名称。 */
    private final String name;
    /** 查看物品时显示的说明。 */
    private final String description;
    /** 重量，单位为千克。 */
    private final int weight;

    /**
     * 创建物品。
     * @param name 名称
     * @param description 说明
     * @param weight 千克数
     * @throws IllegalArgumentException 名称为空或重量为负
     */
    public Item(String name, String description, int weight) {
        if (name == null || name.isBlank() || weight < 0) {
            throw new IllegalArgumentException("Invalid item");
        }
        this.name = name.strip().replaceAll("\\s+", " ");
        this.description = description;
        this.weight = weight;
    }

    /**
     * 读取名称。
     * @return 规范化的名称
     */
    public String getName() {
        return name;
    }

    /**
     * 查询重量。
     * @return 千克数
     */
    public int getWeight() {
        return weight;
    }

    /** {@inheritDoc} */
    @Override
    public String toString() {
        return name + " (" + weight + " kg) - " + description;
    }
}
