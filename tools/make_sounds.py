#!/usr/bin/env python3
"""萌寵樂園：用程式合成所有音效（沒有任何外部音檔，沒有版權問題）。

用法（在專案根目錄執行）：python3 tools/make_sounds.py
輸出到 app/src/main/res/raw/*.wav
搖籃曲旋律為布拉姆斯《搖籃曲》（1868 年，公有領域），音色由本程式合成。
"""
import os
import wave

import numpy as np

SR = 22050
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
OUT = os.path.join(ROOT, "app", "src", "main", "res", "raw")


def t(d):
    return np.arange(int(SR * d)) / SR


def env(n, a=0.005, r=0.08):
    e = np.ones(n)
    na, nr = max(1, int(SR * a)), max(1, int(SR * r))
    e[:na] = np.linspace(0, 1, na)
    if nr < n:
        e[-nr:] *= np.linspace(1, 0, nr)
    return e


def sweep(f0, f1, d, shape="sin"):
    tt = t(d)
    f = np.geomspace(f0, f1, len(tt))
    ph = 2 * np.pi * np.cumsum(f) / SR
    if shape == "tri":
        return 2 / np.pi * np.arcsin(np.sin(ph))
    return np.sin(ph)


def bell(f, d, decay=6.0):
    tt = t(d)
    s = (np.sin(2 * np.pi * f * tt) + 0.35 * np.sin(2 * np.pi * f * 2.0 * tt)
         + 0.15 * np.sin(2 * np.pi * f * 3.01 * tt))
    return s * np.exp(-decay * tt) * env(len(tt), 0.002, 0.02)


def music_box(f, d):
    tt = t(d)
    s = (np.sin(2 * np.pi * f * tt) + 0.4 * np.sin(2 * np.pi * f * 4.0 * tt) * np.exp(-12 * tt)
         + 0.2 * np.sin(2 * np.pi * f * 2.0 * tt))
    return s * np.exp(-3.2 * tt) * env(len(tt), 0.003, 0.05)


def mix(parts, total=None):
    """parts: list of (start_sec, signal)"""
    end = max(int(s * SR) + len(x) for s, x in parts)
    out = np.zeros(max(end, int((total or 0) * SR)))
    for s, x in parts:
        i = int(s * SR)
        out[i:i + len(x)] += x
    return out


def note(n):
    """MIDI note -> Hz"""
    return 440.0 * 2 ** ((n - 69) / 12)


def save(name, x, vol=0.8):
    x = x / (np.max(np.abs(x)) + 1e-9) * vol
    os.makedirs(OUT, exist_ok=True)
    with wave.open(os.path.join(OUT, name + ".wav"), "wb") as w:
        w.setnchannels(1)
        w.setsampwidth(2)
        w.setframerate(SR)
        w.writeframes((x * 32767).astype(np.int16).tobytes())


def main():
    # 啵（點按）
    d = 0.12
    save("pop", sweep(900, 260, d) * env(int(SR * d), 0.002, 0.06))
    # 彈跳
    d = 0.35
    x = sweep(180, 700, d, "tri") * (1 + 0.3 * np.sin(2 * np.pi * 18 * t(d)))
    save("boing", x * env(len(x), 0.005, 0.15), 0.6)
    # 愛心閃閃
    save("sparkle", mix([(i * 0.06, bell(note(n), 0.5, 7)) for i, n in enumerate([84, 88, 91, 96])]), 0.6)
    # 吃對了（好吃！）
    save("yum", mix([(i * 0.09, bell(note(n), 0.45, 5)) for i, n in enumerate([72, 76, 79, 84])]))
    # 吃錯了（嗯嗯～）
    parts = []
    for i, (f0, f1) in enumerate([(330, 280), (300, 240)]):
        dd = 0.22
        s = sweep(f0, f1, dd, "tri") * (1 + 0.25 * np.sin(2 * np.pi * 7 * t(dd)))
        parts.append((i * 0.26, s * env(len(s), 0.02, 0.08)))
    save("nope", mix(parts), 0.55)
    # 害羞（點太多下）
    parts = [(i * 0.07, sweep(note(n), note(n) * 1.08, 0.08) * env(int(SR * 0.08), 0.004, 0.04))
             for i, n in enumerate([79, 83, 79, 83, 86])]
    save("shy", mix(parts), 0.5)
    # 解鎖貼紙
    save("unlock", mix([(0, bell(note(88), 0.7, 4)), (0.1, bell(note(95), 0.8, 4))]), 0.7)
    # 集滿獎勵（小號角 + 鈴聲）
    seq = [(0.0, 72, 0.14), (0.15, 76, 0.14), (0.30, 79, 0.14), (0.45, 84, 0.5)]
    parts = []
    for s0, n, dd in seq:
        tt = t(dd)
        f = note(n)
        tone = sum(np.sin(2 * np.pi * f * k * tt) / k for k in range(1, 6))
        parts.append((s0, tone * env(len(tt), 0.01, 0.06)))
        parts.append((s0, bell(note(n + 12), dd + 0.4, 4) * 0.5))
    save("fanfare", mix(parts))
    # 連擊星星
    save("combo", mix([(i * 0.05, bell(note(n), 0.35, 8)) for i, n in enumerate([91, 95, 98, 103])]), 0.6)
    # 角色叫聲
    d = 0.45  # 小貓：喵～
    x = sweep(500, 900, d * 0.4)
    x = np.concatenate([x, sweep(900, 450, d * 0.6)])
    x = x * (1 + 0.5 * np.sin(2 * np.pi * 5 * t(len(x) / SR)))
    save("voice_kitten", x * env(len(x), 0.03, 0.15), 0.5)
    parts = [(i * 0.11, sweep(2400, 3200, 0.07) * env(int(SR * 0.07), 0.005, 0.03)) for i in range(3)]
    save("voice_mouse", mix(parts), 0.45)  # 小老鼠：吱吱吱
    parts = [(i * 0.13, sweep(1100, 1500, 0.09, "tri") * env(int(SR * 0.09), 0.005, 0.04)) for i in range(2)]
    save("voice_rabbit", mix(parts), 0.45)  # 小兔：噗噗
    d = 0.3  # 企鵝：嘎嘎
    parts = []
    for i in range(2):
        tt = t(d)
        sq = np.sign(np.sin(2 * np.pi * 330 * tt)) * 0.5 + np.sin(2 * np.pi * 660 * tt) * 0.3
        parts.append((i * 0.33, sq * env(len(tt), 0.01, 0.1) * (1 + 0.3 * np.sin(2 * np.pi * 25 * tt))))
    save("voice_penguin", mix(parts), 0.35)
    # 打呼
    d = 1.6
    tt = t(d)
    noise = np.random.default_rng(1).normal(0, 1, len(tt))
    k = np.ones(60) / 60
    noise = np.convolve(noise, k, "same")
    snore = noise * (0.5 + 0.5 * np.sin(np.pi * tt / d)) ** 2 + 0.3 * np.sin(2 * np.pi * 90 * tt) * np.sin(np.pi * tt / d) ** 2
    save("snore", snore * env(len(tt), 0.2, 0.4), 0.35)
    # 搖籃曲（布拉姆斯，公有領域）— 音樂盒，約 3/4 拍
    q = 0.42  # 四分音符秒數
    # (MIDI, 拍數)
    melody = [
        (64, 0.5), (64, 0.5), (67, 1.5), (64, 0.5), (64, 1), (67, 2),
        (64, 0.5), (67, 0.5), (72, 1), (71, 1.5), (69, 0.5), (69, 1), (67, 2),
        (62, 0.5), (64, 0.5), (65, 1), (62, 1), (62, 0.5), (64, 0.5), (65, 2),
        (62, 0.5), (65, 0.5), (71, 0.5), (69, 0.5), (67, 1), (71, 1), (72, 2),
        (60, 0.5), (60, 0.5), (72, 2), (69, 0.5), (65, 0.5), (67, 2),
        (64, 0.5), (60, 0.5), (65, 1), (67, 1), (69, 1), (67, 2),
        (60, 0.5), (60, 0.5), (72, 2), (69, 0.5), (65, 0.5), (67, 2),
        (64, 0.5), (60, 0.5), (65, 1), (64, 1), (62, 1), (60, 3),
    ]
    parts, pos = [], 0.0
    bass = {0: 48, 1: 43}
    for i, (n, b) in enumerate(melody):
        parts.append((pos, music_box(note(n + 12), max(b * q, 0.25) + 1.0)))
        pos += b * q
    # 簡單低音每小節一下
    bar = 3 * q
    for j in range(int(pos / bar) + 1):
        parts.append((j * bar + q, music_box(note(bass[j % 2] + 12), 1.4) * 0.35))
    song = mix(parts, pos + 1.5)
    save("lullaby", song, 0.6)
    print("ok", sorted(os.listdir(OUT)))


if __name__ == "__main__":
    main()
