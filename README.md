# id-photo-layout（证件照排版）

一款基于 Kotlin + Jetpack Compose 的 Android 证件照排版工具：选择照片后按证件照规格自动排版到相纸，支持单规格 / 混搭多规格排版、号码照、导出图片或 PDF，并提供中文 / 维吾尔语双语界面。

## 功能

- **证件照规格**：一寸、小一寸、大一寸、二寸、小二寸、签证照等常用规格。
- **相纸尺寸**：5 寸、6 寸、7 寸、A4。
- **排版模式**：单规格满版排版；混搭模式下多种规格按二维装箱紧凑混排。
- **号码照**：固定二寸比例，可填写证件号码并合成到照片下方。
- **边框**：智能按底色判断 / 固定边框两种模式。
- **导出**：保存为 JPEG 图片或 PDF；导出记录可在记录页预览、再次保存。
- **双语**：中文、维吾尔语全局切换。

## 技术栈

- Kotlin、Jetpack Compose（UI / Foundation / Animation）
- AndroidX Activity / Lifecycle
- kotlinx-coroutines
- 自定义自绘底部抽屉、遮罩与交互动画

## 构建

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

## 目录结构

```
app/src/main/java/com/osmanjan/idphoto/
├── MainActivity.kt        # 根状态、导航、各抽屉与页面
├── model/IdSpec.kt        # 规格 / 相纸 / 混搭条目模型
├── repo/                  # 合成、导出、记录与设置持久化
└── i18n/Strings.kt       # 中维文案字典与语言切换
```

## 第三方与字体声明

- **Roboto** 字体：Apache-2.0，声明见 `third_party_notices/ROBOTO_LICENSE.txt`，许可证全文见根目录 `LICENSE`。
- AndroidX、Compose、Coroutines 等依赖均采用 Apache-2.0。
- 界面组件库 COUI：第三方组件，许可以其源码仓库为准。

## 随仓库分发的资源说明

本仓库通过文本通道分发，**未包含二进制字体文件与位图图标**：

- 维语内置 TTF、Roboto TTF 未入库；界面回退系统默认字体。如需与发布包一致的字体，可将对应 TTF 放入 `app/src/main/res/font/`，并在 `i18n/Strings.kt`、`MainActivity.kt` 中恢复 `R.font.*` 引用。
- 启动图标使用 `drawable/ic_launcher_foreground.xml` 矢量前景 + 自适应图标（`mipmap-anydpi-v26/`）；各密度位图未入库。

## 许可证

本项目采用 **Apache-2.0** 许可证，详见 [LICENSE](LICENSE)。
