[README.md](https://github.com/user-attachments/files/27695657/README.md)
# OldPhoneClock (復古手機時鐘)

一個專為 Android 裝置設計的簡約桌面時鐘 App，提供大字體時間、農曆日期以及來自臺灣中央氣象署 (CWA) 的即時天氣資訊。特別適合將舊手機轉化為實用的桌面擺飾。

## 功能特點

- **雙排大字體時間**：時、分垂直排列，遠處也能清晰閱讀。
- **農曆日期顯示**：整合 `lunar-java` 庫，提供精確的農曆月份與日期。
- **即時天氣預報**：對接中央氣象署 (CWA) API，顯示目標地區（如：永和區）的平均溫度與天氣現象。
- **楙體 (Iansui Font)**：全介面採用開源字體「楙體」，呈現獨特的復古視覺風格。
- **全螢幕模式**：自動隱藏狀態列與導覽列，專注於時鐘顯示。

## 畫面截圖

*(建議在此處放置 App 執行畫面)*

## 技術規格

- **開發語言**：Java
- **最低版本**：Android 7.0 (API 24) 或更高
- **主要依賴庫**：
  - `com.squareup.okhttp3:okhttp` (網路請求)
  - `cn.6tail:lunar` (農曆計算)
  - `androidx.appcompat` & `material` (UI 元件)

## 安裝說明

1. 到 [Releases](https://github.com/simonleetdn/OldPhoneClock/releases) 頁面下載最新的 `app-debug.apk`。
2. 在 Android 裝置上開啟「安裝未知來源應用程式」權限。
3. 執行安裝並開啟。

## 開發者設定

若要自行編譯此專案：

1. 複製此專案：`git clone https://github.com/simonleetdn/OldPhoneClock.git`
2. 申請 [中央氣象署開放資料平台](https://opendata.cwa.gov.tw/index) 的 API Key。
3. 在 `MainActivity.java` 中替換 `url` 內的 `Authorization` 參數為您的 API Key。
4. 使用 Android Studio 開啟專案並 Build APK。

## 授權聲明

- **字體**：芫荽 (Iansui) 採用 [SIL Open Font License 1.1](https://scripts.sil.org/OFL)。
- **氣象資料**：資料來源由「中央氣象署」提供。
- **程式碼**：MIT License.
