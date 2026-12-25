package cn.edu.whut.sept.zuul;

import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

/** 按加入顺序保存房间或背包内的物品。 */
public final class Inventory {
    /** 名称使用小写键，展示时保留原名。 */
    private final Map<String, Item> items = new LinkedHashMap<>();

    /** 创建空清单。 */
    public Inventory() {
    }

    /**
     * 放入物品。
     * @param item 待放入的物品
     * @return 同名物品存在时返回 false
     */
    public boolean add(Item item) {
        return items.putIfAbsent(item.getName().toLowerCase(Locale.ROOT), item) == null;
    }

    /**
     * 查找物品。
     * @param name 物品名
     * @return 物品或 null
     */
    public Item find(String name) {
        return items.get(name.toLowerCase(Locale.ROOT));
    }

    /**
     * 移除物品。
     * @param name 物品名
     * @return 被移除的物品或 null
     */
    public Item remove(String name) {
        return items.remove(name.toLowerCase(Locale.ROOT));
    }

    /**
     * 计算总重量。
     * @return 总千克数
     */
    public long weight() {
        return items.values().stream().mapToLong(Item::getWeight).sum();
    }

    /**
     * 列出物品和总重。
     * @return 可直接显示的清单
     */
    public String describe() {
        StringBuilder text = new StringBuilder(items.isEmpty() ? " (empty)" : "");
        for (Item item : items.values()) {
            text.append("\n- ").append(item);
        }
        return text.append("\nTotal: ").append(weight()).append(" kg").toString();
    }

    /**
     * 将所有物品一次性移到另一份清单，同名冲突时保持原状。
     * @param target 目标清单
     * @return 是否成功
     */
    boolean moveAllTo(Inventory target) {
        if (items.keySet().stream().anyMatch(target.items::containsKey)) {
            return false;
        }
        target.items.putAll(items);
        items.clear();
        return true;
    }


    /**
     * 判断清单是否为空。
     * @return 无物品时为 true，零重量物品也算在内
     */
    boolean isEmpty() {
        return items.isEmpty();
    }

}
