# TallyFold 1.0.0

**简体中文** · [English](README.en.md) · [繁體中文](README.zh-TW.md) · [日本語](README.ja.md)

TallyFold 可离线核对装箱单和实收物品，按件统计缺少和多出的物品，还能复制差异清单，方便复点或联系供货商。

[Windows x64](https://github.com/xinlym/tallyfold/releases/download/v1.0.0/TallyFold-windows-x64.zip) · [macOS Apple Silicon](https://github.com/xinlym/tallyfold/releases/download/v1.0.0/TallyFold-macos-arm64.zip) · [macOS Intel](https://github.com/xinlym/tallyfold/releases/download/v1.0.0/TallyFold-macos-x64.zip) · [Android](https://github.com/xinlym/tallyfold/releases/download/v1.0.0/TallyFold-android.apk) · [SHA256SUMS](https://github.com/xinlym/tallyfold/releases/download/v1.0.0/SHA256SUMS)

![桌面版缺少明细：Bolt 少 1 件，Seal 少 2 件](docs/screens/zh-CN/desktop.png)

<img src="docs/screens/zh-CN/android.png" width="260" alt="Android 版启动页，应收和实收两栏均为空">

## 安装

打开下载文件前，先计算文件的 SHA-256 值，与 **SHA256SUMS** 中同名文件的记录核对。如果不一致，请停止安装并重新下载。

- **Windows x64** — 将整个 ZIP 压缩包解压到简单的英文路径，如 `C:\Apps\TallyFold`，再打开 `TallyFold.exe`。Windows 可能会提示程序未签名。
- **macOS** — 根据 Mac 的芯片选择 Apple Silicon 或 Intel 版，解压后打开 TallyFold。Gatekeeper 可能会阻止未经公证的应用运行。
- **Android 8–16（API 26–36）** — 安装已签名的发布版 APK。应用不申请任何权限。

桌面版请保留解压后的目录结构，将启动程序、JAR、Java 运行环境和法律声明放在一起。单独移走启动程序可能导致应用无法启动。

## 核对到货物品

1. 将装箱单粘贴到**应收**，将清点结果粘贴到**实收**。每行一件，同一种物品有几件就写几行。例如，有三件 `Seal` 就写三行 `Seal`。
2. 点**对比**。名称完全相同的物品在两边各抵消一件。**相符、缺少、多出**都按件数统计，差异明细按名称合并显示。
3. 选择**缺少**或**多出**，再点**复制缺少项**或**复制多出项**。复制出的纯文本每件一行，同名物品排在一起，各组按名称在对应清单中首次出现的顺序排列。

### 装箱单上有六件，还缺哪些？

**应收**

```text
Bolt
Bolt
Seal
Seal
Seal
007
```

**实收**

```text
Bolt
Seal
007
Clip
```

<img src="docs/screens/zh-CN/step-1.png" width="760" alt="应收栏已输入六件，实收栏已输入四件，尚未对比">

将六件应收物品和四件实收物品分别填入两栏，每件一行。

结果为**相符 3 件、缺少 3 件、多出 1 件**。缺少的明细只有两行，因为 `Bolt` 少了 1 件，`Seal` 少了 2 件。点**复制缺少项**会得到下面三行，可以直接发给供货商。

```text
Bolt
Seal
Seal
```

点**复制多出项**只会得到一行 `Clip`。

<img src="docs/screens/zh-CN/step-2.png" width="760" alt="已选中多出，相符 3 件、缺少 3 件、多出 1 件，明细为 Clip 1 件">

点「对比」，再选「多出」，就能看到多收的 1 件 Clip。

## 常见问题

**为什么看起来相似的名称没有匹配上？**

对比时会忽略空行和每行首尾的空白，保留大小写、内部空格和前导零。`Bolt` 与 `bolt`、`A  B` 与 `A B`、`007` 与 `7` 都是不同的名称。`Seal x3` 会被当成一个完整名称，只算一件。调整行序不影响统计结果。

**能只填一边吗？**

可以。实收为空时，应收物品全部计入缺少。应收为空时，实收物品全部计入多出。两份清单合起来至少要有一件物品。

**为什么结果消失了，或者粘贴不进去？**

修改任一清单都会清除上次对比结果。每份清单最多容纳 50,000 个 UTF-16 代码单元，换行也计入其中，部分字符占两个单元。超限的修改会被拒绝。请缩短内容，重新编辑清单，再点**对比**。

**切换语言会丢失清点结果吗？**

不会。在顶部的**语言**中可选择英语、简体中文、繁体中文或日语。切换后会保留两份清单、当前视图和对比结果。第一项**跟随系统**是默认设置，系统语言不受支持时显示英语。

## 数据与隐私

TallyFold 在本机处理清单，没有联网代码，只保存语言选择。关闭应用后清单可能丢失，需要留存的内容请另行保存。

**系统剪贴板是共享的。** 其他应用可能读取复制的内容，剪贴板历史记录和跨设备同步也可能保留这些内容。请避免复制敏感信息，必要时清除剪贴板历史记录。

<details>
<summary>从源码离线构建并运行测试</summary>

将 JDK 21 和 Go 加入 `PATH`，将 `ANDROID_HOME` 指向包含 Android SDK 平台 36 和构建工具 36.0.0 的 SDK 目录。在仓库根目录运行以下命令。

```sh
./build.sh
```

脚本会运行无图形界面的 Java 检查、Android 检查和 Go 启动程序测试，最后一行会打印私有输出目录。构建产物包括兼容 Java 8 的 JAR、三个原生启动程序和经过对齐处理的未签名 APK。发布打包、捆绑运行环境和签名需要另外完成。

将 Shell 变量 `out` 设为脚本打印的目录。在图形桌面环境中运行以下命令启动 JAR。

```sh
java -jar "$out/TallyFold.jar"
```

键盘和剪贴板测试需单独运行，依赖支持图形界面的 JDK、Xvfb、xauth 和中日韩字体。**测试会覆盖当前会话的剪贴板内容，请在独立的私有会话中运行。**

```sh
xvfb-run -a -s '-screen 0 1280x900x24' java -ea -cp "$out/TallyFold.jar:$out/tests" tallyfold.RobotTest "$out/screenshots"
```

测试会将 `empty.png` 和 `example.png` 保存到 `$out/screenshots` 目录。

</details>

## 运行环境、许可证与 AI 辅助说明

请保留桌面版所附的 Java 运行环境许可证和法律声明。可另行下载 [Eclipse Temurin 17.0.21.1+2 源码](https://github.com/adoptium/temurin17-binaries/releases/download/jdk-17.0.21.1%2B2/OpenJDK17U-jdk-sources_17.0.21.1_2.tar.gz)。此版本的 TallyFold 源码没有单独的许可证文件。

代码实现、测试和文档编写使用了 AI 辅助。

<p align="center"><img src="docs/support.png" width="480" alt="通过微信支付或支付宝自愿打赏"><br><a href="https://paypal.me/xinlym">通过 PayPal 自愿打赏</a></p>
