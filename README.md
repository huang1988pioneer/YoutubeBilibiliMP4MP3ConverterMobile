# 影音轉換大師 Android

桌面版 [YoutubeBilibiliMP4MP3Converter](https://github.com/huang1988pioneer/YoutubeBilibiliMP4MP3Converter) 的原生 Android 版（Kotlin、Jetpack Compose）。轉換在手機上完成，使用內建的 `yt-dlp` 與 `ffmpeg`，不經過自建伺服器。

## App 截圖

| 轉換 | 搜尋 | 下載 |
| :---: | :---: | :---: |
| <img src="docs/screenshots/convert.png" width="260" alt="貼上網址並選擇 MP4 畫質或 MP3"> | <img src="docs/screenshots/search.png" width="260" alt="選擇搜尋平台與顯示筆數"> | <img src="docs/screenshots/downloads.png" width="260" alt="查看轉換進度與已儲存的檔案"> |

## 功能

- 貼上 YouTube / Bilibili 網址，支援多行批次
- 從其他 App 分享連結，或直接開啟支援的影片網址
- 解析標題、時長、觀看次數、上傳日期
- 輸出 MP4（480P / 720P / 1080P / 4K）或 MP3
- 下載清單：進度、速度、完成 / 失敗，可在背景繼續
- 搜尋 YouTube / Bilibili，只保留標題或介紹含完整關鍵字的結果
- 最近 12 筆搜尋、我的最愛
- 字幕（預設關閉）：中文優先的外掛 `.srt`；MP4 內嵌字幕軌；MP3 另存 `.lrc`
- 可選下載整份播放清單
- 會員或需登入的影片可匯入 `cookies.txt`
- 完成的檔案存到「下載 / 影音轉換大師」

## 安裝

- [下載預覽版 v1.6.0-preview.1](https://github.com/huang1988pioneer/YoutubeBilibiliMP4MP3ConverterMobile/releases/download/v1.6.0-preview.1/YoutubeBilibiliMP4MP3Converter-v1.6.0-preview.1-android.apk)，採用新版介面，安裝後顯示為「影音轉換大師 預覽版」。
- [下載穩定版 v1.5.4](https://github.com/huang1988pioneer/YoutubeBilibiliMP4MP3ConverterMobile/releases/tag/v1.5.4)。

預覽版使用獨立簽章與套件 ID `com.huang1988pioneer.mediaconverter.preview`，可與穩定版並存。兩版的設定、Cookies 和紀錄各自獨立，完成的檔案都會存入「下載 / 影音轉換大師」。

畫質選項代表目標上限。4K 優先選取 2160p 串流，實際畫質依片源及帳號權限而定。部分 Bilibili 影片的 4K 畫質需要大會員權限。

此 APK 包含 `arm64-v8a` 與 `armeabi-v7a`。第一次開啟會解壓 Python 與 ffmpeg，並在有網路時更新 yt-dlp，請稍候。

YouTube 若出現 HTTP 403，請按「更新 yt-dlp」，或匯入已登入帳號匯出的 `cookies.txt`。

## 建置

需要 JDK 17 與 Android SDK（compileSdk 35）。

```bash
export JAVA_HOME=$(/usr/libexec/java_home -v 17)
echo "sdk.dir=$HOME/Library/Android/sdk" > local.properties
./gradlew :app:assembleRelease
```

簽章讀取專案根目錄的 `keystore.properties`（不進版控）：

```properties
storeFile=keystore/release.jks
storePassword=...
keyAlias=converter
keyPassword=...
```

預覽版使用相同欄位的 `keystore/preview.properties`，搭配獨立的金鑰，以 `./gradlew -Ppreview=true :app:assembleRelease` 建置。

未提供簽章檔時，release 組態無法簽名。單元測試：

```bash
./gradlew :app:testDebugUnitTest
```
