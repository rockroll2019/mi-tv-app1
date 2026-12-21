# 贡献指南 · CONTRIBUTING

感谢你愿意改进「宝宝识字」。本项目以 [MIT License](LICENSE) 开源，欢迎 Issue、文档修正、新关卡内容与代码贡献。提交贡献即表示你同意以 MIT 协议发布你的改动。

## 1. 开始之前

- 先读 [`README.md`](README.md) 与 [`docs/DEV_NOTES.md`](docs/DEV_NOTES.md)（尤其 §7「注意点清单」，里面记录了小米电视 4 / Android 6.0.1 上的焦点、音频时序、Canvas 字段等真实踩坑）。
- 提 Issue 前先搜索是否已有相同问题；Bug 反馈请附：设备型号与系统版本、复现步骤、实际现象、期望现象、截图或录屏（如涉及遥控器操作请说明按键序列）。
- 想加关卡或改内容时，建议先开 Issue 对齐范围，再动手。

## 2. 开发环境

| 项目 | 要求 |
| --- | --- |
| JDK | 17 |
| Android SDK | `compileSdk 33`，`build-tools` 30+（设置 `ANDROID_HOME` 或 `local.properties` 的 `sdk.dir`） |
| Gradle | 7.5，使用仓库自带的 `./gradlew`（Windows：`gradlew.bat`） |
| 设备 | 真机优先：Android 6.0+ 电视或平板、横屏 1920×1080、遥控器 / 方向键；模拟器可做基本检查 |

```bash
./gradlew assembleDebug          # 产物 app/build/outputs/apk/debug/app-debug.apk
adb install -r app/build/outputs/apk/debug/app-debug.apk
adb shell pm clear com.workbuddy.mitvlearn      # 清学习数据后从初始状态走查
adb shell am start -n com.workbuddy.mitvlearn/.MainActivity
```

仓库已内置全部语音（`app/src/main/assets/audio/`）、笔顺数据与文字内容，**不需要重新生成任何资源即可构建**。`assets/` 下的脚本只在修改内容时使用，其中语音合成脚本依赖外部 TTS 凭据与原始素材源，无法开箱运行，相关说明见 `docs/DEV_NOTES.md` §5。

## 3. 分支与提交

1. Fork 仓库，从 `main` 切出主题分支，例如 `feat/poem-100`、`fix/quiz-focus`。
2. 一次提交只做一件事；提交信息使用中文，格式 `type: 摘要`：
   - `feat` 新功能 / 新关卡、`fix` 缺陷修复、`docs` 文档、`chore` 构建与资源、`refactor` 重构、`test` 测试。
   - 正文写清改了什么、为什么改、真机验证结论；涉及内容数据时注明关卡数与音频数量变化。
3. 推送分支并开 Pull Request，描述里写明：改动范围、验证方式（设备 + 走查项）、是否更新文档与截图。
4. 合入 `main` 前保持工作区干净，不要提交 `local.properties`、`build/`、`*.apk`、`*.miora`、`assets/screenshots/` 等已在 `.gitignore` 中排除的文件。

## 4. 代码约定

- **技术栈**：Kotlin + 原生 View / XML 布局，不使用 Jetpack Compose；新增依赖需说明理由并确认许可证与 Apache-2.0 / MIT 兼容。
- **设计令牌**：颜色、圆角、间距、焦点样式统一走 `Ui.kt` 的 `Palette` / `Tones` / `roundBg` / `makePressable` 等，不要在业务代码里散落硬编码色值；新增主题色请加在 `Tones`。
- **焦点**：所有可交互控件必须在 1080p 遥控器场景下验证焦点路径（尤其返回主界面、跨行、翻页后）；显式串好 `nextFocus*`，避免焦点丢失。
- **自绘**：角色、场景、图标统一用 Canvas 绘制，不引入第三方图片或图标素材；如需新增图标，参考 `WordGlyphs.kt` 的「原点中心 ±100 坐标系」约定。
- **音频**：语音文件命名遵循 `docs/DEV_NOTES.md` §4.3；新增或替换音频后需在真机上核对实际时长、裁剪静音与动画时间轴；`AudioManager` 播放前先释放旧播放器，时序逻辑避免依赖不可靠的 `postDelayed`（见 §7.4）。
- **生成文件**：`ClassicLessons.kt`、`EnglishLessonSeed.kt`、`app/src/main/assets/hanzi/*.json` 由脚本生成，不要手改；改数据源后重跑对应脚本（`assets/`）。
- **内容标准**：面向 3–6 岁儿童，选篇简单、常见、积极；诗文与拼音逐字对齐，标点符合现代规范（律诗 / 绝句每句末用「，」「。」，问句用「？」）。

## 5. 文档要求（必须）

本项目约定 **改代码必更文档**：

1. `docs/DEV_NOTES.md`
   - 有新踩坑 / 新约定 → 补进 §7「注意点清单」对应小节；
   - 每次提交 → 在 §9「变更记录」追加一行（日期、提交哈希、类型、摘要与注意点）；
   - 涉及结构、命令、资源数量变化时同步更新 §2 / §4 / §5 / §6。
2. `CHANGELOG.md`：用户可见的新增 / 变更 / 修复写入「未发布」，发版时整理为对应版本条目并打 `vX.Y.Z` 标签。
3. `README.md`：功能、关卡数量、构建命令、截图发生变化时同步更新。

## 6. 真机走查清单（建议）

- 主界面六个卡片上下左右焦点、返回焦点记忆；
- 各模块首页三张选择卡左右切换、进度卡上下左右、分页翻页到末页再翻回；
- 学习模式排版（含 8 行两列）与完整朗读；听解读换段 / 重听 / 返回恢复；
- 闯关提示开 / 关、关卡内一键切换并返回首页确认同步、答错重播、答对下一句、整关加星与下一关 / 末关回首页；
- 进度、星星、模式、提示开关的持久化；
- 验收完成后清空应用数据并回到初始主界面。

## 7. 许可证

- 项目代码以 [MIT License](LICENSE) 发布。
- 提交 Pull Request 即视为你确认自己的贡献为原创或已获授权，并同意按 MIT 协议发布。
- 请勿提交来自未授权来源的文本、音频、图片或字体；新增公版诗文请注明出处，TTS 生成的语音请确认所用服务条款允许再分发。
