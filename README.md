<p align="center">
  <img src="app_icon.svg" width="120" alt="证件照排版图标">
</p>

<h1 align="center">id-photo-layout · 证件照排版</h1>

<p align="center">
  一款基于 Kotlin + Jetpack Compose 的 Android 证件照排版工具：选好照片，按证件照规格自动排版到相纸。
</p>

<p align="center">
  <a href="https://github.com/River5201314/id-photo-layout/releases/tag/1.0.0"><img alt="release" src="https://img.shields.io/badge/release-1.0.0-blue"></a>
  <img alt="platform" src="https://img.shields.io/badge/platform-Android%2013%2B-3ddc84">
  <img alt="license" src="https://img.shields.io/badge/license-Apache--2.0-orange">
</p>

<p align="center">
  ⭐ 如果这个小工具帮到了你，欢迎点个 Star，会让我开心很久 🥰
</p>

## 📥 下载

最新安装包见 [Releases](https://github.com/River5201314/id-photo-layout/releases)。

- 📦 安装包：`id-photo-layout-1.0.0.apk`
- 🏷️ 版本：versionCode 100 / versionName 1.0.0
- 📱 系统要求：Android 13（minSdk 33）及以上；ABI：arm64-v8a
- 🗂️ 大小：10,172,116 字节（约 9.7 MB）
- 🔏 SHA-256：`88101dc642ca8d48ca29eb2d1b17649dc9d4bda9d3fc6ea6357cfb6c1d0e189b`
- 🔏 SHA-1：`0b397b4903185efda52a9035e74dfbfe85a2f6e4`

## ✨ 功能

- 📐 **证件照规格**：一寸、小一寸、大一寸、二寸、小二寸、签证照等常用规格。
- 🖼️ **相纸尺寸**：5 寸、6 寸、7 寸、A4。
- 🧩 **排版模式**：单规格满版排版；混搭模式下多种规格按二维装箱紧凑混排。
- ✏️ **格子点选与替换**：自定义模式下可单独点选某一格、单选替换照片，也可多选一对多、逐格替换；开箱默认开启。
- 🖨️ **边框**：智能按底色自动判断 / 固定边框两种模式，出厂默认智能判断。
- 💾 **导出**：保存为 JPEG 图片或 PDF；导出记录可在记录页预览、再次保存。
- 🌐 **双语与可扩展字典**：中文、维吾尔语全局切换；文案集中在字典文件，可自行翻译接入其他语言。

## 🧰 技术栈

- Kotlin、Jetpack Compose（UI / Foundation / Animation）
- AndroidX Activity / Lifecycle
- kotlinx-coroutines
- COUI（coui-kmp，Apache-2.0）、COUI Kit（ItosEO，MPL-2.0）界面组件
- 自定义自绘底部抽屉、遮罩与交互动画

## 🛠️ 构建

- Android Studio Hedgehog 或更新版本
- JDK 17
- compileSdk 37 / minSdk 33 / targetSdk 35

Clone 后在工程根目录新建 `local.properties`，写入本机 SDK 路径：

```
sdk.dir=/path/to/Android/Sdk
```

如需 release 签名，再在 `local.properties` 填入自备 keystore 信息（文件不入库）：

```
store.file=keystore/your.keystore
store.password=******
key.alias=your-alias
key.password=******
```

未配置签名时，release 构建不挂载签名配置，可直接用 debug 签名调试。

## 📁 目录结构

```
app/src/main/java/com/osmanjan/idphoto/
├── MainActivity.kt             # 根状态、导航、各抽屉与页面
├── model/IdSpec.kt             # 规格 / 相纸 / 混搭条目模型
├── repo/
│   ├── PhotoRepository.kt      # 合成、导出、记录持久化
│   └── SettingsRepository.kt    # 设置持久化
└── i18n/Strings.kt             # 语言枚举、文案字典、取词函数与字体
```

## 🌍 翻译 / 新增语言

界面文案集中在 `i18n/Strings.kt`，按「字典 key → 各语言译文」组织。当前内置中文（`ZH`）与维吾尔语（`UG`）。

**字典结构**

- `enum class Lang`：每个语言一项，`code` 用于持久化，`nativeLabel` 是该语言对自己的称呼（显示在切换按钮上）。
- `STRINGS`：`key → Pair(中文, 维语)` 词条表；`tr(key, lang)` 按当前语言取对应译文，缺词回退到 key 本身。
- 规格名、相纸名单独用 `name_spec_<规格>`、`name_paper_<相纸>` 词条，不在通用词条里。

**接入一种新语言的步骤**

1. 在 `Lang` 枚举里新增一项（如 `EN("en", "English")`），并在 `fromCode` 里补上解析分支。
2. 把 `STRINGS` 的取值扩展为对应语言数量的映射（或改成 `Map<String, Map<Lang, String>>`），在 `tr` 中按 `lang` 取译文；逐条补齐通用词条与 `name_spec_*` / `name_paper_*` 名词条。
3. 若新语言是 RTL 书写方向，在 `MainActivity` 的语言方向判断里为该语言提供 `LayoutDirection.Rtl`；若系统缺少该语言字体，在 `Strings.kt` 定义 `FontFamily` 并把字体文件放入 `app/src/main/res/font/`。
4. 底部语言切换按钮遍历 `Lang.values()`，枚举补全后会自动出现新选项，无需改动按钮布局。

## 🥚 隐藏彩蛋

> 平时藏得比较深，留个小线索：在规格页**长按规格标题**，会滑出一个专属抽屉。

里面是一个固定二寸比例的号码照小工具：填写证件号码后，把号码合成到照片下方，可单独导出一张 JPG。

> 小插曲：这个功能一直没找到更顺手的入口位置，就先临时定在长按标题上了；以后想到更合适的地方再挪过去 😆

## 📜 第三方与字体声明

- **Roboto** 字体：Apache-2.0，声明见 `third_party_notices/ROBOTO_LICENSE.txt`，许可证全文见根目录 `LICENSE`。
- **UKIJ Tor** 维语字体：LGPL-2.1+，声明见 `third_party_notices/UKIJ_TOR_LICENSE.txt`。
- AndroidX、Compose、Coroutines 等依赖均采用 Apache-2.0。
- COUI（coui-kmp）采用 Apache-2.0；COUI Kit（ItosEO, COUI-Kit）采用 MPL-2.0。

## 🗂️ 随仓库分发的资源

- **字体**：Roboto Regular（Apache-2.0）、UKIJ Tor（LGPL-2.1+）位于 `app/src/main/res/font/`，许可声明见 `third_party_notices/`。
- **启动图标**：矢量前景 `drawable/ic_launcher_foreground.xml` + 自适应图标配置（`mipmap-anydpi-v26/`），各密度位图位于 `mipmap-*/`；矢量源见根目录 `app_icon.svg`。
- **署名标志**：OS monogram 位图位于 `drawable/osmanli_mark.png`。

## 📄 许可证与署名

本项目采用 **Apache-2.0** 许可证，详见 [LICENSE](LICENSE)。

- 👤 原作者：**Osmanli**（Osmanjan Nurmamat，[@River5201314](https://github.com/River5201314)）
- 二次分发、转载，或基于本项目修改后再发布时，请保留 `LICENSE` 中的版权署名；如确有特殊原因无法保留，也请在说明处注明原作者。

<p align="center">
  <img src="app/src/main/res/drawable/osmanli_mark.png" width="34" alt="Osmanli">
  <br>
  <sub>Osmanli</sub>
</p>
