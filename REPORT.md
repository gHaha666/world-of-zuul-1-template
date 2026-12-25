# 软件工程实践一 · World of Zuul

[开发计划](docs/PLAN.md) · [原版源码](https://github.com/gHaha666/world-of-zuul-1-template/tree/9c68839/src/cn/edu/whut/sept/zuul/) · [原版试玩](docs/baseline.txt) · [交付版试玩](docs/day2-output.txt) · [代码与测试](#64-最终验收)

## 1. 项目概述

原版用文本命令在校园内移动。第一阶段先记录原版对正确和错误输入的响应，再整理代码注释并建立回归测试。第二阶段分离命令处理，扩充物品、回退、背包和传送。

交付版本在 [README](README.md) 提供运行方法。建议先运行测试，再从校门向南进入实验室，用 `look` 观察物品，输入 `go south` 触发传送，最后用 `back` 验证回退。

### 1.1 复现原始版本

在 Windows、JDK 12.0.1 下，检出原始提交 `9c68839` 后从项目根目录执行以下 PowerShell 命令。输出文件单独保存了程序响应，重定向输入的命令不会回显。

```powershell
javac -encoding UTF-8 -d out (Get-ChildItem src -Recurse -Filter *.java).FullName
@('help','go','go north','go south','go east','back','quit now','quit') |
    java -cp out cn.edu.whut.sept.zuul.Main
```

`go` 缺参数时提示 `Go where?`。校门向北无门，下一次向南仍能到实验室。随后向东进入办公室。原版不认识 `back`，带参数的 `quit now` 也没有结束游戏，直到最后的 `quit` 才退出。

![原始输入脚本的输出记录](docs/images/baseline-output.png)

## 2. 原始项目分析

### 2.1 六个类怎样协作

|类|数据和职责|影响后续设计的细节|
|---|---|---|
|Main|main 创建 Game 并调用 play|没有保存状态，是替换游戏初始化方式的入口|
|Game|创建地图，保存当前房间和解析器，循环读取命令|processCommand 返回 true 才结束，新增命令要修改分派条件|
|Parser|用 Scanner 从标准输入读一行，再提取前两个词|读取和解析绑在一起，多词物品名会被截断|
|Command|保存命令词与第二个词|命令词为 null 表示未知，第二个词为 null 表示没有参数，两者可以独立出现|
|CommandWords|通过数组校验合法词并打印帮助列表|注册新词后还要同步修改 Game，否则帮助能看到却不能执行|
|Room|用 HashMap 按方向索引相邻房间，组合房间说明|无出口时返回 null。反向出口必须明确设置，测试不依赖遍历顺序|

### 2.2 原始类图

```mermaid
classDiagram
direction LR
class Main {
  +main(String[] args)$
}
class Game {
  -Room currentRoom
  +play()
  -processCommand(Command command) boolean
}
class Parser {
  +getCommand() Command
  +showCommands()
}
class CommandWords {
  +isCommand(String word) boolean
  +showAll()
}
class Command {
  +isUnknown() boolean
  +getSecondWord() String
}
class Room {
  +getExit(String direction) Room
  +getLongDescription() String
}
Main ..> Game : 创建
Game --> Parser : 持有
Game --> Room : 当前房间
Game ..> Command : 执行
Parser --> CommandWords : 校验
Parser ..> Command : 创建
Room "1" --> "0..*" Room : 出口
```

实线表示对象长期保存的引用，虚线表示创建或临时使用。Game 只保留当前房间的引用，其他房间仍可以通过出口到达。

### 2.3 五个房间和八条有向出口

```mermaid
flowchart LR
    P["pub · 酒吧"] -->|east| O["outside · 校门 · 起点"]
    O -->|west| P
    O -->|east| T["theater · 阶梯教室"]
    T -->|west| O
    O -->|south| L["lab · 计算机实验室"]
    L -->|north| O
    L -->|east| A["office · 管理办公室"]
    A -->|west| L
    style O fill:#d1fae5,color:#064e3b,stroke:#047857
```

方向以箭头文字为准。以 `go south` 为例，Parser 先确认 go 在合法词表内，再把 south 放入 Command。Game 调用 goRoom，向当前 Room 查询 south。只有拿到非空引用才改变 currentRoom 并打印长描述。这里已经把查询出口的职责交给了 Room。

### 2.4 哪些地方需要改进

教材第 7 章讨论的隐性耦合可以在命令分派中观察到。CommandWords 与 Game 并不直接调用对方，却必须同时认识同一批词。后续可用注册表统一校验、帮助与执行，再用新增 look 时的实际修改范围检验设计。输入结束与空行也需要分开处理，前者没有下一行，后者仍是一条可以解析的输入。


## 3. 代码规范与标注

### 3.1 说明方法的实际行为

原版 Game 的说明在 package 声明之前。把它移到类声明前，包的职责放进 package-info.java。执行 Javadoc 后，在 Game 页面核对类说明，并将私有方法纳入生成范围。

原先 quit 的注释提到再次确认，但方法只检查第二个词。输入 `quit now` 时返回 false，外层循环继续读取下一条命令。修订后的注释解释了这个返回值，测试则在这条命令后输入 help，确认程序确实继续运行。[查看标注改动](https://github.com/gHaha666/world-of-zuul-1-template/commit/f9ff279)

### 3.2 格式与质量检查

[Checkstyle 规则](config/checkstyle/checkstyle.xml) 检查源码和测试中的命名、花括号、空白、导入和行长。检查结果为 0 违规。Javadoc 包含私有成员，遇到警告构建失败。文档工具无法判断注释是否符合实际行为，因此还要核对输出和测试。

### 3.3 如何确认没有改变原有游戏

标注前后使用第 1 节同一组输入，按行比较标准输出，结果一致。这个对比只覆盖该条路径。房间出口顺序依赖 HashMap，自动化测试分别验证出口存在，避免把特定顺序当作接口约定。

## 4. 设计改进

### 4.1 命令名由谁维护

|方案|增加一个命令时需要做的事|代价|
|---|---|---|
|原版条件分支|同步维护 CommandWords 和 Game 的判断|漏改一处会导致识别与执行不一致|
|教材第 7.13 节的枚举|增加枚举值，再为该值安排执行逻辑|集中定义了名称，若仍用 switch，分派仍需改动|
|命令处理器和注册表|实现 CommandHandler，在 CommandRegistry 注册名称和实例|每个操作多一个类，需要检查重复注册|

### 4.2 从一行输入到一次移动

Game 读取整行，Parser.parseLine 统一大小写和空白，将首词后的内容保留为一个参数。注册表用 LinkedHashMap 固定帮助顺序，未知词仍产生未知命令。执行 go 时由 GoCommand 调用 Player.move，Player 独自保存位置。Game 只依据处理器的返回值决定是否退出。新增处理器时不需要在循环里再加判断。

### 4.3 如何确认改动范围

保留原有十项行为断言，另测注册、大小写、重复词、帮助同步、多词参数和 EOF。合计 17 项通过。集成测试直接注入输入流与输出流，去掉了替换全局 System.in 和 System.out 的代码。空行仍提示无法识别，输入结束则正常退出。原版只读取前两个词，现在 go south extra 会查找完整方向而失败。出口改为按设置顺序展示，欢迎文字也做了简化。

### 4.4 重构后的类图

```mermaid
classDiagram
direction TB
class CommandHandler {
    <<interface>>
    +execute(Command, Player, PrintStream) boolean
}
class Game {
    +play()
    -createRooms(Random) Room
}
class Player {
    -String name
    -int maxWeight
    -Deque~Room~ history
    +move(String) String
    +back() String
    +take(String) String
    +drop(String) String
    +eat(String) String
    +items() String
}
class Room {
    +getExit(String) Room
    +enterFrom(Room) Room
}
class TransporterRoom {
    +enterFrom(Room) Room
}
class Inventory {
    +find(String) Item
    +weight() long
    +describe() String
}
class CommandRegistry {
    +register(String, CommandHandler)
    +find(String) CommandHandler
    +names() String
}
Main ..> Game : 启动
Game --> Player : 当前玩家
Game --> Parser : 解析输入
Game --> CommandRegistry : 查找处理器
Parser --> CommandRegistry : 识别命令
Parser ..> Command : 创建
Game ..> CommandHandler : 调用
CommandRegistry "1" --> "9" CommandHandler : 内置命令
CommandHandler ..> Player
CommandHandler ..> Command
Player --> Room : 位置与历史
Player *-- Inventory : 背包
Room *-- Inventory : 地面
Inventory o-- "0..*" Item
Room --> Room : 有向出口
Room <|-- TransporterRoom
TransporterRoom --> Room : 候选落点
TransporterRoom --> Random : 抽取
CommandHandler <|.. GoCommand
CommandHandler <|.. HelpCommand
CommandHandler <|.. QuitCommand
CommandHandler <|.. LookCommand
CommandHandler <|.. BackCommand
CommandHandler <|.. TakeCommand
CommandHandler <|.. DropCommand
CommandHandler <|.. ItemsCommand
CommandHandler <|.. EatCommand
HelpCommand --> CommandRegistry : 读取列表
```

图中的 9 指本版默认注册的处理器数，注册表仍可扩展。实心菱形表示房间和玩家各自拥有清单，空心菱形表示物品可以在清单之间转移。传送房只改变落点的计算，不直接修改历史栈。

[原始类图源码](docs/diagrams/original.mmd) · [重构后类图源码](docs/diagrams/final.mmd)

## 5. 功能扩充

```mermaid
flowchart TB
    P["酒吧 pub<br/>coffee · 1 kg"] -->|east| O["校门 outside<br/>起点"]
    O -->|west| P
    O -->|east| T["阶梯教室 theater"]
    T -->|west| O
    O -->|south| L["实验室 lab<br/>tool kit · 3 kg<br/>book · 2 kg · key · 1 kg"]
    L -->|north| O
    L -->|east| A["办公室 office"]
    A -->|west| L
    L -->|south| X{{"传送室"}}
    X -.-> D["随机落点<br/>校门、酒吧、阶梯教室或办公室"]
    style O fill:#d1fae5,color:#064e3b,stroke:#047857
    style X fill:#fef3c7,color:#78350f,stroke:#b45309
```

实线是可输入的方向，虚线表示自动传送。饼干重 1 kg，每局随机出现在一个普通房间，图中只标固定物品。

### 5.1 房间物品与 look

进入实验室或输入 look 都会显示工具箱、书和钥匙，固定物品共 6 kg，另有饼干时为 7 kg。Inventory 在这一阶段先供房间使用，按名称忽略大小写查找，避免重复放入同名物品。总重从现存物品计算，删除时无需维护第二份重量数据。新增 LookCommand 后只需在注册表登记，Game 的变化是放置物品，主循环和 Parser 均未修改。

### 5.2 多级回退

Player 用 Deque 保存出发点。校门向南到实验室，再向东到办公室，栈顶是实验室。办公室向北没有出口，栈保持不变。两次 back 依次到实验室和校门，再退只显示提示。直接弹栈可以避免在两个房间之间来回跳转。

### 5.3 物品转移和负重

房间和玩家共用 Inventory 类，但各自持有独立实例。Player 知道当前位置和负重上限，所以由它决定能否拾取。条件是现有总重加新物品重量不超过上限。先检查容量，再尝试放入背包，成功后才移除地面物品。drop all 先检查所有名称是否冲突，避免只移动一部分。

开局随机在五个普通房间之一放入一块饼干。eat cookie 优先消耗背包中的饼干，其次检查地面。允许直接食用地上的饼干，满载玩家不必先丢东西。上限初始为 5 kg，成功后变为 10 kg，重复输入不会再次生效。回退只影响位置，不撤销物品操作。

### 5.4 随机传送

实验室南侧连接传送室。Room.enterFrom 默认返回自身，TransporterRoom 覆盖该方法，排除出发房和传送入口后再抽取目标。候选为空则拒绝移动。比如从实验室传到酒吧，历史只增加实验室，输入 back 不会再次触发传送。测试注入固定种子的 Random，验证连续两次选择及空候选路径。

### 5.5 一次可复现的联动试玩

[终端回放](docs/campus.cast) · [输入命令](docs/day2-input.txt) · [程序输出](docs/day2-output.txt) · [集成测试](test/cn/edu/whut/sept/zuul/GameIntegrationTest.java)

终端记录为 asciicast v2，下载后可用 `asciinema play docs/campus.cast` 回放。脚本依次送入命令，输出来自实际运行的 Java 程序。使用 `new Random(2)` 注入 Game，普通启动仍随机。运行 `.\mvnw.cmd "-Dtest=GameIntegrationTest#fullBagCanUseGroundCookieThenReturnFromTransport" test` 可以重测关键操作。

|操作|本次观察|
|---|---|
|在实验室拿工具箱和书，再拿钥匙|负重 5/5 kg，地面仍有钥匙和饼干|
|连续两次 eat cookie，再取钥匙|上限只增加一次，负重变成 6/10 kg|
|进入办公室，放下书，再 drop all|办公室物品共 6 kg，背包清空|
|向北失败后 back，随后从实验室向南|先回到实验室，再传送到阶梯教室|
|连续三次 back|依次到实验室、校门，最后提示无历史|

## 6. 测试与质量

### 6.1 重构前的基线

Windows 使用 JDK 12.0.1，GitHub Actions 使用 JDK 17，Maven Wrapper 固定为 3.9.9，编译目标为 Java 11。执行[首页的验证命令](README.md#快速运行)，Surefire 共执行 10 个测试，失败、错误、跳过均为 0。

|测试类|通过数|验证内容|
|---|---:|---|
|[RoomTest](test/cn/edu/whut/sept/zuul/RoomTest.java)|3|单向出口、同方向覆盖、多出口描述|
|[ParserTest](test/cn/edu/whut/sept/zuul/ParserTest.java)|4|多余空白、无参数、空行、未知命令|
|[GameIntegrationTest](test/cn/edu/whut/sept/zuul/GameIntegrationTest.java)|3|错误移动后的合法路线、带参数退出、未知命令后的往返|

### 6.2 覆盖率与局限

![六个原始类的 JaCoCo 汇总](docs/images/baseline-coverage.png)

[基线测试提交](https://github.com/gHaha666/world-of-zuul-1-template/commit/de6e056) 的 6 个类共覆盖 121/122 行（99.18%）、33/34 个分支（97.06%）。未执行的行来自 Main 的默认构造器，程序直接调用静态入口。另一处在 Game 最后一次判断 quit 的分支。合法词只有三种，未知词已提前返回，排除 help 和 go 后只剩 quit。这也说明词表和分派逻辑存在相互依赖。

测试临时替换系统输入输出并在 finally 中恢复，因此目前需要串行执行。输入流提前结束尚未处理。高覆盖率不能说明这个问题已经解决。

[测试和文档运行](https://github.com/gHaha666/world-of-zuul-1-template/actions/runs/51540966617) · [规范检查](https://github.com/gHaha666/world-of-zuul-1-template/actions/runs/51540966623)

### 6.3 四项功能扩充后的第一次回归

8 个测试类执行 45 项，其中命令注册 5 项、解析 5 项、房间 6 项、物品 4 项、玩家 7 项、传送 4 项、背包 9 项、集成 5 项。失败、错误和跳过均为 0。Checkstyle 未发现违规，Javadoc 生成成功。

JaCoCo 统计本地版本 3e177f4 的行覆盖率为 213/224（95.09%），分支覆盖率为 73/88（82.95%）。集成测试改为直接构造 Game 后，Main 不再由这些测试执行。后续复测应覆盖真实入口、错误参数与物品冲突分支。第 6.2 节的数据只对应改动前的版本。

### 6.4 最终验收

[版本 80dd2cb](https://github.com/gHaha666/world-of-zuul-1-template/tree/80dd2cb) 的 8 个测试类共执行 **53 项测试，失败、错误、跳过均为 0**。

|测试类|通过数|检查重点|
|---|---:|---|
|[RoomTest](test/cn/edu/whut/sept/zuul/RoomTest.java)|6|单向出口、物品与重复观察|
|[ParserTest](test/cn/edu/whut/sept/zuul/ParserTest.java)|5|空白行、参数保留和未知命令|
|[CommandRegistryTest](test/cn/edu/whut/sept/zuul/CommandRegistryTest.java)|6|非法名称、重复注册、帮助同步|
|[ItemTest](test/cn/edu/whut/sept/zuul/ItemTest.java)|5|空名称、负重量、多词名称|
|[PlayerTest](test/cn/edu/whut/sept/zuul/PlayerTest.java)|8|起点、重复访问、无效出口、传送失败|
|[TransporterRoomTest](test/cn/edu/whut/sept/zuul/TransporterRoomTest.java)|4|候选过滤、固定种子与多态|
|[InventoryTest](test/cn/edu/whut/sept/zuul/InventoryTest.java)|11|满载、同名冲突、丢弃、饼干消耗|
|[GameIntegrationTest](test/cn/edu/whut/sept/zuul/GameIntegrationTest.java)|8|控制台入口、EOF、异常输入和联动试玩|

|阶段|测试数|行覆盖|分支覆盖|
|---|---:|---:|---:|
|原版基线|10|121/122|33/34|
|四项功能|45|213/224|73/88|
|交付复测|53|223/224（99.55%）|88/88（100%）|

![JaCoCo 分包统计](docs/images/final-coverage.png)

统计取自 JaCoCo XML 的 LINE 和 BRANCH 计数，图中第一项百分比对应指令覆盖率。唯一未执行的行来自 Main 的默认构造器，实际启动直接调用静态 main。分支全部命中仍不能穷尽所有输入顺序和随机落点。

### 6.5 边界与回归

|场景|实测与预期一致的结果|回归方法|
|---|---|---|
|进入办公室，向北失败再回退|返回实验室，不增加无效历史|fullBagCanUseGroundCookieThenReturnFromTransport|
|背包和地面有同名钥匙|drop all 整体拒绝，书仍在包里|dropAllChecksConflictsBeforeMovingAnything|
|候选只有出发房间|传送失败，历史仍可回起点|failedTransportPreservesLocationAndHistory|
|注册带空格的命令名|抛出异常，帮助清单不变|invalidNameDoesNotChangeHelp|
|没有 quit 就到达输入末尾|正常显示结束语|endOfInputStopsCleanly|

### 6.6 自动检查与排错

[Checkstyle](https://github.com/gHaha666/world-of-zuul-1-template/actions/runs/51786899571) 检查 src 和 test，违规为 0。[测试与文档](https://github.com/gHaha666/world-of-zuul-1-template/actions/runs/51786899614) 在 JDK 17 上运行 Maven，确认 Surefire、JaCoCo 和 Javadoc 结果存在后上传。下图为 GitHub Actions 接口返回的主分支记录。

![工作流查询结果](docs/images/ci-results.png)

重构时 17 个测试通过，但线上文档生成仍失败。对照[失败日志](https://github.com/gHaha666/world-of-zuul-1-template/actions/runs/51784948572)和本地 JDK 12 输出后，发现 JDK 17 报告了私有字段缺少注释。[补充说明](https://github.com/gHaha666/world-of-zuul-1-template/commit/1298423) 后在同一 PR 复测，没有放宽文档检查。另一次下载 Maven 失败发生在测试前，线上改用预装 Maven，本地保留 Wrapper。这两个问题分别发生在测试后和测试前，需要根据日志定位具体步骤。

## 7. 个人软件过程

12 月 24 日先合并[源码分析与地图](https://github.com/gHaha666/world-of-zuul-1-template/pull/13)，再通过[第二次变更](https://github.com/gHaha666/world-of-zuul-1-template/pull/14)整理注释、构建和测试。计划工时、问题与任务链接见[开发记录](docs/PLAN.md)。

### 7.1 任务和版本演进

|阶段|任务|合并记录|可核查的变化|
|---|---|---|---|
|理解与规范|1～5|[#13](https://github.com/gHaha666/world-of-zuul-1-template/pull/13)、[#14](https://github.com/gHaha666/world-of-zuul-1-template/pull/14)|[v0.1-baseline](https://github.com/gHaha666/world-of-zuul-1-template/tree/v0.1-baseline) 固定原版行为|
|设计改进|6|[#15](https://github.com/gHaha666/world-of-zuul-1-template/pull/15)|[v0.2-refactor](https://github.com/gHaha666/world-of-zuul-1-template/tree/v0.2-refactor) 分离解析和执行|
|观察与移动|7～8|[#16](https://github.com/gHaha666/world-of-zuul-1-template/pull/16)、[#17](https://github.com/gHaha666/world-of-zuul-1-template/pull/17)|房间物品、历史及传送|
|负重与饼干|9|[#18](https://github.com/gHaha666/world-of-zuul-1-template/pull/18)|转移、扩容及试玩脚本|
|复测与自动化|10～11|[#19](https://github.com/gHaha666/world-of-zuul-1-template/pull/19)|[入口及冲突测试](https://github.com/gHaha666/world-of-zuul-1-template/commit/10a5e37)、[检查报告产物](https://github.com/gHaha666/world-of-zuul-1-template/commit/91a0113)|
|报告与交付|12|[报告分支记录](https://github.com/gHaha666/world-of-zuul-1-template/pulls?q=is%3Apr+head%3Adocs%2Ffinal-report)|以 v1.0-final 标记本次课程交付|

### 7.2 计划和实际进度

|原定阶段|预计投入|实际完成日期|实际净工时|
|---|---:|---|---|
|阅读与基线|6.5 h|12 月 24 日|未计时|
|重构与扩充|8.5 h|12 月 25 日|未计时|
|测试与定稿|7 h|12 月 25 日晚，提前一天|未计时|

原估算共 22 小时。功能合并后已经有 45 项测试和可复现的试玩脚本，剩余验收因此提前。提交时间可以验证先后顺序，但无法排除等待构建和离开电脑的间隔，无法据此计算净投入和节省比例。后续扩充可在任务开始、暂停和结束时分别记录时间。

## 8. 实践总结与局限

最值得保留的断言是错误之后还可以做什么。例如只验证程序打印了 Quit what?，无法排除打印后直接退出的错误。继续输入 help 并检查输出顺序，才能验证主循环仍在运行。

正常地图不会出现两把同名钥匙，单次试玩难以验证批量丢弃发生冲突时会怎样。单测在背包和地面分别放入同名钥匙，额外检查书有没有提前移到地上。以后允许自定义地图时，这项测试仍能保护批量操作。

目前地图固定在 Game.createRooms，物品以英文名称区分。若允许同名物品，应先明确按名称取一件还是全部，再决定是否增加独立标识。饼干和传送共享随机源，增加一次抽取就可能改变后续路线，所以除了固定种子试玩，还需要单独测试落点限制。

## 9. 参考资料

- [原始仓库任务说明](https://github.com/gHaha666/world-of-zuul-1-template/blob/9c68839/README.md)
- 课程资料《c7-样例工程结构基本说明》第 7 章，重点参考类之间的耦合、责任驱动设计、重构与测试。
