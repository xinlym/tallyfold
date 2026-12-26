# TallyFold 1.0.0

[简体中文](README.md) · [English](README.en.md) · **繁體中文** · [日本語](README.ja.md)

TallyFold 可離線比對裝箱單與實際到貨數量，逐項列出短缺和多出的件數，方便你複製明細，向供應商確認或重新清點。

[Windows x64](https://github.com/xinlym/tallyfold/releases/download/v1.0.0/TallyFold-windows-x64.zip) · [macOS Apple Silicon](https://github.com/xinlym/tallyfold/releases/download/v1.0.0/TallyFold-macos-arm64.zip) · [macOS Intel](https://github.com/xinlym/tallyfold/releases/download/v1.0.0/TallyFold-macos-x64.zip) · [Android](https://github.com/xinlym/tallyfold/releases/download/v1.0.0/TallyFold-android.apk) · [SHA256SUMS](https://github.com/xinlym/tallyfold/releases/download/v1.0.0/SHA256SUMS)

![桌面版的短缺明細顯示 Bolt 少 1 件、Seal 少 2 件](docs/screens/zh-TW/desktop.png)

<img src="docs/screens/zh-TW/android.png" width="260" alt="Android 版啟動畫面，應收與實收兩欄皆為空白">

## 下載後如何安裝？

開啟檔案前，請先計算下載檔的 SHA-256 雜湊值，對照 **SHA256SUMS** 中相同檔名的紀錄。若兩者不符，請先停止安裝，重新下載檔案。

- **Windows x64** — 將整個 ZIP 壓縮檔解壓縮到簡短的英文路徑，例如 `C:\Apps\TallyFold`，再開啟 `TallyFold.exe`。Windows 可能會提醒你執行檔未經簽署。
- **macOS** — 依 Mac 的晶片選擇 Apple Silicon 或 Intel 版本。解壓縮後開啟 TallyFold。Gatekeeper 可能會阻擋未經公證的應用程式。
- **Android 8–16（API 26–36）** — 安裝已簽署的正式版 APK。應用程式不會要求任何權限。

桌面版請保留解壓縮後的資料夾結構，讓啟動程式、JAR、Java 執行環境及法律聲明放在一起。只移動啟動程式可能會導致應用程式無法開啟。

## 清點到貨品項

1. 將裝箱單貼到「**應收**」，清點後的清單貼到「**實收**」。每件各占一行。同一品項有幾件，就輸入幾行。例如，若有三件 `Seal`，就分三行輸入 `Seal`。
2. 按「**比對**」。兩份清單中名稱完全相同的品項，每次各抵銷一件。「**相符**」、「**短缺**」和「**多出**」顯示的是件數，明細則將同名品項合併為一列。
3. 選取「**短缺**」或「**多出**」，再按「**複製短缺項目**」或「**複製多出項目**」。複製的純文字每件一行，同名品項會排在一起，依各品項在該份清單中首次出現的順序排列。

### 裝箱單列了六件，還缺哪些？

**應收**

```text
Bolt
Bolt
Seal
Seal
Seal
007
```

**實收**

```text
Bolt
Seal
007
Clip
```

<img src="docs/screens/zh-TW/step-1.png" width="760" alt="應收欄已填入六件，實收欄已填入四件，尚未比對">

將應收的六件和實收的四件分別填入兩欄，每件一行。

比對結果為**相符 3 件、短缺 3 件、多出 1 件**。短缺明細只有兩列，分別是 `Bolt` 少 1 件、`Seal` 少 2 件。按「**複製短缺項目**」會得到以下三行，可直接貼給供應商。

```text
Bolt
Seal
Seal
```

按「**複製多出項目**」則只會複製一行 `Clip`。

<img src="docs/screens/zh-TW/step-2.png" width="760" alt="比對結果為相符 3 件、短缺 3 件、多出 1 件，多出明細列出 Clip 1 件">

按「比對」後選取「多出」，就能看到多出的 1 件 Clip。

## 常見問題

**為什麼名稱看起來很像，卻被列為不同品項？**

比對時會略過空白行和每行頭尾的空白，但會區分英文字母大小寫、名稱中間的空格，以及開頭的零。`Bolt` 和 `bolt`、`A  B` 和 `A B`、`007` 和 `7` 都算不同品項。若輸入 `Seal x3`，整行會當成品名，只算一件。調整行的順序不影響統計結果。

**可以只填一份清單嗎？**

可以。「實收」留白時，應收品項全數列為短缺。「應收」留白時，實收品項全數列為多出。兩份清單合計至少要有一件。

**為什麼比對結果消失了，或是無法貼上整份清單？**

只要編輯其中一份清單，上次的比對結果就會清除。每份清單的上限為 50,000 個 UTF-16 編碼單元，包含換行字元。部分字元會占兩個單元。超過上限的變更不會套用，請縮短內容後重新編輯，再按「**比對**」。

**切換語言後，還能看到剛才的結果嗎？**

可以。從畫面上方的「**語言**」可選擇英文、簡體中文、繁體中文或日文。切換時會保留兩份清單、目前檢視的項目和比對結果。選回第一項「**跟隨系統**」即可恢復預設值。若系統語言不在支援範圍內，介面會顯示英文。

## 資料與隱私

TallyFold 在裝置上處理清單，沒有連網功能，只會儲存語言偏好設定。關閉應用程式後，清單可能會消失，需要保留的資料請另行儲存。

**系統剪貼簿可供其他應用程式共用。** 其他應用程式可能讀取你複製的文字，剪貼簿歷程記錄或跨裝置同步也可能保留副本。請避免複製敏感資料，必要時清除剪貼簿歷程記錄。

<details>
<summary>從原始碼離線建置並執行測試</summary>

將 JDK 21 和 Go 加入 `PATH`，並將 `ANDROID_HOME` 指向已安裝 Android SDK 平台 36 和建置工具 36.0.0 的 SDK 目錄。在原始碼存放庫的根目錄執行下列指令。

```sh
./build.sh
```

指令稿會執行不需圖形介面的 Java 檢查、Android 檢查和 Go 啟動程式測試。最後一行會顯示只有目前使用者能存取的輸出目錄。建置後會產生相容於 Java 8 的 JAR、三個原生啟動程式，以及已對齊但尚未簽署的 APK。製作發行套件、納入執行環境及簽署需另行處理。

將 Shell 變數 `out` 設為上述目錄。在圖形桌面環境中，使用下列指令啟動 JAR。

```sh
java -jar "$out/TallyFold.jar"
```

鍵盤與剪貼簿測試須另外執行，需準備支援圖形介面的 JDK、Xvfb、xauth 和中日韓字型。**測試會覆寫目前工作階段的剪貼簿內容，請在獨立的私人工作階段中執行。**

```sh
xvfb-run -a -s '-screen 0 1280x900x24' java -ea -cp "$out/TallyFold.jar:$out/tests" tallyfold.RobotTest "$out/screenshots"
```

測試會將 `empty.png` 和 `example.png` 存入 `$out/screenshots` 目錄。

</details>

## 執行環境、授權與 AI 協助說明

請保留桌面版所附的 Java 執行環境授權條款與法律聲明。[Eclipse Temurin 17.0.21.1+2 原始碼](https://github.com/adoptium/temurin17-binaries/releases/download/jdk-17.0.21.1%2B2/OpenJDK17U-jdk-sources_17.0.21.1_2.tar.gz)可另行下載。此版本未另附 TallyFold 原始碼的授權檔案。

程式開發、測試與文件撰寫均有使用 AI 協助。

<p align="center"><img src="docs/support.png" width="480" alt="透過微信支付或支付寶自願贊助"><br><a href="https://paypal.me/xinlym">透過 PayPal 自願贊助</a></p>
