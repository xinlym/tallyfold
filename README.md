# TallyFold 1.0.0

[Windows x64](https://github.com/xinlym/tallyfold/releases/download/v1.0.0/TallyFold-windows-x64.zip) · [macOS Apple silicon](https://github.com/xinlym/tallyfold/releases/download/v1.0.0/TallyFold-macos-arm64.zip) · [macOS Intel](https://github.com/xinlym/tallyfold/releases/download/v1.0.0/TallyFold-macos-x64.zip) · [Android](https://github.com/xinlym/tallyfold/releases/download/v1.0.0/TallyFold-android.apk) · [SHA256SUMS](https://github.com/xinlym/tallyfold/releases/download/v1.0.0/SHA256SUMS)

Compare a packing slip with what arrived. TallyFold counts each unit offline, groups the differences, and lets you copy a list for a supplier or a second count.

![Desktop comparison of expected and received items](docs/desktop.png)

## Check a delivery

1. Paste the packing slip into **Expected** and your count into **Received**. Use one line per unit. For three seals, enter `Seal` on three lines. You can leave either list empty.
2. Choose **Compare**. Each exact match cancels one unit on each side. **Matched**, **Missing** and **Extra** count units. Each row below shows one name and its remaining quantity.
3. Select **Missing** or **Extra**, then **Copy missing** or **Copy extra**. The plain text repeats each name by quantity in first-seen group order. Editing either list clears the result. Choose **Compare** again after edits.

### Try it

**Expected**

```text
Bolt
Bolt
Seal
Seal
Seal
007
```

**Received**

```text
Bolt
Seal
007
Clip
```

The totals are **3 matched, 3 missing, 1 extra**. The missing rows show 1 Bolt and 2 Seal. Copying them gives three lines, `Bolt`, `Seal` and `Seal`. The extra list contains `Clip`.

<img src="docs/android.png" width="320" alt="TallyFold on Android">

## Matching and privacy

- Blank lines and whitespace at either end of a line are ignored. Case, internal spaces and leading zeros matter. `007` differs from `7`. A line such as `Seal x3` counts as one literal item. Line order does not affect the totals.
- Each list allows 50,000 UTF-16 code units including line breaks. Some characters count twice. An oversized edit is rejected. Shorten the text, edit the list and compare again. If both lists are blank, enter at least one item.
- Processing stays on your device. TallyFold has no network access code and saves only your language choice. Closing the app can discard your lists. **The system clipboard is shared.** Other apps, clipboard history or device sync may retain copied text. Avoid copying sensitive data and clear clipboard history when needed.
- **Language** starts on **Automatic** and uses English for unsupported systems. You can switch between English, 简体中文, 繁體中文 and 日本語 while keeping both lists, the selected view and results. Choose the first option to follow the system again.

## Install a release

Check your download against **SHA256SUMS**. The desktop ZIPs are designed to include a Java runtime and its legal notices. Keep the extracted files together.

- **Windows x64** — Extract the whole ZIP to a simple path such as `C:\Apps\TallyFold` and open `TallyFold.exe`. Windows may warn about an unsigned executable.
- **macOS** — Choose Apple silicon or Intel to match your Mac. Unzip and open TallyFold. Gatekeeper may block an app without notarization.
- **Android 8–16** — Install the signed release APK. The app requests no permissions.

[Eclipse Temurin 17.0.21.1+2 source](https://github.com/adoptium/temurin17-binaries/releases/download/jdk-17.0.21.1%2B2/OpenJDK17U-jdk-sources_17.0.21.1_2.tar.gz). AI assisted with implementation, testing and documentation.

## Build offline

Put JDK 21 and Go on PATH. Set ANDROID_HOME to an SDK with platform 36 and build tools 36.0.0. Run `./build.sh`. It runs the headless checks and prints a private output directory on the last line. It produces a Java 8-compatible JAR, three native launchers and an aligned unsigned APK. Release packaging, runtime bundling and signing are separate.

Set `out` to that directory. Use `java -jar "$out/TallyFold.jar"` on a graphical desktop. For the separate keyboard and clipboard test, use a graphical JDK, Xvfb, xauth and CJK fonts in a private session.

```sh
xvfb-run -a -s '-screen 0 1280x900x24' java -ea -cp "$out/TallyFold.jar:$out/tests" tallyfold.RobotTest "$out/screenshots"
```

The test captures `empty.png` and `example.png` in the screenshots directory. It replaces the session clipboard.

## 中文

TallyFold 可离线核对装箱单和实收物品。每件物品占一行，相同物品有几件就输入几行。

1. 将装箱单粘贴到**应收**，将清点结果粘贴到**实收**。任一侧可以留空，两侧都空时请至少输入一件物品。
2. 点**对比**。每次匹配从两边各抵消一件。**相符、缺少、多出**均按件数统计，明细按名称合并。修改任一清单后需重新对比。
3. 切换到**缺少**或**多出**，再点**复制缺少项**或**复制多出项**。复制结果按名称首次出现的顺序分组，每件一行，可直接粘贴复用。

上方示例中，应收 Bolt 两件、Seal 三件、007 一件，实收 Bolt、Seal、007、Clip 各一件。结果为相符 3 件、缺少 3 件、多出 1 件。复制缺少项会得到 Bolt、Seal、Seal 三行，多出项为 Clip。

忽略空行和每行首尾空白，保留大小写、内部空格及前导零。`007` 与 `7` 不同，`Seal x3` 只算一件。每份清单最多 50,000 个 UTF-16 代码单元，含换行。部分字符占两个单元。超限的输入会被拒绝，请缩短内容并重新编辑。

应用不联网，只保存语言选择，关闭后清单可能丢失。**系统剪贴板可共享**，其他应用、剪贴板历史或跨设备同步可能保留复制内容。敏感信息请谨慎复制，必要时清除剪贴板历史。

默认跟随系统，不支持的语言回退到英语。可在顶部切换英语、简体中文、繁体中文和日语，保留输入、当前视图和结果。选择第一项即可恢复跟随系统。

下载后请用 **SHA256SUMS** 核对文件。Windows x64 版请完整解压至简单英文路径，再打开 `TallyFold.exe`，系统可能提示未签名。macOS 请按芯片选择版本，解压后打开，系统可能阻止未经公证的应用。安卓 8–16 请安装已签名的发布版 APK。桌面发布包应随附 Temurin 17.0.21.1+2 运行环境和法律声明，源码链接见上方。代码、测试和文档使用了 AI 辅助。

离线构建需 JDK 21、Go、Android SDK 36 和构建工具 36.0.0。设置 PATH 和 ANDROID_HOME 后运行 `./build.sh`，最后一行是输出目录。图形测试单独运行，命令见上文。

<p align="center"><img src="docs/support.png" width="480" alt="微信或支付宝自愿打赏"><br><a href="https://paypal.me/xinlym">Support via PayPal · 自愿打赏</a></p>
