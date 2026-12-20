#!/usr/bin/env python3
"""萌寵樂園：把姿勢表（2 列 × 3 欄）切成 6 張透明背景圖，並把主圖縮小放進 assets。

用法（在專案根目錄執行）：
    python3 tools/split_poses.py

新增角色：
    1. 把 <id>.webp（主圖）和 <id>-poses.webp（姿勢表，2 列 3 欄、白底）放進 art/
    2. 在下面 ANIMALS 加一行
    3. 重跑本腳本，再到 app/src/main/assets/animals/<id>/animal.json 設定名字、食物等
需要：pip install opencv-python pillow numpy
"""
import os
import sys

import cv2
import numpy as np
from PIL import Image

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
ART = os.path.join(ROOT, "art")
OUT = os.path.join(ROOT, "app", "src", "main", "assets", "animals")

# id: (姿勢表檔名, 主圖檔名)
ANIMALS = {
    "kitten": ("violet-kitten-poses.webp", "violet-kitten.webp"),
    "rabbit": ("pink-rabbit-poses.webp", "pink-rabbits.webp"),
    "mouse": ("momo-mouse-poses.webp", "momo-mouse.webp"),
    "penguin": ("cozy-pengu-poses.webp", "cozy-pengu.webp"),
}

CANVAS = 640          # 輸出每張姿勢圖的邊長（正方形，角色置底置中）
BRIGHT_MIN = 196       # 最暗的色版要多亮才算背景／陰影
GRAY_TOL = 12          # 彩度（最大減最小色版）要多低才算背景／陰影


def cut_out(cell_rgb):
    """把跟四周連通、又白又灰（低彩度高亮度）的背景和淡陰影變透明，只留最大的角色本體。"""
    c = cell_rgb.astype(np.int16)
    mx, mn = c.max(2), c.min(2)
    bg_like = ((mn >= BRIGHT_MIN) & ((mx - mn) <= GRAY_TOL)).astype(np.uint8)
    pad = 1
    bgp = cv2.copyMakeBorder(bg_like, pad, pad, pad, pad, cv2.BORDER_CONSTANT, value=1)
    n, lab = cv2.connectedComponents(bgp, connectivity=4)
    border = np.unique(np.concatenate([lab[0], lab[-1], lab[:, 0], lab[:, -1]]))
    bg = np.isin(lab, border[border > 0])[pad:-pad, pad:-pad] & (bg_like > 0)
    alpha = np.where(bg, 0, 255).astype(np.uint8)
    alpha = cv2.morphologyEx(alpha, cv2.MORPH_OPEN, np.ones((5, 5), np.uint8))
    n, lab, stats, _ = cv2.connectedComponentsWithStats(alpha, 8)
    if n > 1:
        big = 1 + int(np.argmax(stats[1:, cv2.CC_STAT_AREA]))
        alpha = np.where(lab == big, 255, 0).astype(np.uint8)
        # 填補角色內部的洞（例如白肚子、白胸毛）
        inv = cv2.bitwise_not(alpha)
        n2, lab2 = cv2.connectedComponents(inv, connectivity=4)
        edge = np.unique(np.concatenate([lab2[0], lab2[-1], lab2[:, 0], lab2[:, -1]]))
        holes = ~np.isin(lab2, edge) & (inv > 0)
        alpha[holes] = 255
    alpha = cv2.erode(alpha, np.ones((3, 3), np.uint8), 1)
    alpha = cv2.GaussianBlur(alpha, (5, 5), 0)
    return alpha


def place(rgb, alpha):
    ys, xs = np.where(alpha > 10)
    y0, y1, x0, x1 = ys.min(), ys.max() + 1, xs.min(), xs.max() + 1
    rgba = np.dstack([rgb, alpha])[y0:y1, x0:x1]
    im = Image.fromarray(rgba, "RGBA")
    inner = int(CANVAS * 0.94)
    s = min(inner / im.width, inner / im.height)
    im = im.resize((max(1, int(im.width * s)), max(1, int(im.height * s))), Image.LANCZOS)
    canvas = Image.new("RGBA", (CANVAS, CANVAS), (0, 0, 0, 0))
    canvas.paste(im, ((CANVAS - im.width) // 2, CANVAS - im.height - int(CANVAS * 0.02)), im)
    return canvas


def main():
    for aid, (sheet, main_img) in ANIMALS.items():
        d = os.path.join(OUT, aid)
        os.makedirs(d, exist_ok=True)
        src = cv2.cvtColor(cv2.imread(os.path.join(ART, sheet), cv2.IMREAD_COLOR), cv2.COLOR_BGR2RGB)
        H, W = src.shape[:2]
        k = 1
        for r in range(2):
            for c in range(3):
                cell = np.ascontiguousarray(src[r * H // 2:(r + 1) * H // 2, c * W // 3:(c + 1) * W // 3])
                a = cut_out(cell)
                place(cell, a).save(os.path.join(d, f"pose_{k}.webp"), "WEBP", quality=88, method=6)
                k += 1
        m = Image.open(os.path.join(ART, main_img)).convert("RGB")
        m.thumbnail((900, 900), Image.LANCZOS)
        m.save(os.path.join(d, "main.webp"), "WEBP", quality=82, method=6)
        print("ok", aid)


if __name__ == "__main__":
    sys.exit(main())
