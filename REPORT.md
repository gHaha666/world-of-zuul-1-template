# 软件工程实践一 · World of Zuul

[开发计划](docs/PLAN.md) · [原版源码](https://github.com/gHaha666/world-of-zuul-1-template/tree/9c68839/src/cn/edu/whut/sept/zuul/) · [试玩输出](docs/baseline.txt)

## 1. 项目概述

原版用文本命令在校园内移动。第一阶段先记录原版对正确和错误输入的响应，再整理代码注释并建立回归测试。后续将按计划分离命令处理，扩充物品、回退、背包和传送。

### 1.1 复现原始版本

在 Windows、JDK 12.0.1 下，检出原始提交 `9c68839` 后从项目根目录执行以下 PowerShell 命令。输出文件单独保存了程序响应，重定向输入的命令不会回显。

```powershell
javac -encoding UTF-8 -d out (Get-ChildItem src -Recurse -Filter *.java).FullName
@('help','go','go north','go south','go east','back','quit now','quit') |
    java -cp out cn.edu.whut.sept.zuul.Main
```

`go` 缺参数时提示 `Go where?`。校门向北无门，下一次向南仍能到实验室。随后向东进入办公室。原版不认识 `back`，带参数的 `quit now` 也没有结束游戏，直到最后的 `quit` 才退出。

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

