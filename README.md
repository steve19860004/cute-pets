# 🐾 萌寵樂園（cute-pets）

給 3–6 歲小朋友玩的可愛動物 Android 遊戲。**完全離線、沒有網路權限、沒有廣告、不收集資料。**

📥 **下載最新版 APK**：<https://github.com/steve19860004/cute-pets/releases/latest/download/CutePets.apk>

---

## 3.9.0 · 3D 樂園

[圖文介紹和遊戲影片](https://steve19860004.github.io/timeline-macrodroid-guide/cutepets.html) · [3D 模型產生、建置與測試](STUDIO.md)

在首頁選幼貓、兔子、老鼠或企鵝，進入 3D 客廳。左右滑動轉身，按特寫看表情，摸小腳讓牠跳起來。也可以打開衣櫥搭配帽子、眼鏡、領結與上衣。首頁的小遊戲與收集冊也改成 3D。按「經典版」可回到原有房間，兩套衣櫥的搭配分開保存。

正式 Android 套件為 tw.local.cutepets，最低 Android 7.0。3D 功能需要支援 WebGL 2 的 Android System WebView。程式與 GLB 模型均隨 APK 提供。Blender 編輯檔可依 STUDIO.md 從 art/build.py 產生。

## 怎麼安裝

1. 用手機打開上面的下載連結，下載 `CutePets.apk`。
2. 點下載好的檔案 → 如果跳出「不允許安裝未知來源」，按「設定」→ 允許這個瀏覽器（或檔案管理）安裝 → 返回再點一次安裝。
   - **vivo / iQOO**：可能會要求登入 vivo 帳號或跳出「安全掃描」，按「繼續安裝」即可。
   - **小米 / HyperOS**：可能顯示「未經安全檢測」，按「繼續安裝」；如果要求開啟「純淨模式」以外的選項，選「繼續安裝」。
3. 安裝完桌面會出現「萌寵樂園」。

> 不需要任何權限，也不用連網路。

## 怎麼玩

角色不是靜態圖片：會呼吸、會自己跳來跳去，被戳的地方會凹下去再 Q 彈回來。

| 地方 | 玩法 |
|---|---|
| 🏠 首頁 | 4 位好朋友在卡片裡動來動去，點一隻進到牠家。 |
| 🛋️ 客廳 | **摸頭**會開心冒愛心、**搔肚子**會咯咯笑、**戳腳**會跳起來；**按住可以抓起來甩、丟出去**，摔太大力會頭暈轉圈 💫；一直戳牠會生氣 💢。 |
| 🍽️ 廚房 | 把食物拖到牠身上，會一口一口咬。給牠最愛的食物（🐟小紫貓、🥕粉紅兔、🧀嚕嚕鼠、🧊胖企鵝）會特別開心並得到 ⭐。 |
| 🛁 浴室 | 髒了身上會有髒點，用手指搓出泡泡、搓掉髒點，再按 🚿 沖水，牠會甩乾變香噴噴。 |
| 🛏️ 臥室 | 按 🌙 關燈睡覺：畫面變暗、星星、💤、音樂盒搖籃曲，精神會慢慢補滿。 |
| 👗 衣櫥 | 用 ⭐ 換帽子、皇冠、眼鏡、墨鏡…戴上後會跟著角色一起動。 |
| 🎮 小遊戲 | 🧺 接食物、🫧 戳泡泡、🃏 翻牌配對、🌳 躲貓貓、🍽️ 誰愛吃什麼。玩完可以得到 ⭐。 |
| 📖 收集冊 | 4 隻 × 6 種姿勢＝24 張貼紙，看過的姿勢就會解鎖，集滿有獎勵動畫。 |

上方 4 個數值：🍗 飽足、😊 心情、⚡ 精神、🛁 乾淨，會隨時間慢慢下降（最低不會低於 15，不會讓小朋友難過）。數值低時角色會自己說「肚子餓了」「好想睡」，下面的房間按鈕也會閃紅點提醒。

### 給家長
- **返回鍵在遊戲中沒有作用**，小朋友不會不小心跳出。
- 首頁右上角 🔒 **按住 2 秒**進入「家長專區」：音效開關、清除進度、離開 App、螢幕固定教學。
- 想完全鎖住（連回桌面手勢也擋），請用 Android 內建的「螢幕固定」：到設定搜尋「固定」開啟，再到最近使用的 App 畫面固定萌寵樂園。

---

## 怎麼換角色圖片

圖片放在 `art/poses/`，檔名規則是 `<角色前綴>_<姿勢>.png`（640×640 去背 PNG），例如：

```
art/poses/violet_kitten_stand.png
art/poses/violet_kitten_heart.png
```

1. 用新圖覆蓋同名檔案（建議正方形、透明背景、角色站在下方）。
2. 在電腦執行 `python3 tools/import_poses.py`（需要 `pip install pillow`），會自動轉成 App 用的 webp 放進 `app/src/main/assets/animals/<角色>/`。
3. Commit 並推上 GitHub，GitHub Actions 會自動打包新的 APK 到 Releases。

> 不會用電腦跑 Python 也沒關係：直接把轉好的 `.webp` 放進 `app/src/main/assets/animals/<角色>/`（檔名＝姿勢名稱，例如 `heart.webp`）也可以。

互動頁背景是 `app/src/main/assets/animals/<角色>/main.webp`（場景大圖），換掉即可；刪掉的話會用素色背景。

## 怎麼加新角色

以「小熊」為例：

1. 準備 6 張去背 PNG 放進 `art/poses/`：`brown_bear_stand.png`、`brown_bear_sit.png`、`brown_bear_wave.png`、`brown_bear_jump.png`、`brown_bear_sleep.png`、`brown_bear_honey.png`。（可選）場景大圖 `art/brown-bear.webp`。
2. 打開 `tools/import_poses.py`，在 `ANIMALS` 加一行：`"bear": ("brown_bear", "brown-bear.webp"),`，然後執行它。
3. 新增 `app/src/main/assets/animals/bear/animal.json`：

```json
{
  "name": "小熊熊",
  "order": 5,
  "food": "honey",
  "color": "#FFCC80",
  "voice": "voice_penguin",
  "poses": ["stand", "sit", "wave", "jump", "sleep", "honey"],
  "poseNames": ["站好好", "坐坐", "揮揮手", "跳跳", "睡覺覺", "抱蜂蜜"]
}
```

欄位說明：

| 欄位 | 說明 |
|---|---|
| `name` | 顯示名稱 |
| `order` | 排序（越小越前面） |
| `food` | 喜歡吃的食物：`carrot` `fish` `cheese` `ice` `apple` `banana` `honey` `bamboo` `milk` `bone` `corn` `strawberry` |
| `color` | 卡片顏色 |
| `voice` | 叫聲：`voice_kitten` `voice_rabbit` `voice_mouse` `voice_penguin`（可共用） |
| `poses` | 姿勢檔名清單（對應 `<姿勢>.webp`）。`stand`、`sit`、`sleep` 有特別用途；其他都會在互動頁被隨機點到。沒有 `jump` 的角色會用 stand 圖做跳起來的動畫。 |
| `poseNames` | 收集冊顯示的姿勢名稱 |

4. 推上 GitHub，自動打包。**程式完全不用改**，首頁、餵食、收集冊會自動多出這隻角色。

## 音效
全部由 `tools/make_sounds.py` 程式合成（啵、彈跳、閃閃、好吃、搖頭、害羞、解鎖、號角、各角色叫聲、打呼），搖籃曲旋律是布拉姆斯《搖籃曲》（1868，公有領域），沒有任何版權素材。

## 開發
- Kotlin + Jetpack Compose，minSdk 24（Android 7.0 以上）。
- 套件名稱 `tw.local.cutepets`。
- 推到 `main` 會由 GitHub Actions 自動打包並發佈到 Releases。簽章使用 repo Secrets：`SIGNING_KEYSTORE_B64`、`SIGNING_STORE_PASSWORD`、`SIGNING_KEY_ALIAS`、`SIGNING_KEY_PASSWORD`。

## 授權
GPLv3。角色圖片由專案作者提供。

---

## ☕ 支持開發・回報問題

本 App 永久免費、不鎖功能。大部分改進來自網友回報；覺得好用的話，歡迎請開發者喝杯咖啡，讓工具繼續更新。

- ☕ [支持開發](https://steve19860004.github.io/timeline-macrodroid-guide/support.html?app=cutepets)
- 🐞 [回報 bug](https://github.com/steve19860004/cute-pets/issues/new?template=bug.yml)
- 💡 [提功能建議](https://github.com/steve19860004/cute-pets/issues/new?template=feature.yml)
