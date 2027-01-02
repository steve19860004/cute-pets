# 萌寵樂園 4.3.0
正式版 tw.local.cutepets，版號 20。開發版 tw.local.cutepets.studio 與正式版並存，兩者存檔分開。進入客廳或衣櫥，點右上「特寫」可切換鏡頭，左右滑動轉身。輕摸臉頰、搔肚子、點腳掌，各有不同反應。網頁版用 Chrome 開啟，與 Android 存檔分開。星星、養成存檔和音效由原生端提供。經典房間和 3D 衣櫥分開。
## 4.3.0 毛流與每日探險
使用 Blender 4.3.2 執行 art/growth.py，從四個原始模型調整 12 份毛流、尖端半徑、虹膜與眼部動作。手機端以 growth.json 的長度、彎度與眼睛比例驅動共用的毛髮及眼部著色器。除了調整呼吸和步幅，寵物還會在靠近目標時低頭。保留舊版自動解析度及毛髮密度調節。
在戶外開啟冒險簿。森林跟隨螢光，公園播種取水澆花，海灘引導海龜回海。每條每日首次給三顆星，重玩無星星。未完成任務會在回家後重新開始。點寵物可回頭撒嬌。
執行 node routes-test.cjs 驗證三條任務與重玩，再用 node outdoor-bench.cjs 記錄 Chrome 的幀率、95 百分位幀間隔和畫布寬度。裝置渲染能力依硬體而異。
## 4.2.0 成長骨架與自由探索
生活 → 戶外探索。左下搖桿、點地或點地圖可移動，拖曳旋轉視角，右上方目標可帶路。木頭需要跳過或繞行。鍵盤可用 WASD、方向鍵、Shift、空白和 E。親密度解鎖快速入口，步行跨區不設限。
各區採集三件物品可獲得通關星星和獎章。救援小鳥後走到同一區鳥巢，第一次送回可得 3 顆星。三地集章後在公園北方開寶箱，首次得 5 顆星。救援和寶箱紀錄全家共用。離開地圖會重置這一趟尚未完成的採集。
以 Blender 4.3.2 在已有 art/*.blend 的工作區執行 blender -b --python-exit-code 1 -P art/growth.py，產生 art/stages 內 12 份獨立模型與 art/growth.json。使用 art/check_growth.py 逐檔核對骨架和主體網格。原始四份模型可由 art/build.py 重建，請在獨立工作區重建以免改動已烘焙的 GLB。手機端由 game.js 內的骨架資料建立獨立 Bone 層級，套用各部位的形體參數，重用同物種的毛髮、材質與幾何資料。執行 node build.cjs 後用 node world-test.cjs 和 node life-test.cjs 驗證。
## 3.9.1 修正
在 Android WebView 首次排版時，100vh 可能是零。讓 WebView 填滿 Compose 容器，載入、返回與尺寸改變時從 innerHeight 同步高度。執行 node viewport-test.cjs 測試零高度與視窗調整。
## 3.9 版
依不同動物分別調整眉骨、鼻翼、吻部、耳廓與面部毛色，修改遊戲中的虹膜著色和動作。客廳的散步、快跑與快走加入起步加速和停步減速。跳躍會依飛行進度調整前後腿伸展，影子在離地時擴散。外觀與步態仍為程式化美術和動畫。
執行 node motion-test.cjs 可在 60 Hz 模擬時間下驗證四種動物的呼吸幅度、位置數值、起跳高度、步進變化與最後位置。此項測試略過繪圖，不能用來衡量手機幀率。
## 3.8 版
幼貓、兔子與老鼠的軀幹、肩膀與大腿現在共用同一張網格。小腿和腳掌仍可獨立轉動。Blender 使用 Hook 和頂點群組實作姿勢，毛絲按根部權重分成 12 級。遊戲的 jointCoat 將每個頂點的骨骼索引和權重存入兩個位元組，毛絲兩端共用同一根部權重。修改 Blender 幾何或關節位置時請同步調整 art/build.py 中的 binding 和 forest.js 中的 weights。art/bake.py 會暫時停用 Hook 以烘焙原始座標。一般 GLB 軟體不會執行遊戲的變形程式，編輯時請使用 .blend 檔。
企鵝的翅膀會跟著胸腔移動。遊戲中加上角膜反光和下眼瞼高光，調整幼貓與老鼠快跑時離地的高度。node detail.cjs 會以固定時間擷取特寫。檢查手機效能時必須在實機測試，逐格影片無法用來量測幀率。
## 3.7 版
在客廳點選「快跑」或企鵝的「快走」，點「正面」可立即停止。點「跳跳」或腳掌會依序屈膝、騰空及落地。點「散步」恢復慢速繞圈。遊戲以程式計算步伐、呼吸和跳躍。Blender 檔預設播放走路，可在動作編輯器選擇名稱結尾為 Jump 的動作，播放第 1 至 31 格。快跑由遊戲即時計算。
四足動物的小腿與跗關節重新拓撲為一體。毛絲採用插值法線，增加護毛與細毛的對比。node sprint.cjs 可逐格輸出跑跳畫面至 ../sprint，固定時間步進的影片僅用來檢查動作。node performance.cjs 另測實際幀率。
## 3.6 版
遊戲用上下眼瞼網格和細紋著色來表現眨眼。Blender 的預覽動畫仍透過眼骨縮放，與遊戲不同。四足動物新增腕部及跗關節輪廓，遊戲以轉彎半徑估算落腳偏移。企鵝改用平滑的抬腳曲線。毛絲使用方向性高光。

重新調整四種動物的頭身比例、眼窩、虹膜、眼瞼、口鼻、毛絲長度和步頻。毛絲的兩個端點以 Int16 儲存，位置由 GPU 還原。每根毛絲的頂點屬性合計為 38 bytes，3.8 版四足軀幹另加 4 bytes，含方向資料，不含貼圖及模型。高、中、低檔分別繪製 86%、44%、17% 的毛絲。
## Blender 與手機
用 Blender 4.3.2 開啟 art 下的 blend，空白鍵播放 4 秒循環。大綱可顯示預設隱藏的骨架、帽子 Hat、眼鏡 Frame、領結 Bow、上衣 Coat。若要渲染配件，同時開啟渲染可見性。在 FurFace 的形狀鍵檢查 CheekLift、Sniff 與 LowerJaw。Groom_ 是可編輯的曲線，遊戲另外在 GPU 套用表情權重讓毛絲跟隨面部。
GLB 內含頂點色、骨架、服裝與表情，另以 extras.groomV1 對應各部位的 bufferView。每根 16 bytes，依序為小端有號 16 位根座標乘 8192，有號 8 位末端偏移乘 1100，開平方後的 8 位 RGB，有號 8 位法線乘 127，最後 1 byte 保留。遊戲讀取相同根部與末端，以線段、即時眼睛著色與動態陰影呈現。Cycles 使用多點曲線和光線追蹤。一般 GLB 檢視器可能不讀取此毛流。請勿只從 Blender 重匯一般 GLB 後覆蓋遊戲檔，會遺失自訂資料。
每隻動物的 extras.furAtlas 指向一張 1536×2048 JPEG，包含頭部四向及身體兩向的 Cycles 毛髮投影。遊戲以模型座標和法線混合投影，動態毛絲、眼球、眨眼和服裝由 WebGL 繪製。光照、毛髮密度及高光與 Cycles 成像有差異。
## 建置和測試
若重做模型，請依序執行以下命令。需要 Blender、支援 OptiX 的顯示卡、Python 及 Pillow。重新產生模型會覆蓋手動編輯。
```
blender -b -P art/build.py
blender -b -P art/bake.py -- kitten rabbit mouse penguin
python art/pack_atlas.py
npm install
npm run build
gradle assembleDebug
```

- 專案根目錄已有完整 Android 資源，直接使用 JDK 17、Gradle 8.11.1、SDK 35、Build Tools 34.0.0 執行 gradle assembleDebug。輸出 app/build/outputs/apk/debug/app-debug.apk。
- blender -b -P art/verify.py 比對 Blender 與 GLB 毛流、形狀鍵和骨架。blender -b -P art/portraits.py -- kitten rabbit mouse penguin 渲染至上一層資料夾。測試設備使用 NVIDIA OptiX。
- blender -b -P art/build.py 從程式重新建立所有模型並覆寫 blend 和 GLB，修改前另存手工編輯的檔案。
- 修改 forest.js 或模型後執行 npm install 和 npm run build。輸出 game.js 和 Forest.html。需要 Chrome，執行 npm test、node pets-test.cjs、node quality-test.cjs 和 node performance.cjs。showcase.cjs 可將 24 fps 預覽畫格輸出至 ../frames。node stride.cjs 會將步態畫格輸出至 ../stride。
- 以桌面 Chrome 模擬 Android 事件。RTX 4060、390×780 CSS 像素、2 倍像素比的四隻動物全身、特寫、換裝各約 60 fps。低幀率會自動降低畫素密度和毛流量，最低檔關閉動態陰影。未實測 Android 手機幀率、記憶體、發熱與存檔。需要支援 WebGL 的 WebView。角度極端時毛絲與配件可能交疊。

## 4.0.0 心願與記腳印

小屋左上方可以查看心願及切換皇冠。每隻寵物可獨立完成三個心願。小遊戲選單會標記已通關的遊戲。記腳印依序挑戰 2、3、4 步，失誤可重看，全部完成後發一次通關獎勵。
使用 node trail-test.cjs 驗證任務、重載、錯誤重播、三關與獎章。Android 使用 progress 的 eq_trail_v1，網頁版用 petTrail1，各自保存。

## 4.1.0 生活手帳

在 3D 小屋上方按生活。每隻寵物的成長階段門檻是 12、45，親密度達 5 和 15 可解鎖公園與海灘。完成一趟探索得兩星，各地首次額外兩星。每日三項任務共用，每天可領一次五星。五件家具共用，可自由收放。家長重置會清除 eq_life_v1。
執行 node life-test.cjs 測試跨日、成長、購買和探索，另以 Android 測試原生星星餘額。
