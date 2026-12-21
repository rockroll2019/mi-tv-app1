# 正式版安装包 · Releases

本目录存放每个已发布版本的签名 APK，便于直接下载安装。完整的版本说明见 [`../CHANGELOG.md`](../CHANGELOG.md)。

| 版本 | 文件 | 大小 | 发布日期 | SHA-256 |
| --- | --- | --- | --- | --- |
| v1.3.0（最新） | [`baobao-shizi-v1.3.0.apk`](baobao-shizi-v1.3.0.apk) | 35.8 MB | 2026-12-21 | `ec3016b1c6edbe68c4b3bf07e738ec6ecaea6ebafa43b3e653a7a5be78ea276a` |

- 应用信息：宝宝识字（`com.workbuddy.mitvlearn`），`versionName 1.3.0` / `versionCode 4`，minSdk 23（Android 6.0+），targetSdk 30，无任何权限申请、完全离线。
- 内容：识字 100 关 + 英语 100 关 + 古诗词 38 关 + 蒙学 32 关 + 童谣 2 首（《十二生肖歌》《一园青菜成了精》）。
- 签名：项目发布密钥（证书 DN `CN=Baobao Shizi, OU=Open Source, O=rockroll2019, C=CN`，SHA-256 指纹 `9A:F3:E6:2D:C1:24:87:74:5C:3D:99:27:3E:A6:F1:C5:99:CE:2D:31:49:8B:0C:21:F3:F5:86:23:99:91:4C:F2`）；私钥不入库，由维护者另行保管。后续版本沿用同一密钥签名，可直接覆盖升级。

## 安装

```bash
# 方式一：ADB（电视需开启 ADB 调试）
adb connect <电视IP>:5555
adb install baobao-shizi-v1.3.0.apk

# 方式二：把 APK 拷到 U 盘，插入电视后在文件管理器中安装
```

- 校验下载完整性：`shasum -a 256 baobao-shizi-v1.3.0.apk`（macOS / Linux）或 `certutil -hashfile baobao-shizi-v1.3.0.apk SHA256`（Windows），应与上表一致。
- **如电视上装过自行构建的 debug 包，需先卸载**（`adb uninstall com.workbuddy.mitvlearn` 或在电视应用管理中卸载），因为 debug 签名与正式签名不同，无法直接覆盖；卸载会清空该应用内的学习进度。
- 从 [源码](../README.md) 自行构建：`./gradlew assembleDebug`（默认 debug 签名，与正式版不可互相覆盖安装）。
