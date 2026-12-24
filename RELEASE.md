# TallyFold v1.0.0

[Windows x64](https://github.com/xinlym/tallyfold/releases/download/v1.0.0/TallyFold-windows-x64.zip) · [macOS Apple silicon](https://github.com/xinlym/tallyfold/releases/download/v1.0.0/TallyFold-macos-arm64.zip) · [macOS Intel](https://github.com/xinlym/tallyfold/releases/download/v1.0.0/TallyFold-macos-x64.zip) · [Android](https://github.com/xinlym/tallyfold/releases/download/v1.0.0/TallyFold-android.apk) · [SHA256SUMS](https://github.com/xinlym/tallyfold/releases/download/v1.0.0/SHA256SUMS)

Compare packing slips offline. Paste one unit per line into **Expected** and **Received**, then choose **Compare**. Every exact match cancels one unit on each side. Select **Missing** or **Extra** for quantities by item. Use the copy button to get one plain line per remaining unit. Editing either list clears the comparison.

**Example** — Expect two Bolt, three Seal and one 007. Receive one each of Bolt, Seal, 007 and Clip. The totals are **3 matched, 3 missing, 1 extra**. Copy missing gives Bolt, Seal and Seal on separate lines. Copy extra gives Clip.

[Desktop preview](docs/desktop.png) · [Android preview](docs/android.png)

- Either list may be empty. Enter at least one item overall. Blank lines and whitespace at the edges are ignored. Case, internal spacing and leading zeros matter. Repeat names for quantities. Each list is limited to 50,000 UTF-16 code units including line breaks. Shorten and retry an oversized paste.
- Only the language choice is saved. Automatic follows the system with English fallback. Switching between English, 简体中文, 繁體中文 and 日本語 keeps lists, results and the selected view. Select the first option to restore Automatic.
- No network connection is needed. The system clipboard may be accessible to other apps or retained by history and sync. Avoid copying sensitive lists.
- Verify the downloaded file against **SHA256SUMS**. On **Windows x64**, extract the entire ZIP and open TallyFold.exe. Windows may warn about unsigned software. On **macOS**, choose the matching processor, unzip and open TallyFold. Gatekeeper may block unnotarized applications. On **Android 8–16** (API 26–36), install the signed APK.
- Keep the desktop runtime and legal notices with the application. [Eclipse Temurin 17.0.21.1+2 source](https://github.com/adoptium/temurin17-binaries/releases/download/jdk-17.0.21.1%2B2/OpenJDK17U-jdk-sources_17.0.21.1_2.tar.gz). AI assisted with code, tests and documentation.

## 中文

将装箱单和实收清单分别粘贴到**应收**和**实收**，每件一行，点**对比**。每次精确匹配从两侧各抵消一件。选择**缺少**或**多出**查看分组数量，点复制即可得到每件一行的纯文本。修改输入后需重新对比。

例如，应收 Bolt 两件、Seal 三件、007 一件，实收 Bolt、Seal、007、Clip 各一件。结果为**相符 3 件、缺少 3 件、多出 1 件**。复制缺少项得到 Bolt、Seal、Seal 三行，复制多出项得到 Clip。

- 可以留空一侧，至少输入一件物品。忽略空行和首尾空白，保留大小写、内部空格和前导零。每侧最多 50,000 个 UTF-16 代码单元，含换行。超限时请缩短后重新粘贴。
- 离线处理，只保存语言选择。默认跟随系统，不支持的语言回退到英语。切换英语、简体中文、繁体中文和日语会保留清单、结果及当前视图。选择第一项可恢复跟随系统。
- 系统剪贴板可能被其他应用读取，也可能保留历史记录或跨设备同步。敏感内容请谨慎复制。
- 请用 **SHA256SUMS** 核对下载文件。Windows x64 版请完整解压并打开 TallyFold.exe，系统可能提示未签名。macOS 按芯片选择版本，解压后打开，系统可能阻止未经公证的应用。安卓 8–16 请安装已签名的 APK。
- 桌面版请保留 Temurin 17.0.21.1+2 运行环境和法律声明，源码链接见上方。代码、测试和文档使用了 AI 辅助。
