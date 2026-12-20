# 🐾 萌寵樂園（cute-pets）

給 3–6 歲小朋友玩的可愛動物 Android 遊戲。**完全離線、沒有網路權限、沒有廣告、不收集資料。**

📥 **下載最新版 APK**：<https://github.com/steve19860004/cute-pets/releases/latest/download/CutePets.apk>

---

## 怎麼安裝

1. 用手機打開上面的下載連結，下載 `CutePets.apk`。
2. 點下載好的檔案 → 如果跳出「不允許安裝未知來源」，按「設定」→ 允許這個瀏覽器（或檔案管理）安裝 → 返回再點一次安裝。
   - **vivo / iQOO**：可能會要求登入 vivo 帳號或跳出「安全掃描」，按「繼續安裝」即可。
   - **小米 / HyperOS**：可能顯示「未經安全檢測」，按「繼續安裝」；如果要求開啟「純淨模式」以外的選項，選「繼續安裝」。
3. 安裝完桌面會出現「萌寵樂園」。

> 不需要任何權限，也不用連網路。

## 怎麼玩

| 畫面 | 玩法 |
|---|---|
| 🏠 首頁 | 4 位好朋友（小紫貓、粉紅兔、嚕嚕鼠、胖企鵝）會輕輕晃動。點一隻，牠會跳一下、叫一聲，然後進入互動頁。 |
| 💖 互動頁 | 點角色會隨機換姿勢（揮手、跳跳、抱愛心／蘿蔔／提燈）並冒出愛心。**連點太多下牠會害羞 😳**；放著不動一下下，牠會自己坐下來。下方小頭像可以直接換朋友。 |
| 🍽️ 餵食遊戲 | 把下面的食物**拖**到喜歡吃的朋友身上：🥕→粉紅兔、🧀→嚕嚕鼠、🐟→小紫貓、🧊→胖企鵝。吃對了加 ⭐ 並開心跳起來；吃錯了會搖頭。連續答對 3 次有彩帶，同一個食物錯 2 次，正確的朋友會發光提示。 |
| 🌙 睡覺模式 | 在互動頁按月亮：畫面變暗、出現星星和 💤、播放音樂盒搖籃曲。按 ☀️ 起床。 |
| 📖 收集冊 | 每隻 6 種姿勢，共 24 張貼紙。看過的姿勢會自動解鎖；點灰色的 ？ 會提示怎麼收集。集滿一隻有小慶祝，24 張全部集滿有大獎勵動畫。 |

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
