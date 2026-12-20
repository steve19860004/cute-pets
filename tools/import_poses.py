#!/usr/bin/env python3
"""萌寵樂園：把 art/poses/ 裡切好的去背 PNG（檔名 <前綴>_<姿勢>.png）轉成 App 用的 webp。

用法（在專案根目錄執行）：python3 tools/import_poses.py
需要：pip install pillow

加新角色：
  1. 把 6 張去背 PNG 放進 art/poses/，檔名例如 brown_bear_stand.png、brown_bear_honey.png
  2. （可選）把場景大圖放進 art/，例如 art/brown-bear.webp，當互動頁背景
  3. 在下面 ANIMALS 加一行：角色資料夾名稱: (PNG 前綴, 場景大圖檔名或 None)
  4. 重跑本腳本
  5. 在 app/src/main/assets/animals/<角色>/ 新增 animal.json（照其他角色抄，改名字、食物、poses 清單）
"""
import os

from PIL import Image

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
POSES = os.path.join(ROOT, "art", "poses")
ART = os.path.join(ROOT, "art")
OUT = os.path.join(ROOT, "app", "src", "main", "assets", "animals")

ANIMALS = {
    "kitten": ("violet_kitten", "violet-kitten.webp"),
    "rabbit": ("pink_rabbit", "pink-rabbits.webp"),
    "mouse": ("momo_mouse", "momo-mouse.webp"),
    "penguin": ("cozy_pengu", "cozy-pengu.webp"),
}


def main():
    for aid, (prefix, scene) in ANIMALS.items():
        d = os.path.join(OUT, aid)
        os.makedirs(d, exist_ok=True)
        n = 0
        for f in sorted(os.listdir(POSES)):
            if f.startswith(prefix + "_") and f.lower().endswith(".png"):
                role = f[len(prefix) + 1:-4]
                im = Image.open(os.path.join(POSES, f)).convert("RGBA")
                im.save(os.path.join(d, role + ".webp"), "WEBP", quality=90, method=6)
                n += 1
        if scene and os.path.exists(os.path.join(ART, scene)):
            m = Image.open(os.path.join(ART, scene)).convert("RGB")
            m.thumbnail((900, 900), Image.LANCZOS)
            m.save(os.path.join(d, "main.webp"), "WEBP", quality=82, method=6)
        print(aid, n, "張姿勢")


if __name__ == "__main__":
    main()
