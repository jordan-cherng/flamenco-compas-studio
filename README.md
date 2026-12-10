# Flamenco Compás Studio

互動式佛朗明哥節奏鐘面（Reloj Flamenco）與專業練習節拍器網頁，使用純前端 HTML / CSS / Web Audio API 打造，免安裝任何相依套件即可運行。

## 線上預覽 (GitHub Pages)

**[https://jordan-cherng.github.io/flamenco-compas-studio/](https://jordan-cherng.github.io/flamenco-compas-studio/)**

## 功能特色

- **11 種經典佛朗明哥曲式（Palos）與多組節奏型態（Variaciones）**
  - **12 拍循環**：Soleá、Bulerías（含赫雷斯現代切分與傳統重音）、Alegrías、Soleá por Bulerías、Seguiriya（8-10-12-3-6 五拍骨架）、Guajiras（3/4 + 6/8 複合律動）
  - **4 拍二元系統**：Tangos、Tientos、Rumba Flamenca（經典 `3+3+2` Tresillo）
  - **3 拍三元系統**：Fandangos de Huelva、Sevillanas（春會經典 `1 - 2& - 3` 擊掌）
- **雙視角節奏視覺化與自訂拍點**
  - **Reloj Flamenco 節奏鐘面**：第 12 拍固定於 12 點鐘方向，標示曲式實際起拍位置與重音幾何多邊形。
  - **線性節拍軌道**：依各曲式實際起拍順序由左至右排列。
  - 點擊任意拍點即可循環切換：`基本拍 → 重音拍 → 核心強拍 → 靜音留白`。
- **Web Audio API 擬真音色合成**
  - 內建 5 種音色配置：**合奏（木箱鼓 + 擊掌）**、**清脆響掌（Palmas Secas）**、**溫暖悶掌（Palmas Sordas）**、**木箱鼓（Cajón Flamenco）**、**經典木魚節拍器**。
  - 支援 **反拍擊掌（Palmas a Contratiempo）** 與 **核心強拍提示音（Campana de Cierre）**。
- **速度控制與進階練習器**
  - `40 – 280 BPM` 滑桿、微調按鈕（`±1 / ±5 / ±10`）與 **點擊測速（Tap Tempo）**。
  - **漸進加速練習（Subida Progresiva）**：每 N 個循環自動提升指定 BPM 直至目標上限。
  - **內心節拍測驗**：每 4 個循環自動靜音 1 個循環，檢驗留白時是否穩住 Compás。

## 鍵盤快捷鍵

| 按鍵 | 功能 |
| --- | --- |
| `Space` | 開始播放 / 停止 |
| `T` | 點擊測速 (Tap Tempo) |
| `↑` / `↓` | 調整速度 `±1 BPM`（搭配 `Shift` 為 `±5 BPM`） |
| `R` | 重置目前曲式的預設拍點 |
