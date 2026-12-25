# 校园探险游戏开发记录

[原始版本](https://github.com/gHaha666/world-of-zuul-1-template/tree/9c68839) · [实践报告](../REPORT.md) · [合并记录](https://github.com/gHaha666/world-of-zuul-1-template/pulls?q=is%3Apr)

12 月 24 日先确定原版行为，再完成标注和回归测试。25 日先重构三个旧命令，再加入物品、回退、传送和负重。26 日集中验证联动、复查检查结果并从新目录试玩。预计分别用 6.5、8.5、7 小时，实际工时只按计时记录填写，未计时用「—」表示。

|任务|预计小时|实际小时|验收条件|
|---|---:|---:|---|
|[#1 跑通原版，梳理六个类的职责](https://github.com/gHaha666/world-of-zuul-1-template/issues/1)|1|—|编译原版并记录输入输出，追踪一次 go south 的调用过程，区分原有实现与待改进问题。|
|[#2 画出原始类图和校园地图](https://github.com/gHaha666/world-of-zuul-1-template/issues/2)|1|—|用 Mermaid 表达六个类的依赖、五个房间和八条有向出口，核对方向与源码一致。|
|[#3 补齐原始代码的 Javadoc](https://github.com/gHaha666/world-of-zuul-1-template/issues/3)|1.5|—|覆盖包、类、构造器、方法和关键边界，修正 Game 类说明位置与退出说明，检查私有成员文档。|
|[#4 统一 Java 格式并加入 Checkstyle](https://github.com/gHaha666/world-of-zuul-1-template/issues/4)|0.75|—|统一大括号、空白与命名。对 src 和 test 运行检查，确认零违规。|
|[#5 搭好 Maven 构建和重构前的回归测试](https://github.com/gHaha666/world-of-zuul-1-template/issues/5)|2.25|—|保持现有目录，加入 JUnit 5、JaCoCo 和文档生成，验证原有命令与错误路径，保留基线版本。|
|[#6 拆开命令分派与控制台读写](https://github.com/gHaha666/world-of-zuul-1-template/issues/6)|2.5|—|统一命令注册和帮助列表，分离解析、执行与输入输出，验证原有命令并记录有意改变的行为。|
|[#7 让 look 能查看房间里的物品](https://github.com/gHaha666/world-of-zuul-1-template/issues/7)|1.5|—|验证空房间、多物品、描述与重量。物品名支持多词和大小写，重复查看不改变状态。|
|[#8 支持连续回退和随机传送](https://github.com/gHaha666/world-of-zuul-1-template/issues/8)|2|—|成功移动才入栈，传送后可直接回到出发房间。覆盖起点、失败移动和固定随机源。|
|[#9 实现负重背包和魔法饼干](https://github.com/gHaha666/world-of-zuul-1-template/issues/9)|2.5|—|验证 take、drop、drop all、items 和 eat cookie。超重不丢物，扩容不可重复生效。|
|[#10 补齐边界测试和四条完整试玩流程](https://github.com/gHaha666/world-of-zuul-1-template/issues/10)|2|—|检查回归、物品转移、饼干扩容和传送回退。记录实际用例数与行、分支覆盖率。|
|[#11 检查两条 GitHub Actions 工作流](https://github.com/gHaha666/world-of-zuul-1-template/issues/11)|1|—|先接入规范检查与自动测试。最终核对 PR、master 推送和报告产物，记录对应运行链接。|
|[#12 整理实践报告并从新目录复测](https://github.com/gHaha666/world-of-zuul-1-template/issues/12)|4|—|核对九章报告、三张图、演示、过程记录与首页导航。重新克隆个人仓库并验证最终版本。|

## 版本与证据

|阶段|分支|验收后保留的版本|
|---|---|---|
|理解与标注|docs/project-analysis、build/baseline-quality|v0.1-baseline|
|分派与职责调整|refactor/command-system|v0.2-refactor|
|扩充与交付|feat/room-items、feat/player-back-transporter、feat/inventory-cookie、test/full-suite、docs/final-report|v1.0-final|

任务状态以各 Issue 的关联 PR 为准。合并前在 PR 记录验证方法，合并后复查默认分支。

## 问题记录

|发现阶段|现象与原因|处理与验证|
|---|---|---|
|阅读原版|Game 类说明位于 package 之前，文档工具无法据此生成类说明|移动到类声明前，生成文档后检查 Game 页面|
|原版试玩|quit now 提示 Quit what? 后继续读命令，与注释中的再次确认不符|保留程序行为，修订注释并增加回归断言|
|阅读输入逻辑|直接调用 nextLine，输入结束时缺少判断|留到 [#6](https://github.com/gHaha666/world-of-zuul-1-template/issues/6) 处理，避免把行为变化混入标注提交|

## 12 月 24 日验证记录

[原始分析与地图](https://github.com/gHaha666/world-of-zuul-1-template/pull/13) · [代码标注、构建及基线测试](https://github.com/gHaha666/world-of-zuul-1-template/pull/14)。原版输入脚本复测一致，10 个测试通过，Checkstyle 零违规，文档生成成功。第 11 项已接入双工作流，最终联动复测留在第 3 天。

[分支构建日志](https://github.com/gHaha666/world-of-zuul-1-template/actions/runs/51542188538) 显示 wget 下载 Maven 3.9.9 失败，测试还未开始。[同一提交的 PR 检查](https://github.com/gHaha666/world-of-zuul-1-template/actions/runs/51542201939) 通过。线上改用 Ubuntu 运行器预装的 Maven，减少启动时的一次远程下载。本地仍使用 Wrapper。复测见 [PR #14 检查记录](https://github.com/gHaha666/world-of-zuul-1-template/pull/14/checks)。

## 12 月 25 日验证记录

[命令重构](https://github.com/gHaha666/world-of-zuul-1-template/pull/15) 首次验证中，本地 JDK 12 通过，线上 JDK 17 对新增私有字段报告缺少说明。17 项测试本身均已通过。补齐字段说明后使用相同工作流复测，保留文档警告导致构建失败的设置。

|任务|阶段结果|验证重点|
|---|---|---|
|[#6 命令重构](https://github.com/gHaha666/world-of-zuul-1-template/pull/15)|17 项通过，标签 v0.2-refactor|保留旧行为断言，验证 EOF|
|[#7 观察物品](https://github.com/gHaha666/world-of-zuul-1-template/pull/16)|24 项通过|多件物品与重复查看|
|[#8 回退和传送](https://github.com/gHaha666/world-of-zuul-1-template/pull/17)|35 项通过|失败移动与传送历史|
|[#9 背包与饼干](https://github.com/gHaha666/world-of-zuul-1-template/issues/9)|45 项通过|满载、转移、扩容及[完整试玩](day2-output.txt)|

第 10～12 项留到最终复测、工作流验收和报告定稿。

## 验收调整 · 12 月 25 日晚

原计划 26 日的测试、工作流核验与文档定稿提前到 25 日完成，便于把后续扩充与本次交付分开。保留最初估时和实际提交日期，版本标签用于固定验收范围。

从 45 项回归结果出发，先补入口、失败传送、冲突和参数错误，再根据 JaCoCo 未覆盖分支补测注册非法命令名。CI 增加产物存在性检查，防止只显示任务成功却没有可下载的测试或文档结果。

### 最终核对

- [测试和工作流 PR](https://github.com/gHaha666/world-of-zuul-1-template/pull/19) 合并后，[主分支测试](https://github.com/gHaha666/world-of-zuul-1-template/actions/runs/51786899614)和[规范检查](https://github.com/gHaha666/world-of-zuul-1-template/actions/runs/51786899571)均通过。53 项测试，分支覆盖 88/88。
- [任务 #12](https://github.com/gHaha666/world-of-zuul-1-template/issues/12) 汇总原始和最终类图、两版地图、终端回放和报告。交付点用 v1.0-final 标记。
- 各阶段实际合并记录、预计用时和未计时说明见[报告第七章](../REPORT.md#7-个人软件过程)。
