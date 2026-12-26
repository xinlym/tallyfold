# TallyFold 1.0.0

[简体中文](README.md) · **English** · [繁體中文](README.zh-TW.md) · [日本語](README.ja.md)

TallyFold compares a packing slip with what arrived, counts missing and extra units offline, and lets you copy the differences for a supplier or a second count.

[Windows x64](https://github.com/xinlym/tallyfold/releases/download/v1.0.0/TallyFold-windows-x64.zip) · [macOS Apple Silicon](https://github.com/xinlym/tallyfold/releases/download/v1.0.0/TallyFold-macos-arm64.zip) · [macOS Intel](https://github.com/xinlym/tallyfold/releases/download/v1.0.0/TallyFold-macos-x64.zip) · [Android](https://github.com/xinlym/tallyfold/releases/download/v1.0.0/TallyFold-android.apk) · [SHA256SUMS](https://github.com/xinlym/tallyfold/releases/download/v1.0.0/SHA256SUMS)

![Desktop view showing the packing slip, received items and missing quantities](docs/desktop.png)

<img src="docs/android.png" width="260" alt="Checking a delivery in TallyFold on Android">

## Install TallyFold

Before opening the download, compare its SHA-256 hash with the entry for the same filename in **SHA256SUMS**. If they differ, stop and download the file again.

- **Windows x64** — Extract the entire ZIP to a simple path such as `C:\Apps\TallyFold` and open `TallyFold.exe`. Windows may warn that the executable is unsigned.
- **macOS** — Choose Apple Silicon or Intel to match your Mac. Unzip the archive and open TallyFold. Gatekeeper may block apps that have not been notarized.
- **Android 8–16 (API 26–36)** — Install the signed release APK. The app requests no permissions.

Keep the desktop launcher, JAR, bundled Java runtime and legal notices together. Moving the launcher alone can prevent the app from starting.

## Check a delivery

1. Paste the packing slip into **Expected** and your count into **Received**. Enter one unit per line. For three seals, enter `Seal` on three separate lines.
2. Choose **Compare**. Each exact match pairs one unit from each list. **Matched**, **Missing** and **Extra** count units. The details group the remaining units by name.
3. Select **Missing** or **Extra**, then choose **Copy missing** or **Copy extra**. The plain text lists one unit per line, grouped in the order each name first appeared in that list.

### Which of the six expected items are missing?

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

<img src="docs/step-1.png" width="760" alt="Simplified Chinese interface with six expected units and four received units entered before comparison">

Enter one unit per line in each list before choosing Compare (Simplified Chinese interface).

The totals are **3 matched, 3 missing and 1 extra**. The two missing rows show `Bolt` × 1 and `Seal` × 2. **Copy missing** gives you three lines you can send to the supplier.

```text
Bolt
Seal
Seal
```

**Copy extra** gives you one line, `Clip`.

<img src="docs/step-2.png" width="760" alt="Simplified Chinese interface showing 3 matched, 3 missing and 1 extra, with Clip listed under Extra">

Choose Compare, then Extra to see the one extra Clip (Simplified Chinese interface).

## Frequently asked questions

**Why didn't two similar names match?**

TallyFold ignores blank lines and whitespace at the start and end of each line. It preserves case, internal spaces and leading zeros. For example, `Bolt` differs from `bolt`, `A  B` differs from `A B`, and `007` differs from `7`. The line `Seal x3` counts as one item with that literal name. Reordering lines doesn't change the totals.

**Can I leave a list empty?**

Yes. If **Received** is empty, every expected unit is missing. If **Expected** is empty, every received unit is extra. Enter at least one item across the two lists.

**Why did the results disappear or a paste fail?**

Editing either list clears the comparison. Each list accepts up to 50,000 UTF-16 code units, including line breaks. Some characters use two units. TallyFold rejects an edit over the limit. Shorten the text, edit the list again and choose **Compare**.

**Can I change the language without losing my count?**

Yes. **Language** offers English, Simplified Chinese, Traditional Chinese and Japanese. Switching keeps both lists, the selected view and the results. The first option, **Automatic**, follows the system language by default and falls back to English.

## Data and privacy

TallyFold processes both lists on your device and has no network access code. It saves only your language choice. Closing the app can discard your lists. Save a separate copy if you need them later.

**The system clipboard is shared.** Other apps may read copied text. Clipboard history and cross-device sync may retain it. Avoid copying sensitive items and clear clipboard history when needed.

<details>
<summary>Build from source and run tests offline</summary>

Put JDK 21 and Go on `PATH`. Set `ANDROID_HOME` to an Android SDK with platform 36 and Build Tools 36.0.0. From the repository root, run the build script.

```sh
./build.sh
```

The script runs headless Java checks, Android checks and Go launcher tests. It prints a private output directory on the last line. It produces a Java 8-compatible JAR, three native launchers and an aligned unsigned APK. Release packaging, bundling the runtime and signing are separate steps.

Set the shell variable `out` to the printed directory. On a graphical desktop, launch the JAR with this command.

```sh
java -jar "$out/TallyFold.jar"
```

The separate keyboard and clipboard test requires a JDK with graphical support, Xvfb, xauth and CJK fonts. **Run it in a private session because it replaces the session clipboard.**

```sh
xvfb-run -a -s '-screen 0 1280x900x24' java -ea -cp "$out/TallyFold.jar:$out/tests" tallyfold.RobotTest "$out/screenshots"
```

The test saves `empty.png` and `example.png` in `$out/screenshots`.

</details>

## Runtime, licensing and AI assistance

Keep the Java runtime license and legal notices with the desktop app. [Eclipse Temurin 17.0.21.1+2 source](https://github.com/adoptium/temurin17-binaries/releases/download/jdk-17.0.21.1%2B2/OpenJDK17U-jdk-sources_17.0.21.1_2.tar.gz) is available separately. This release has no separate license file for the TallyFold source code.

AI assisted with implementation, testing and documentation.

<p align="center"><img src="docs/support.png" width="480" alt="Optional support via WeChat Pay or Alipay"><br><a href="https://paypal.me/xinlym">Support TallyFold via PayPal (optional)</a></p>
