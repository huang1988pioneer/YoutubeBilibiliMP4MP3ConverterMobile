# 影音轉換大師 Android v1.6.2

桌面版 [YoutubeBilibiliMP4MP3Converter](https://github.com/huang1988pioneer/YoutubeBilibiliMP4MP3Converter) 的原生 Android 版（Kotlin、Jetpack Compose）。轉換在手機上完成，使用內建的 `yt-dlp` 與 `ffmpeg`，不經過自建伺服器。

## App 截圖

| 轉換 | 搜尋 | 下載 |
| :---: | :---: | :---: |
| <img src="docs/screenshots/convert.png" width="260" alt="貼上網址並選擇 MP4 畫質或 MP3"> | <img src="docs/screenshots/search.png" width="260" alt="選擇搜尋平台與顯示筆數"> | <img src="docs/screenshots/downloads.png" width="260" alt="查看轉換進度與已儲存的檔案"> |

## 功能

- 可用空格、換行或中文逗號分隔多個網址，也能貼上「影片：網址」這類分享文字
- 按「追加」分次貼上，自動略過重複連結。剪貼簿空白、沒有有效網址或全部重複時會顯示提示
- 按「解析網址」依序預覽各連結的封面與影片資料，個別解析失敗不會中斷其他連結
- 首頁「最近連結」保留 20 組已解析或送出下載的網址
- 在「進階設定」切換淺色、深色或跟隨系統，重新開啟時保留選擇
- 從其他 App 分享連結，或直接開啟支援的影片網址
- 輸出 MP4（480P / 720P / 1080P / 4K）或 MP3
- 背景下載時顯示進度、速度與可取得的剩餘時間。新完成的單檔 MP4 會在可讀取時列出實際解析度
- 失敗可按「重試」沿用原本選項，或一次帶入失敗連結重新選擇格式
- 本機保存最近 100 筆已結束的任務。確認清除紀錄會一併移除最近連結，保留進行中的任務和已下載的檔案
- 搜尋 YouTube / Bilibili，只保留標題或介紹含完整關鍵字的結果
- 最近 12 筆搜尋、我的最愛
- 字幕（預設關閉）：中文優先的外掛 `.srt`；MP4 內嵌字幕軌；MP3 另存 `.lrc`
- 可選下載整份播放清單
- 會員或需登入的影片可匯入 `cookies.txt`
- 完成的檔案存到「下載 / 影音轉換大師」

## 安裝

[下載 Android v1.6.2 正式版 APK](https://github.com/huang1988pioneer/YoutubeBilibiliMP4MP3ConverterMobile/releases/download/v1.6.2/YoutubeBilibiliMP4MP3Converter-v1.6.2-android.apk)

- 從 v1.6.0-preview.1、v1.6.0 或 v1.6.1 升級時直接安裝，原有設定與紀錄會保留。正式版沿用相同簽章及套件 ID `com.huang1988pioneer.mediaconverter.preview`。
- 使用 [v1.5.4](https://github.com/huang1988pioneer/YoutubeBilibiliMP4MP3ConverterMobile/releases/tag/v1.5.4) 的裝置會另外安裝新版，兩個 App 的顯示名稱相同。可在「進階設定」查看版本。兩版的設定、Cookies 和紀錄各自獨立，共用「下載 / 影音轉換大師」資料夾。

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

簽章讀取專案中的 `keystore/preview.properties`（不進版控）：

```properties
storeFile=keystore/preview.jks
storePassword=...
keyAlias=preview
keyPassword=...
```

未提供簽章檔時，release 組態無法簽名。單元測試：

```bash
./gradlew :app:testDebugUnitTest
```

## 自動發布

本機需有原版簽章、已登入的 GitHub CLI，並設定 `ANDROID_HOME` 和 Build Tools 35.0.0。更新 `versionName`、`versionCode` 和下載連結並提交至本機 main 後，執行 `./scripts/release.sh "本版更新說明"`。腳本會執行單元測試、建置 APK、核對簽章與套件版本，通過後推送 main 並建立公開的 GitHub Release。腳本會核對 GitHub 上的 APK 與本機檔案的 SHA-256，再印出下載連結。
