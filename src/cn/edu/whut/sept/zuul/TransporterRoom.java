package cn.edu.whut.sept.zuul;

import java.util.List;
import java.util.Random;
import java.util.stream.Collectors;

/** 玩家进入后立即落到另一个普通房间。 */
public final class TransporterRoom extends Room {
    /** 候选房间快照。 */
    private final List<Room> targets;
    /** 每次进入时重新抽取目标。 */
    private final Random random;

    /**
     * 创建传送入口。
     * @param targets 候选房间
     * @param random 可复现的随机源
     */
    public TransporterRoom(List<Room> targets, Random random) {
        super("in the transporter");
        this.targets = List.copyOf(targets);
        this.random = random;
    }

    /** {@inheritDoc} */
    @Override
    public Room enterFrom(Room source) {
        List<Room> choices = targets.stream()
                .filter(room -> room != source && !(room instanceof TransporterRoom))
                .collect(Collectors.toList());
        return choices.isEmpty() ? null : choices.get(random.nextInt(choices.size()));
    }
}
