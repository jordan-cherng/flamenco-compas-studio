/**
 * Flamenco Compás Studio — Application Logic & Web Audio Percussion Synthesizer
 */

function make12ClockSteps(startBeat, levelMap, subLabelMap = {}) {
  const steps = [];
  for (let i = 0; i < 12; i++) {
    const beatNum = ((startBeat - 1 + i) % 12) + 1;
    const clockSlot = beatNum % 12;
    steps.push({
      label: String(beatNum),
      subLabel: subLabelMap[beatNum] || '',
      clockSlot,
      isSub: false,
      level: levelMap[beatNum] ?? 1
    });
  }
  return steps;
}

function makeBinary8Steps(levels) {
  const labels = ['1', '&', '2', '&', '3', '&', '4', '&'];
  return labels.map((lbl, idx) => ({
    label: lbl,
    subLabel: '',
    clockSlot: idx,
    isSub: idx % 2 === 1,
    level: levels[idx]
  }));
}

function makeTernary6Steps(levels) {
  const labels = ['1', '&', '2', '&', '3', '&'];
  return labels.map((lbl, idx) => ({
    label: lbl,
    subLabel: '',
    clockSlot: idx,
    isSub: idx % 2 === 1,
    level: levels[idx]
  }));
}

const PALOS = [
  {
    id: 'solea',
    name: 'Soleá',
    zhName: '孤獨調',
    family: '12拍循環',
    badge: '12 拍',
    stepsPerBeat: 1,
    defaultBpm: 82,
    minRecBpm: 68,
    maxRecBpm: 100,
    defaultContratiempo: false,
    startLabel: '第 1 拍起',
    desc: '佛朗明哥深沉吟唱（Cante Jondo）之母。從第 1 拍起算，重音穩健落於 3、6、8、10、12 拍，氣息莊重綿長。',
    variations: [
      {
        name: '傳統標準 (3 - 6 - 8 - 10 - 12)',
        steps: make12ClockSteps(1, { 3: 2, 6: 2, 8: 2, 10: 2, 12: 3 })
      },
      {
        name: '10 拍收尾留白 (Remate 11-12 靜音)',
        steps: make12ClockSteps(1, { 3: 2, 6: 2, 8: 2, 10: 3, 11: 0, 12: 0 })
      },
      {
        name: '極簡骨架 (僅敲擊重音拍)',
        steps: make12ClockSteps(1, { 1: 0, 2: 0, 3: 2, 4: 0, 5: 0, 6: 2, 7: 0, 8: 2, 9: 0, 10: 2, 11: 0, 12: 3 })
      }
    ]
  },
  {
    id: 'bulerias',
    name: 'Bulerías',
    zhName: '喧囂調',
    family: '12拍循環',
    badge: '12 拍',
    stepsPerBeat: 1,
    defaultBpm: 208,
    minRecBpm: 175,
    maxRecBpm: 250,
    defaultContratiempo: false,
    startLabel: '第 12 拍起',
    desc: '最具爆發力與即興互動的慶典曲式（Fiesta）。傳統由鐘面頂端第 12 拍強音起拍，常見赫雷斯（Jerez）切分重音。',
    variations: [
      {
        name: '赫雷斯現代風 (12 - 3 - 7 - 8 - 10)',
        steps: make12ClockSteps(12, { 12: 3, 3: 2, 7: 2, 8: 2, 10: 2 })
      },
      {
        name: '傳統重音 (12 - 3 - 6 - 8 - 10)',
        steps: make12ClockSteps(12, { 12: 3, 3: 2, 6: 2, 8: 2, 10: 2 })
      },
      {
        name: '10 拍收尾留白 (Cierre en 10)',
        steps: make12ClockSteps(12, { 12: 3, 3: 2, 7: 2, 8: 2, 10: 3, 11: 0 })
      },
      {
        name: '6 拍對稱擊掌 (A Dos: 12 - 3 - 6 - 9)',
        steps: make12ClockSteps(12, { 12: 3, 3: 2, 6: 2, 9: 2 })
      }
    ]
  },
  {
    id: 'alegrias',
    name: 'Alegrías',
    zhName: '喜悅調',
    family: '12拍循環',
    badge: '12 拍',
    stepsPerBeat: 1,
    defaultBpm: 138,
    minRecBpm: 118,
    maxRecBpm: 162,
    defaultContratiempo: true,
    startLabel: '第 1 拍起',
    desc: '源自海港加的斯（Cádiz）的明快大調曲式。與 Soleá 共享十二拍重音結構，搭配反拍擊掌更顯輕盈奔放。',
    variations: [
      {
        name: '加的斯標準律動 (3 - 6 - 8 - 10 - 12)',
        steps: make12ClockSteps(1, { 3: 2, 6: 2, 8: 2, 10: 2, 12: 3 })
      },
      {
        name: '舞段收尾 (Llamada 10 拍止)',
        steps: make12ClockSteps(1, { 1: 2, 2: 2, 3: 2, 6: 2, 8: 2, 10: 3, 11: 0, 12: 0 })
      }
    ]
  },
  {
    id: 'solea_por_bulerias',
    name: 'Soleá por Bulerías',
    zhName: '中快板孤獨調',
    family: '12拍循環',
    badge: '12 拍',
    stepsPerBeat: 1,
    defaultBpm: 146,
    minRecBpm: 125,
    maxRecBpm: 168,
    defaultContratiempo: true,
    startLabel: '第 1 拍起',
    desc: '兼具 Soleá 的厚重感與 Bulerías 的推進律動，速度適中且溝槽感（Groove）極強，是練習十二拍掌握度的絕佳曲式。',
    variations: [
      {
        name: '現代切分律動 (3 - 7 - 8 - 10 - 12)',
        steps: make12ClockSteps(1, { 3: 2, 7: 2, 8: 2, 10: 2, 12: 3 })
      },
      {
        name: '經典重音 (3 - 6 - 8 - 10 - 12)',
        steps: make12ClockSteps(1, { 3: 2, 6: 2, 8: 2, 10: 2, 12: 3 })
      }
    ]
  },
  {
    id: 'seguiriya',
    name: 'Seguiriya',
    zhName: '悲歌調',
    family: '12拍循環',
    badge: '5 重音 / 12 細分',
    stepsPerBeat: 1,
    defaultBpm: 124,
    minRecBpm: 100,
    maxRecBpm: 148,
    defaultContratiempo: false,
    startLabel: '鐘面 8 起 (五拍骨架)',
    desc: '最深沉悲愴的曲式。在十二拍鐘面上從 8 起算（8 - 10 - 12 - 3 - 6），形成「短-短-長-長-短」（2+2+3+3+2）的五拍骨架。',
    variations: [
      {
        name: '傳統五拍骨架 (一8 · 二10 · 三12 · 四3 · 五6)',
        steps: make12ClockSteps(
          8,
          { 8: 3, 10: 2, 12: 2, 3: 2, 6: 2 },
          { 8: '一', 10: '二', 12: '三', 3: '四', 6: '五' }
        )
      },
      {
        name: '純五重音留白 (僅敲擊 5 主拍)',
        steps: make12ClockSteps(
          8,
          { 8: 3, 9: 0, 10: 2, 11: 0, 12: 2, 1: 0, 2: 0, 3: 2, 4: 0, 5: 0, 6: 2, 7: 0 },
          { 8: '一', 10: '二', 12: '三', 3: '四', 6: '五' }
        )
      }
    ]
  },
  {
    id: 'guajiras',
    name: 'Guajiras',
    zhName: '古巴風情調',
    family: '12拍循環',
    badge: '3/4 + 6/8',
    stepsPerBeat: 1,
    defaultBpm: 154,
    minRecBpm: 132,
    maxRecBpm: 176,
    defaultContratiempo: false,
    startLabel: '第 12 拍起',
    desc: '往返殖民時期古巴與西班牙的曲式（Cantes de Ida y Vuelta），以前半 3/4（12-2-4）與後半 6/8（6-9）交錯的複合律動聞名。',
    variations: [
      {
        name: '傳統鐘面起拍 (12 - 2 - 4 | 6 - 9)',
        steps: make12ClockSteps(12, { 12: 3, 2: 2, 4: 2, 6: 2, 9: 2 })
      },
      {
        name: '6/8 + 3/4 先行數法 (1 - 4 | 7 - 9 - 11)',
        steps: make12ClockSteps(1, { 1: 3, 4: 2, 7: 2, 9: 2, 11: 2 })
      }
    ]
  },
  {
    id: 'tangos',
    name: 'Tangos',
    zhName: '佛朗明哥探戈',
    family: '4拍二元',
    badge: '4/4 拍',
    stepsPerBeat: 2,
    defaultBpm: 124,
    minRecBpm: 108,
    maxRecBpm: 152,
    defaultContratiempo: false,
    startLabel: '4 拍 (含反拍細分)',
    desc: '極具感染力的四拍二元曲式。重音常強調第 2、3、4 拍並搭配第 2 拍後半的反拍掌聲，第 1 拍則作為低音鼓錨點或留白。',
    variations: [
      {
        name: '經典擊掌與木箱鼓 (1 錨點 · 2& 切分)',
        steps: makeBinary8Steps([3, 0, 2, 2, 2, 0, 2, 0])
      },
      {
        name: '傳統第 1 拍留白 ((1) - 2 - 3 - 4)',
        steps: makeBinary8Steps([0, 1, 2, 1, 2, 0, 3, 0])
      },
      {
        name: '穩健四正拍基礎 (1 - 2 - 3 - 4)',
        steps: makeBinary8Steps([3, 1, 2, 1, 2, 1, 2, 1])
      }
    ]
  },
  {
    id: 'tientos',
    name: 'Tientos',
    zhName: '慢板探戈',
    family: '4拍二元',
    badge: '4/4 拍',
    stepsPerBeat: 2,
    defaultBpm: 82,
    minRecBpm: 68,
    maxRecBpm: 96,
    defaultContratiempo: false,
    startLabel: '4 拍慢板',
    desc: '與 Tangos 同源但莊重深沉的慢板四拍曲式，富有戲劇張力與優雅的切分呼吸空間，常在尾段加速轉入 Tangos。',
    variations: [
      {
        name: '經典切分慢板 (1 - 2& - 3 - 4)',
        steps: makeBinary8Steps([3, 1, 2, 2, 2, 1, 2, 0])
      },
      {
        name: '第 1 拍留白呼吸 ((1) - & - 2 - 3 - 4)',
        steps: makeBinary8Steps([0, 2, 2, 1, 2, 0, 3, 0])
      }
    ]
  },
  {
    id: 'rumba',
    name: 'Rumba Flamenca',
    zhName: '佛朗明哥倫巴',
    family: '4拍二元',
    badge: '4/4 (3+3+2)',
    stepsPerBeat: 2,
    defaultBpm: 132,
    minRecBpm: 112,
    maxRecBpm: 162,
    defaultContratiempo: false,
    startLabel: '4 拍 Tresillo',
    desc: '熱情奔放的吉普賽倫巴（如 Gipsy Kings 風格），核心為八分音符「3 + 3 + 2」（第 1 拍、第 2 拍反拍、第 4 拍）重音律動。',
    variations: [
      {
        name: '經典 3+3+2 倫巴重音 (1 · 2& · 4)',
        steps: makeBinary8Steps([3, 1, 1, 2, 1, 1, 2, 1])
      },
      {
        name: '派對雙反拍推進 (含反拍強擊掌)',
        steps: makeBinary8Steps([3, 1, 0, 2, 1, 2, 2, 1])
      }
    ]
  },
  {
    id: 'fandangos',
    name: 'Fandangos de Huelva',
    zhName: '韋爾瓦方丹戈',
    family: '3拍三元',
    badge: '3/4 拍',
    stepsPerBeat: 2,
    defaultBpm: 136,
    minRecBpm: 116,
    maxRecBpm: 160,
    defaultContratiempo: false,
    startLabel: '3 拍三元律動',
    desc: '安達魯西亞韋爾瓦省代表性的三拍子曲式，重音鮮明落在第 1 拍，常結合第 2 拍反拍與第 3 拍形成靈動推進感。',
    variations: [
      {
        name: '韋爾瓦傳統擊掌 (1 - 2 - 2& - 3)',
        steps: makeTernary6Steps([3, 0, 2, 1, 2, 0])
      },
      {
        name: '反拍切分型 (1 - 2& - 3)',
        steps: makeTernary6Steps([3, 0, 0, 2, 2, 0])
      },
      {
        name: '基礎三拍 (1 - 2 - 3)',
        steps: makeTernary6Steps([3, 1, 2, 1, 2, 1])
      }
    ]
  },
  {
    id: 'sevillanas',
    name: 'Sevillanas',
    zhName: '塞維亞納斯舞曲',
    family: '3拍三元',
    badge: '3/4 拍',
    stepsPerBeat: 2,
    defaultBpm: 132,
    minRecBpm: 115,
    maxRecBpm: 152,
    defaultContratiempo: false,
    startLabel: '3 拍春會舞曲',
    desc: '塞維亞春會（Feria de Abril）必跳的雙人民俗佛朗明哥舞曲。招牌擊掌為「1 — 2反拍 — 3」（PAM · pa-PAM）。',
    variations: [
      {
        name: '經典春會擊掌 (1 · 2& · 3)',
        steps: makeTernary6Steps([3, 0, 0, 2, 2, 0])
      },
      {
        name: '飽滿伴奏律動 (含正拍輕墊音)',
        steps: makeTernary6Steps([3, 0, 1, 2, 2, 1])
      }
    ]
  }
];

const FAMILIES = ['全部曲式', '12拍循環', '4拍二元', '3拍三元'];

class FlamencoAudioEngine {
  constructor() {
    this.ctx = null;
    this.noiseBuffer = null;
    this.unlockBuffer = null;
    this.masterGain = null;
    this.compressor = null;
    this.keepAliveAudio = null;
    this.keepAliveUrl = null;
    this.isUnlocked = false;
    this._keepAliveWanted = false;
    this._idlePauseTimer = null;
    this._lastKnownCtxTime = -1;
    this._lastVerifiedRunningAt = 0;
    this.volume = 0.9;
    this.kit = 'conjunto';
    this.contratiempo = false;
    this.bellCue = true;
  }

  _buildSilentWavData() {
    // 4.0s 8kHz 16-bit mono PCM WAV with +/-1 LSB (-90 dBFS) signal.
    // Keeps iOS WKWebView (iPhone Chrome) & Safari in AVAudioSessionCategoryPlayback
    // so Web Audio is never muted by the iPhone hardware Silent Switch.
    const sampleRate = 8000;
    const numSamples = sampleRate * 4;
    const dataSize = numSamples * 2;
    const buffer = new ArrayBuffer(44 + dataSize);
    const view = new DataView(buffer);
    const writeStr = (offset, str) => {
      for (let i = 0; i < str.length; i++) {
        view.setUint8(offset + i, str.charCodeAt(i));
      }
    };

    writeStr(0, 'RIFF');
    view.setUint32(4, 36 + dataSize, true);
    writeStr(8, 'WAVE');
    writeStr(12, 'fmt ');
    view.setUint32(16, 16, true);
    view.setUint16(20, 1, true);
    view.setUint16(22, 1, true);
    view.setUint32(24, sampleRate, true);
    view.setUint32(28, sampleRate * 2, true);
    view.setUint16(32, 2, true);
    view.setUint16(34, 16, true);
    writeStr(36, 'data');
    view.setUint32(40, dataSize, true);

    for (let i = 0; i < numSamples; i++) {
      view.setInt16(44 + i * 2, (i % 2 === 0) ? 1 : -1, true);
    }

    try {
      const blob = new Blob([buffer], { type: 'audio/wav' });
      this.keepAliveUrl = URL.createObjectURL(blob);
      return this.keepAliveUrl;
    } catch (_) {
      const bytes = new Uint8Array(buffer);
      let binary = '';
      const chunk = 8192;
      for (let i = 0; i < bytes.length; i += chunk) {
        binary += String.fromCharCode.apply(null, bytes.subarray(i, i + chunk));
      }
      return 'data:audio/wav;base64,' + btoa(binary);
    }
  }

  _ensureKeepAliveAudio() {
    if (this.keepAliveAudio || typeof document === 'undefined') return;
    const el = document.createElement('audio');
    el.setAttribute('playsinline', '');
    el.setAttribute('webkit-playsinline', '');
    el.setAttribute('x-webkit-airplay', 'deny');
    el.preload = 'auto';
    el.loop = true; // Always keep loop=true; never toggle to false to prevent 1s cutoff on iOS
    el.volume = 1.0;
    el.style.display = 'none';
    el.src = this._buildSilentWavData();
    el.addEventListener('ended', () => {
      if (this._keepAliveWanted) {
        const p = el.play();
        if (p && typeof p.catch === 'function') p.catch(() => {});
      }
    });
    document.body.appendChild(el);
    this.keepAliveAudio = el;
  }

  _setPlaybackAudioSession() {
    if (typeof navigator !== 'undefined' && navigator.audioSession) {
      try {
        navigator.audioSession.type = 'playback';
      } catch (_) {}
    }
  }

  _createAudioGraph() {
    const AudioCtx = window.AudioContext || window.webkitAudioContext;
    this.ctx = new AudioCtx();

    this.compressor = this.ctx.createDynamicsCompressor();
    this.compressor.threshold.setValueAtTime(-10, this.ctx.currentTime);
    this.compressor.knee.setValueAtTime(12, this.ctx.currentTime);
    this.compressor.ratio.setValueAtTime(3, this.ctx.currentTime);
    this.compressor.attack.setValueAtTime(0.002, this.ctx.currentTime);
    this.compressor.release.setValueAtTime(0.12, this.ctx.currentTime);

    this.masterGain = this.ctx.createGain();
    this.masterGain.gain.setValueAtTime(this.volume * 1.25, this.ctx.currentTime);

    this.masterGain.connect(this.compressor);
    this.compressor.connect(this.ctx.destination);

    this.noiseBuffer = this._createNoiseBuffer();
    this.unlockBuffer = this.ctx.createBuffer(1, 1, this.ctx.sampleRate);
    this._lastKnownCtxTime = this.ctx.currentTime;
  }

  _rebuildContext() {
    if (this.ctx) {
      try {
        this.ctx.close();
      } catch (_) {}
      this.ctx = null;
    }
    this.isUnlocked = false;
    this._createAudioGraph();
    try {
      const src = this.ctx.createBufferSource();
      src.buffer = this.unlockBuffer;
      src.connect(this.ctx.destination);
      src.start(0);
      this.isUnlocked = true;
    } catch (_) {}
    try {
      const p = this.ctx.resume();
      if (p && typeof p.catch === 'function') p.catch(() => {});
    } catch (_) {}
  }

  init() {
    this._setPlaybackAudioSession();
    this._ensureKeepAliveAudio();
    if (!this.ctx || this.ctx.state === 'closed') {
      this._createAudioGraph();
    }
  }

  _startKeepAliveSync() {
    if (this._idlePauseTimer) {
      clearTimeout(this._idlePauseTimer);
      this._idlePauseTimer = null;
    }
    this._keepAliveWanted = true;
    if (this.keepAliveAudio) {
      this.keepAliveAudio.loop = true;
      if (this.keepAliveAudio.paused) {
        const playAttempt = this.keepAliveAudio.play();
        if (playAttempt && typeof playAttempt.catch === 'function') {
          playAttempt.catch(() => {});
        }
      }
    }
  }

  // Debounced pause prevents rapid Play/Stop or Beat-Tap -> Play from interrupting pending play() promises
  scheduleIdlePause(delayMs = 3500) {
    if (this._idlePauseTimer) {
      clearTimeout(this._idlePauseTimer);
    }
    this._idlePauseTimer = setTimeout(() => {
      this._idlePauseTimer = null;
      if (!state.isPlaying) {
        this._keepAliveWanted = false;
        if (this.keepAliveAudio && !this.keepAliveAudio.paused) {
          try {
            this.keepAliveAudio.pause();
          } catch (_) {}
        }
      }
    }, delayMs);
  }

  // Must be called SYNCHRONOUSLY inside a user gesture (click / touchend / keydown)
  unlock(keepPersistent = false) {
    this.init();
    this._setPlaybackAudioSession();
    this._startKeepAliveSync();
    if (!keepPersistent && !state.isPlaying) {
      this.scheduleIdlePause(3500);
    }

    // Play 1-frame Web Audio buffer synchronously inside user gesture
    if (!this.isUnlocked || this.ctx.state !== 'running') {
      try {
        const src = this.ctx.createBufferSource();
        src.buffer = this.unlockBuffer;
        src.connect(this.ctx.destination);
        src.start(0);
        this.isUnlocked = true;
      } catch (_) {}
    }

    const nowPerf = performance.now();
    const t0 = this.ctx.currentTime;

    // Fast path: context is running and was recently verified advancing
    if (this.ctx.state === 'running' && (nowPerf - this._lastVerifiedRunningAt < 2500)) {
      return Promise.resolve();
    }

    return new Promise((resolve) => {
      let settled = false;
      const finish = () => {
        if (settled) return;
        settled = true;
        // Verify AudioContext clock actually advanced (catches iOS WebKit zombie frozen contexts)
        setTimeout(() => {
          if (this.ctx && (this.ctx.state !== 'running' || this.ctx.currentTime <= t0)) {
            this._rebuildContext();
          }
          this._lastVerifiedRunningAt = performance.now();
          resolve();
        }, 28);
      };

      const timeoutId = setTimeout(finish, 140);
      try {
        const p = this.ctx.resume();
        if (p && typeof p.then === 'function') {
          p.then(() => {
            clearTimeout(timeoutId);
            finish();
          }).catch(() => {
            clearTimeout(timeoutId);
            finish();
          });
        } else {
          clearTimeout(timeoutId);
          finish();
        }
      } catch (_) {
        clearTimeout(timeoutId);
        finish();
      }
    });
  }

  setVolume(val) {
    this.volume = val;
    if (this.masterGain && this.ctx) {
      this.masterGain.gain.setTargetAtTime(val * 1.25, this.ctx.currentTime, 0.015);
    }
  }

  _safeTime(time) {
    return Math.max(time, this.ctx.currentTime + 0.002);
  }

  _createNoiseBuffer() {
    const length = Math.floor(this.ctx.sampleRate * 0.5);
    const buffer = this.ctx.createBuffer(1, length, this.ctx.sampleRate);
    const data = buffer.getChannelData(0);
    for (let i = 0; i < length; i++) {
      data[i] = Math.random() * 2 - 1;
    }
    return buffer;
  }

  playPalmaSeca(time, gainAmount, pitchShift = 1.0) {
    const baseT = this._safeTime(time);
    const microOffsets = [0, 0.0045, 0.0095];
    microOffsets.forEach((offset, idx) => {
      const t = baseT + offset;
      const src = this.ctx.createBufferSource();
      src.buffer = this.noiseBuffer;

      const bp1 = this.ctx.createBiquadFilter();
      bp1.type = 'bandpass';
      bp1.frequency.setValueAtTime(1250 * pitchShift, t);
      bp1.Q.setValueAtTime(2.0, t);

      const bp2 = this.ctx.createBiquadFilter();
      bp2.type = 'peaking';
      bp2.frequency.setValueAtTime(2500 * pitchShift, t);
      bp2.gain.setValueAtTime(7, t);

      const env = this.ctx.createGain();
      const layerAmp = Math.max(0.001, gainAmount * (idx === 2 ? 1.0 : 0.6));
      const decay = idx === 2 ? 0.068 : 0.018;
      env.gain.setValueAtTime(0.0001, t);
      env.gain.linearRampToValueAtTime(layerAmp, t + 0.0015);
      env.gain.exponentialRampToValueAtTime(0.0001, t + decay);

      src.connect(bp1);
      bp1.connect(bp2);
      bp2.connect(env);
      env.connect(this.masterGain);
      src.start(t);
      src.stop(t + decay + 0.012);
    });
  }

  playPalmaSorda(time, gainAmount) {
    const t0 = this._safeTime(time);
    const src = this.ctx.createBufferSource();
    src.buffer = this.noiseBuffer;

    const bp = this.ctx.createBiquadFilter();
    bp.type = 'bandpass';
    bp.frequency.setValueAtTime(520, t0);
    bp.Q.setValueAtTime(2.5, t0);

    const lp = this.ctx.createBiquadFilter();
    lp.type = 'lowpass';
    lp.frequency.setValueAtTime(1550, t0);

    const env = this.ctx.createGain();
    env.gain.setValueAtTime(0.0001, t0);
    env.gain.linearRampToValueAtTime(Math.max(0.001, gainAmount * 1.2), t0 + 0.002);
    env.gain.exponentialRampToValueAtTime(0.0001, t0 + 0.078);

    src.connect(bp);
    bp.connect(lp);
    lp.connect(env);
    env.connect(this.masterGain);
    src.start(t0);
    src.stop(t0 + 0.092);

    const osc = this.ctx.createOscillator();
    const oscEnv = this.ctx.createGain();
    osc.type = 'triangle';
    osc.frequency.setValueAtTime(260, t0);
    osc.frequency.exponentialRampToValueAtTime(145, t0 + 0.045);

    oscEnv.gain.setValueAtTime(Math.max(0.001, gainAmount * 0.55), t0);
    oscEnv.gain.exponentialRampToValueAtTime(0.0001, t0 + 0.048);

    osc.connect(oscEnv);
    oscEnv.connect(this.masterGain);
    osc.start(t0);
    osc.stop(t0 + 0.055);
  }

  playCajonBass(time, gainAmount) {
    const t0 = this._safeTime(time);

    const osc = this.ctx.createOscillator();
    const env = this.ctx.createGain();
    osc.type = 'sine';
    osc.frequency.setValueAtTime(155, t0);
    osc.frequency.exponentialRampToValueAtTime(56, t0 + 0.08);

    env.gain.setValueAtTime(0.0001, t0);
    env.gain.linearRampToValueAtTime(Math.max(0.001, gainAmount * 1.1), t0 + 0.0025);
    env.gain.exponentialRampToValueAtTime(0.0001, t0 + 0.16);

    osc.connect(env);
    env.connect(this.masterGain);
    osc.start(t0);
    osc.stop(t0 + 0.175);

    const bodyOsc = this.ctx.createOscillator();
    const bodyEnv = this.ctx.createGain();
    bodyOsc.type = 'triangle';
    bodyOsc.frequency.setValueAtTime(250, t0);
    bodyOsc.frequency.exponentialRampToValueAtTime(96, t0 + 0.06);

    bodyEnv.gain.setValueAtTime(0.0001, t0);
    bodyEnv.gain.linearRampToValueAtTime(Math.max(0.001, gainAmount * 0.65), t0 + 0.002);
    bodyEnv.gain.exponentialRampToValueAtTime(0.0001, t0 + 0.085);

    bodyOsc.connect(bodyEnv);
    bodyEnv.connect(this.masterGain);
    bodyOsc.start(t0);
    bodyOsc.stop(t0 + 0.095);

    const src = this.ctx.createBufferSource();
    src.buffer = this.noiseBuffer;
    const bp = this.ctx.createBiquadFilter();
    bp.type = 'bandpass';
    bp.frequency.setValueAtTime(420, t0);
    bp.Q.setValueAtTime(1.7, t0);
    const nEnv = this.ctx.createGain();
    nEnv.gain.setValueAtTime(Math.max(0.001, gainAmount * 0.65), t0);
    nEnv.gain.exponentialRampToValueAtTime(0.0001, t0 + 0.038);
    src.connect(bp);
    bp.connect(nEnv);
    nEnv.connect(this.masterGain);
    src.start(t0);
    src.stop(t0 + 0.048);
  }

  playCajonSlap(time, gainAmount) {
    const t0 = this._safeTime(time);
    const src = this.ctx.createBufferSource();
    src.buffer = this.noiseBuffer;

    const hp = this.ctx.createBiquadFilter();
    hp.type = 'highpass';
    hp.frequency.setValueAtTime(1400, t0);

    const bp = this.ctx.createBiquadFilter();
    bp.type = 'peaking';
    bp.frequency.setValueAtTime(3000, t0);
    bp.gain.setValueAtTime(6, t0);

    const env = this.ctx.createGain();
    env.gain.setValueAtTime(0.0001, t0);
    env.gain.linearRampToValueAtTime(Math.max(0.001, gainAmount * 0.95), t0 + 0.0015);
    env.gain.exponentialRampToValueAtTime(0.0001, t0 + 0.078);

    src.connect(hp);
    hp.connect(bp);
    bp.connect(env);
    env.connect(this.masterGain);
    src.start(t0);
    src.stop(t0 + 0.09);

    const osc = this.ctx.createOscillator();
    const oEnv = this.ctx.createGain();
    osc.type = 'triangle';
    osc.frequency.setValueAtTime(440, t0);
    osc.frequency.exponentialRampToValueAtTime(190, t0 + 0.026);
    oEnv.gain.setValueAtTime(Math.max(0.001, gainAmount * 0.52), t0);
    oEnv.gain.exponentialRampToValueAtTime(0.0001, t0 + 0.03);
    osc.connect(oEnv);
    oEnv.connect(this.masterGain);
    osc.start(t0);
    osc.stop(t0 + 0.038);
  }

  playCajonGhost(time, gainAmount) {
    const t0 = this._safeTime(time);
    const src = this.ctx.createBufferSource();
    src.buffer = this.noiseBuffer;
    const bp = this.ctx.createBiquadFilter();
    bp.type = 'bandpass';
    bp.frequency.setValueAtTime(980, t0);
    bp.Q.setValueAtTime(1.6, t0);
    const env = this.ctx.createGain();
    env.gain.setValueAtTime(Math.max(0.001, gainAmount * 0.42), t0);
    env.gain.exponentialRampToValueAtTime(0.0001, t0 + 0.026);
    src.connect(bp);
    bp.connect(env);
    env.connect(this.masterGain);
    src.start(t0);
    src.stop(t0 + 0.034);
  }

  playWoodblock(time, freq, gainAmount) {
    const t0 = this._safeTime(time);
    const osc = this.ctx.createOscillator();
    const env = this.ctx.createGain();
    osc.type = 'sine';
    osc.frequency.setValueAtTime(freq, t0);
    osc.frequency.exponentialRampToValueAtTime(freq * 0.88, t0 + 0.045);

    env.gain.setValueAtTime(0.0001, t0);
    env.gain.linearRampToValueAtTime(Math.max(0.001, gainAmount), t0 + 0.0015);
    env.gain.exponentialRampToValueAtTime(0.0001, t0 + 0.058);

    osc.connect(env);
    env.connect(this.masterGain);
    osc.start(t0);
    osc.stop(t0 + 0.068);
  }

  playAnchorBell(time) {
    const t0 = this._safeTime(time);
    const osc = this.ctx.createOscillator();
    const env = this.ctx.createGain();
    osc.type = 'sine';
    osc.frequency.setValueAtTime(1567.98, t0);
    env.gain.setValueAtTime(0.0001, t0);
    env.gain.linearRampToValueAtTime(0.24, t0 + 0.001);
    env.gain.exponentialRampToValueAtTime(0.0001, t0 + 0.095);
    osc.connect(env);
    env.connect(this.masterGain);
    osc.start(t0);
    osc.stop(t0 + 0.11);
  }

  triggerStep(time, level, isOffbeat = false) {
    if (level <= 0 || !this.ctx) return;

    if (isOffbeat) {
      if (this.kit === 'sordas') {
        this.playPalmaSorda(time, 0.38);
      } else if (this.kit === 'metronomo') {
        this.playWoodblock(time, 540, 0.28);
      } else if (this.kit === 'cajon') {
        this.playCajonGhost(time, 0.6);
      } else {
        this.playPalmaSeca(time, 0.4, 1.15);
      }
      return;
    }

    if (level === 3 && this.bellCue) {
      this.playAnchorBell(time);
    }

    switch (this.kit) {
      case 'conjunto':
        if (level === 3) {
          this.playCajonBass(time, 0.98);
          this.playPalmaSeca(time, 0.88, 1.0);
        } else if (level === 2) {
          this.playCajonSlap(time, 0.82);
          this.playPalmaSeca(time, 0.76, 1.04);
        } else {
          this.playPalmaSorda(time, 0.46);
          this.playCajonGhost(time, 0.45);
        }
        break;
      case 'secas':
        if (level === 3) this.playPalmaSeca(time, 1.0, 0.95);
        else if (level === 2) this.playPalmaSeca(time, 0.8, 1.05);
        else this.playPalmaSeca(time, 0.38, 1.15);
        break;
      case 'sordas':
        if (level === 3) this.playPalmaSorda(time, 1.0);
        else if (level === 2) this.playPalmaSorda(time, 0.78);
        else this.playPalmaSorda(time, 0.42);
        break;
      case 'cajon':
        if (level === 3) this.playCajonBass(time, 1.0);
        else if (level === 2) this.playCajonSlap(time, 0.9);
        else this.playCajonGhost(time, 0.68);
        break;
      case 'metronomo':
        if (level === 3) this.playWoodblock(time, 1174.66, 0.92);
        else if (level === 2) this.playWoodblock(time, 880.0, 0.72);
        else this.playWoodblock(time, 587.33, 0.42);
        break;
    }
  }
}

const audio = new FlamencoAudioEngine();

const state = {
  selectedFamily: '全部曲式',
  paloId: 'solea',
  variationIdx: 0,
  steps: [],
  bpm: 82,
  isPlaying: false,
  playSessionId: 0,
  currentStepIdx: -1,
  cycleCount: 0,
  isBlindMutedCycle: false,
  nextNoteTime: 0,
  schedulerStepIdx: 0,
  schedulerCycle: 0,
  timerId: null,
  watchdogId: null,
  lastWatchdogCtxTime: -1,
  rafId: null,
  visualQueue: [],
  subidaEnabled: false,
  subidaEvery: 4,
  subidaStep: 5,
  subidaMax: 220,
  blindEnabled: false,
  tapTimes: []
};

// Keep iOS audio session alive across every touch/click interaction
['touchend', 'mousedown'].forEach((evtName) => {
  window.addEventListener(
    evtName,
    () => {
      if (state.isPlaying || !audio.isUnlocked || (audio.ctx && audio.ctx.state !== 'running')) {
        audio.unlock(state.isPlaying);
      }
    },
    { passive: true }
  );
});

document.addEventListener('visibilitychange', () => {
  if (document.visibilityState === 'visible' && state.isPlaying && audio.ctx) {
    try {
      audio.ctx.resume();
    } catch (_) {}
    if (audio.keepAliveAudio && audio.keepAliveAudio.paused) {
      const p = audio.keepAliveAudio.play();
      if (p && typeof p.catch === 'function') p.catch(() => {});
    }
  }
});

function getCurrentPalo() {
  return PALOS.find(p => p.id === state.paloId) || PALOS[0];
}

function cloneSteps(steps) {
  return steps.map(s => ({ ...s }));
}

// Immediately resync scheduler to Beat 1 when switching Palo or Variation during active playback
function resyncLivePlayback() {
  if (!state.isPlaying) return;
  const sessionToken = ++state.playSessionId;
  state.schedulerStepIdx = 0;
  state.currentStepIdx = -1;
  state.visualQueue = [];
  updateActiveVisuals();

  audio.unlock(true).then(() => {
    if (!state.isPlaying || state.playSessionId !== sessionToken) return;
    state.nextNoteTime = audio.ctx.currentTime + 0.025;
    schedulerTick();
  });
}

function selectPalo(paloId, preservePlaying = true, fromUserGesture = false) {
  const palo = PALOS.find(p => p.id === paloId);
  if (!palo) return;
  state.paloId = palo.id;
  state.variationIdx = 0;
  state.steps = cloneSteps(palo.variations[0].steps);
  state.bpm = palo.defaultBpm;
  audio.contratiempo = palo.defaultContratiempo;
  document.getElementById('contratiempo-toggle').checked = audio.contratiempo;

  if (state.isPlaying && preservePlaying) {
    renderAll();
    resyncLivePlayback();
  } else {
    state.currentStepIdx = -1;
    state.cycleCount = 0;
    if (fromUserGesture) {
      audio.unlock(false);
    }
    renderAll();
  }
}

function selectVariation(idx, fromUserGesture = true) {
  const palo = getCurrentPalo();
  if (!palo.variations[idx]) return;
  state.variationIdx = idx;
  state.steps = cloneSteps(palo.variations[idx].steps);

  renderVariationPills();
  renderReloj();
  renderLinearStrip();

  if (state.isPlaying) {
    resyncLivePlayback();
  } else if (fromUserGesture) {
    audio.unlock(false);
  }
}

function resetPattern() {
  const palo = getCurrentPalo();
  state.steps = cloneSteps(palo.variations[state.variationIdx].steps);
  if (!state.isPlaying) {
    audio.unlock(false);
  }
  renderReloj();
  renderLinearStrip();
}

function previewBeat(level = 2) {
  audio.unlock(state.isPlaying).then(() => {
    audio.triggerStep(audio.ctx.currentTime + 0.01, level, false);
  });
}

function cycleStepLevel(stepIdx) {
  const step = state.steps[stepIdx];
  if (!step) return;
  const order = [1, 2, 3, 0];
  const next = order[(order.indexOf(step.level) + 1) % order.length];
  step.level = next;

  if (!state.isPlaying) {
    if (next > 0) {
      previewBeat(next);
    } else {
      audio.unlock(false);
    }
  } else {
    audio.unlock(true);
  }

  renderReloj();
  renderLinearStrip();
}

function setBpm(newBpm) {
  const clamped = Math.max(40, Math.min(280, Math.round(newBpm)));
  state.bpm = clamped;
  document.getElementById('bpm-slider').value = clamped;
  document.getElementById('bpm-value').textContent = clamped;
  document.getElementById('tempo-character').textContent = getTempoCharacter(clamped);
}

function getTempoCharacter(bpm) {
  if (bpm < 76) return '極慢深沉 (Lento)';
  if (bpm < 105) return '莊重慢板 (Solemne)';
  if (bpm < 140) return '穩健中板 (Compás Medio)';
  if (bpm < 180) return '輕快活潑 (Aire Vivo)';
  if (bpm < 225) return '慶典快板 (Fiesta)';
  return '極速炫技 (Vértigo)';
}

function getStepDurationSeconds() {
  const palo = getCurrentPalo();
  return (60 / state.bpm) / palo.stepsPerBeat;
}

function schedulerTick() {
  if (!state.isPlaying || !audio.ctx) return;

  if (audio.ctx.state !== 'running') {
    try { audio.ctx.resume(); } catch (_) {}
  }

  const lookaheadSec = 0.10;
  const palo = getCurrentPalo();
  const totalSteps = state.steps.length;
  if (totalSteps === 0) return;

  if (state.nextNoteTime < audio.ctx.currentTime - 0.15) {
    state.nextNoteTime = audio.ctx.currentTime + 0.03;
  }

  // Also guard against nextNoteTime sitting unusually far ahead (e.g. after extreme tempo drop)
  const maxAhead = Math.max(1.8, getStepDurationSeconds() * 1.5);
  if (state.nextNoteTime > audio.ctx.currentTime + maxAhead) {
    state.nextNoteTime = audio.ctx.currentTime + 0.03;
  }

  while (state.nextNoteTime < audio.ctx.currentTime + lookaheadSec) {
    const stepIdx = state.schedulerStepIdx % totalSteps;
    const stepDur = getStepDurationSeconds();

    if (stepIdx === 0 && state.schedulerCycle > 0) {
      if (state.subidaEnabled && state.schedulerCycle % state.subidaEvery === 0) {
        if (state.bpm < state.subidaMax) {
          setBpm(Math.min(state.subidaMax, state.bpm + state.subidaStep));
        }
      }
    }

    const isBlindSilence = state.blindEnabled && (state.schedulerCycle % 4 === 3);
    const step = state.steps[stepIdx];

    if (!isBlindSilence && step) {
      if (step.level > 0) {
        audio.triggerStep(state.nextNoteTime, step.level, false);
      } else if (audio.contratiempo && palo.stepsPerBeat === 2 && step.isSub) {
        audio.triggerStep(state.nextNoteTime, 1, true);
      }

      if (audio.contratiempo && palo.stepsPerBeat === 1) {
        if (state.bpm <= 205 || step.level >= 2) {
          audio.triggerStep(state.nextNoteTime + stepDur * 0.5, 1, true);
        }
      }
    }

    state.visualQueue.push({
      stepIdx,
      cycle: state.schedulerCycle + 1,
      blind: isBlindSilence,
      time: state.nextNoteTime,
      duration: stepDur
    });

    state.nextNoteTime += stepDur;
    state.schedulerStepIdx = stepIdx + 1;
    if (state.schedulerStepIdx >= totalSteps) {
      state.schedulerStepIdx = 0;
      state.schedulerCycle++;
    }
  }
}

function visualLoop() {
  if (!state.isPlaying || !audio.ctx) return;
  const now = audio.ctx.currentTime;
  audio._lastVerifiedRunningAt = performance.now();

  while (state.visualQueue.length > 1 && state.visualQueue[1].time <= now) {
    state.visualQueue.shift();
  }

  if (state.visualQueue.length > 0 && state.visualQueue[0].time <= now) {
    const ev = state.visualQueue[0];
    if (ev.stepIdx !== state.currentStepIdx || ev.blind !== state.isBlindMutedCycle) {
      state.currentStepIdx = ev.stepIdx;
      state.cycleCount = ev.cycle;
      state.isBlindMutedCycle = ev.blind;

      document.getElementById('cycle-counter').textContent = state.cycleCount;
      document.getElementById('blind-badge').classList.toggle('hidden', !state.isBlindMutedCycle);
      // Update classes & attributes IN-PLACE without rebuilding innerHTML!
      updateActiveVisuals();
    }

    const progress = Math.max(0, Math.min(1, (now - ev.time) / ev.duration));
    updateRelojNeedle(ev.stepIdx, progress);
  }

  state.rafId = requestAnimationFrame(visualLoop);
}

function startWatchdog() {
  if (state.watchdogId) clearInterval(state.watchdogId);
  state.lastWatchdogCtxTime = audio.ctx ? audio.ctx.currentTime : -1;
  state.watchdogId = setInterval(() => {
    if (!state.isPlaying || !audio.ctx) return;
    const cur = audio.ctx.currentTime;
    if (audio.ctx.state !== 'running' || cur === state.lastWatchdogCtxTime) {
      // Self-heal frozen iOS WebKit AudioContext during playback
      audio._rebuildContext();
      state.nextNoteTime = audio.ctx.currentTime + 0.03;
      state.visualQueue = [];
      schedulerTick();
    }
    state.lastWatchdogCtxTime = audio.ctx.currentTime;
  }, 450);
}

function togglePlay() {
  if (state.isPlaying) stopPlayback();
  else startPlayback();
}

function startPlayback() {
  const sessionToken = ++state.playSessionId;
  state.isPlaying = true;
  state.schedulerStepIdx = 0;
  state.schedulerCycle = 0;
  state.currentStepIdx = -1;
  state.visualQueue = [];
  updatePlayButtonUI();

  audio.unlock(true).then(() => {
    if (!state.isPlaying || state.playSessionId !== sessionToken) return;
    state.nextNoteTime = audio.ctx.currentTime + 0.04;
    if (state.timerId) clearInterval(state.timerId);
    state.timerId = setInterval(schedulerTick, 25);
    schedulerTick();
    startWatchdog();
    if (state.rafId) cancelAnimationFrame(state.rafId);
    state.rafId = requestAnimationFrame(visualLoop);
  });
}

function stopPlayback() {
  state.playSessionId++;
  state.isPlaying = false;
  if (state.timerId) clearInterval(state.timerId);
  if (state.watchdogId) clearInterval(state.watchdogId);
  if (state.rafId) cancelAnimationFrame(state.rafId);
  state.timerId = null;
  state.watchdogId = null;
  state.rafId = null;
  state.currentStepIdx = -1;
  state.isBlindMutedCycle = false;
  audio.scheduleIdlePause(3500);
  document.getElementById('blind-badge').classList.add('hidden');

  updatePlayButtonUI();
  updateActiveVisuals();
}

function handleTapTempo() {
  const now = performance.now();
  state.tapTimes = state.tapTimes.filter(t => now - t < 2500);
  state.tapTimes.push(now);

  audio.unlock(state.isPlaying).then(() => {
    audio.playPalmaSorda(audio.ctx.currentTime + 0.008, 0.55);
  });

  if (state.tapTimes.length >= 2) {
    let sum = 0;
    for (let i = 1; i < state.tapTimes.length; i++) {
      sum += state.tapTimes[i] - state.tapTimes[i - 1];
    }
    const avgMs = sum / (state.tapTimes.length - 1);
    setBpm(60000 / avgMs);
  }
}

function renderFamilyTabs() {
  const container = document.getElementById('family-tabs');
  container.innerHTML = '';
  FAMILIES.forEach(fam => {
    const btn = document.createElement('button');
    btn.type = 'button';
    btn.id = `family-tab-${fam}`;
    btn.className = `family-tab ${state.selectedFamily === fam ? 'is-active' : ''}`;
    btn.textContent = fam;
    btn.addEventListener('click', () => {
      state.selectedFamily = fam;
      renderFamilyTabs();
      renderPaloGrid();
    });
    container.appendChild(btn);
  });
}

function renderPaloGrid() {
  const container = document.getElementById('palo-grid');
  container.innerHTML = '';
  const filtered = state.selectedFamily === '全部曲式'
    ? PALOS
    : PALOS.filter(p => p.family === state.selectedFamily);

  filtered.forEach(palo => {
    const btn = document.createElement('button');
    btn.type = 'button';
    btn.id = `palo-card-${palo.id}`;
    btn.className = `palo-card ${palo.id === state.paloId ? 'is-active' : ''}`;
    btn.innerHTML = `
      <div class="palo-card-top">
        <span class="palo-card-name">${palo.name}</span>
        <span class="palo-card-bpm">${palo.defaultBpm}</span>
      </div>
      <div class="palo-card-bottom">
        <span class="palo-card-zh">${palo.zhName}</span>
        <span class="palo-card-badge">${palo.badge}</span>
      </div>
    `;
    btn.addEventListener('click', () => selectPalo(palo.id, true, true));
    container.appendChild(btn);
  });
}

function renderVariationPills() {
  const palo = getCurrentPalo();
  const list = document.getElementById('variation-list');
  if (!list) return;
  list.innerHTML = '';
  palo.variations.forEach((v, idx) => {
    const btn = document.createElement('button');
    btn.type = 'button';
    btn.id = `variation-pill-${idx}`;
    btn.className = `variation-pill ${idx === state.variationIdx ? 'is-active' : ''}`;
    btn.textContent = v.name;
    btn.addEventListener('click', () => selectVariation(idx, true));
    list.appendChild(btn);
  });
}

function renderPaloHeader() {
  const palo = getCurrentPalo();
  document.getElementById('palo-title').textContent = palo.name;
  document.getElementById('palo-subtitle').textContent = `${palo.zhName} · ${palo.badge}`;
  document.getElementById('palo-desc').textContent = palo.desc;
  document.getElementById('start-beat-hint').textContent = palo.startLabel;
  document.getElementById('apply-default-bpm-btn').textContent =
    `${palo.minRecBpm}–${palo.maxRecBpm} BPM (預設 ${palo.defaultBpm})`;

  renderVariationPills();
  setBpm(state.bpm);
}

function getNodeVisualProps(step, isActive) {
  const baseR = step.isSub ? 15 : 20;
  const r = isActive ? baseR + 4 : baseR;
  let fill = 'var(--bg-surface)';
  let stroke = 'var(--border-color)';
  let textFill = 'var(--text-primary)';
  let strokeDash = '';
  const strokeWidth = isActive ? '3' : '1.8';

  if (step.level === 3) {
    fill = 'var(--accent-crimson)';
    stroke = 'var(--accent-crimson)';
    textFill = '#ffffff';
  } else if (step.level === 2) {
    fill = 'var(--accent-amber)';
    stroke = 'var(--accent-amber)';
    textFill = 'var(--accent-amber-fg)';
  } else if (step.level === 1) {
    fill = isActive ? 'var(--text-primary)' : 'var(--bg-page)';
    stroke = 'var(--text-primary)';
    textFill = isActive ? 'var(--bg-page)' : 'var(--text-primary)';
  } else {
    fill = 'var(--bg-page)';
    stroke = 'var(--text-muted)';
    textFill = 'var(--text-muted)';
    strokeDash = '3 3';
  }

  const haloStroke = step.level >= 2 ? fill : 'var(--accent-terracotta)';
  return { r, fill, stroke, textFill, strokeDash, strokeWidth, haloStroke };
}

function getCenterReadout() {
  const allMuted = state.steps.length > 0 && state.steps.every(s => s.level === 0);
  const activeStep = state.currentStepIdx >= 0 ? state.steps[state.currentStepIdx] : null;
  const beatText = activeStep ? activeStep.label : (state.steps[0] ? state.steps[0].label : '1');

  let roleText = '準備起拍';
  if (allMuted) {
    roleText = '全部拍點已靜音';
  } else if (state.isBlindMutedCycle) {
    roleText = '靜音測驗中';
  } else if (activeStep) {
    if (activeStep.subLabel) roleText = `第 ${activeStep.subLabel} 主拍`;
    else if (activeStep.level >= 2) roleText = '重音 ACENTO';
    else if (activeStep.level === 1) roleText = '基本拍 PULSO';
    else roleText = '留白 SILENCIO';
  }

  const numFill = activeStep && activeStep.level >= 2
    ? (activeStep.level === 3 ? 'var(--accent-crimson)' : 'var(--accent-amber)')
    : 'var(--text-primary)';

  return { beatText, roleText, numFill };
}

function renderReloj() {
  const svg = document.getElementById('reloj-svg');
  const N = state.steps.length;
  const cx = 180;
  const cy = 180;
  const radius = 128;

  const coords = state.steps.map((step, idx) => {
    const angleRad = (-90 + (360 / N) * step.clockSlot) * (Math.PI / 180);
    return {
      idx,
      step,
      angleRad,
      x: cx + radius * Math.cos(angleRad),
      y: cy + radius * Math.sin(angleRad)
    };
  });

  const accentedSorted = [...coords]
    .filter(c => c.step.level >= 2)
    .sort((a, b) => a.step.clockSlot - b.step.clockSlot);

  const polygonPoints = accentedSorted.length >= 2
    ? accentedSorted.map(c => `${c.x.toFixed(1)},${c.y.toFixed(1)}`).join(' ')
    : '';

  const startCoord = coords[0];
  const startMarkerR = radius + 27;
  const startMx = cx + startMarkerR * Math.cos(startCoord.angleRad);
  const startMy = cy + startMarkerR * Math.sin(startCoord.angleRad);

  const activeStep = state.currentStepIdx >= 0 ? state.steps[state.currentStepIdx] : null;
  const needleSlot = activeStep ? activeStep.clockSlot : state.steps[0].clockSlot;
  const needleDeg = needleSlot * (360 / N);
  const { beatText, roleText, numFill } = getCenterReadout();

  let nodesMarkup = '';
  coords.forEach(({ idx, step, x, y }) => {
    const isActive = idx === state.currentStepIdx;
    const vp = getNodeVisualProps(step, isActive);
    const labelY = step.subLabel ? y - 4 : y + 0.5;

    const subBadge = step.subLabel
      ? `<text class="reloj-node-sub" x="${x.toFixed(1)}" y="${(y + 11).toFixed(1)}" text-anchor="middle" dominant-baseline="middle" font-size="12" font-weight="700" fill="${vp.textFill}" opacity="0.9">${step.subLabel}</text>`
      : '';

    nodesMarkup += `
      <g class="reloj-node" data-step-idx="${idx}">
        <circle
          class="reloj-node-halo"
          cx="${x.toFixed(1)}"
          cy="${y.toFixed(1)}"
          r="${vp.r + 6}"
          fill="none"
          stroke="${vp.haloStroke}"
          stroke-width="2.5"
          opacity="${isActive ? '0.55' : '0'}"
        />
        <circle
          class="reloj-node-circle"
          cx="${x.toFixed(1)}"
          cy="${y.toFixed(1)}"
          r="${vp.r}"
          fill="${vp.fill}"
          stroke="${vp.stroke}"
          stroke-width="${vp.strokeWidth}"
          ${vp.strokeDash ? `stroke-dasharray="${vp.strokeDash}"` : ''}
        />
        <text
          class="reloj-node-label"
          x="${x.toFixed(1)}"
          y="${labelY.toFixed(1)}"
          text-anchor="middle"
          dominant-baseline="middle"
          font-size="${step.isSub ? '12' : '13'}"
          font-weight="700"
          fill="${vp.textFill}"
        >${step.label}</text>
        ${subBadge}
      </g>
    `;
  });

  svg.innerHTML = `
    <circle cx="${cx}" cy="${cy}" r="${radius}" fill="none" stroke="var(--border-color)" stroke-width="1.5" />
    <circle cx="${cx}" cy="${cy}" r="${radius - 38}" fill="none" stroke="var(--border-subtle)" stroke-width="1" stroke-dasharray="3 4" />
    ${polygonPoints ? `<polygon points="${polygonPoints}" fill="var(--accent-terracotta)" fill-opacity="0.09" stroke="var(--accent-terracotta)" stroke-opacity="0.48" stroke-width="1.6" stroke-linejoin="round" />` : ''}
    <text x="${startMx.toFixed(1)}" y="${startMy.toFixed(1)}" text-anchor="middle" dominant-baseline="middle" font-size="12" font-weight="700" fill="var(--accent-terracotta)">起</text>
    <g id="reloj-needle" transform="rotate(${needleDeg} ${cx} ${cy})" opacity="${state.isPlaying ? '0.88' : '0.3'}">
      <line x1="${cx}" y1="${cy}" x2="${cx}" y2="${cy - radius + 24}" stroke="var(--accent-terracotta)" stroke-width="2.5" stroke-linecap="round" />
      <circle cx="${cx}" cy="${cy - radius + 24}" r="3.5" fill="var(--accent-terracotta)" />
    </g>
    <circle cx="${cx}" cy="${cy}" r="54" fill="var(--bg-page)" stroke="var(--border-color)" stroke-width="1.5" />
    <text id="center-beat-num" x="${cx}" y="${cy - 6}" text-anchor="middle" dominant-baseline="middle" font-size="34" font-weight="800" fill="${numFill}">${beatText}</text>
    <text id="center-beat-role" x="${cx}" y="${cy + 24}" text-anchor="middle" dominant-baseline="middle" font-size="12" font-weight="500" fill="var(--text-secondary)">${roleText}</text>
    ${nodesMarkup}
  `;
}

// Fast, non-destructive in-place highlight update so touch/click targets are NEVER destroyed mid-tap
function updateActiveVisuals() {
  const svg = document.getElementById('reloj-svg');
  const { beatText, roleText, numFill } = getCenterReadout();

  const centerNum = document.getElementById('center-beat-num');
  const centerRole = document.getElementById('center-beat-role');
  if (centerNum) {
    centerNum.textContent = beatText;
    centerNum.setAttribute('fill', numFill);
  }
  if (centerRole) {
    centerRole.textContent = roleText;
  }

  if (svg) {
    svg.querySelectorAll('.reloj-node').forEach(node => {
      const idx = Number(node.getAttribute('data-step-idx'));
      const step = state.steps[idx];
      if (!step) return;
      const isActive = idx === state.currentStepIdx;
      const vp = getNodeVisualProps(step, isActive);

      const halo = node.querySelector('.reloj-node-halo');
      const circle = node.querySelector('.reloj-node-circle');
      const label = node.querySelector('.reloj-node-label');
      const sub = node.querySelector('.reloj-node-sub');

      if (halo) {
        halo.setAttribute('r', String(vp.r + 6));
        halo.setAttribute('stroke', vp.haloStroke);
        halo.setAttribute('opacity', isActive ? '0.55' : '0');
      }
      if (circle) {
        circle.setAttribute('r', String(vp.r));
        circle.setAttribute('fill', vp.fill);
        circle.setAttribute('stroke', vp.stroke);
        circle.setAttribute('stroke-width', vp.strokeWidth);
      }
      if (label) label.setAttribute('fill', vp.textFill);
      if (sub) sub.setAttribute('fill', vp.textFill);
    });
  }

  if (!state.isPlaying) {
    const needle = document.getElementById('reloj-needle');
    if (needle && state.steps[0]) {
      const deg = state.steps[0].clockSlot * (360 / state.steps.length);
      needle.setAttribute('transform', `rotate(${deg} 180 180)`);
      needle.setAttribute('opacity', '0.3');
    }
  }

  const strip = document.getElementById('linear-strip');
  if (strip) {
    strip.querySelectorAll('.step-cell').forEach(btn => {
      const idx = Number(btn.getAttribute('data-step-idx'));
      btn.classList.toggle('is-playing-step', idx === state.currentStepIdx);
    });
  }
}

function updateRelojNeedle(stepIdx, progress) {
  const needle = document.getElementById('reloj-needle');
  if (!needle) return;
  const N = state.steps.length;
  const step = state.steps[stepIdx];
  if (!step) return;
  const deg = (step.clockSlot + progress) * (360 / N);
  needle.setAttribute('transform', `rotate(${deg.toFixed(2)} 180 180)`);
  needle.setAttribute('opacity', '0.9');
}

function renderLinearStrip() {
  const strip = document.getElementById('linear-strip');
  const N = state.steps.length;
  strip.style.gridTemplateColumns = (N === 12 && window.innerWidth < 640)
    ? 'repeat(6, minmax(0, 1fr))'
    : `repeat(${N}, minmax(0, 1fr))`;

  strip.innerHTML = '';
  state.steps.forEach((step, idx) => {
    const isActive = idx === state.currentStepIdx;
    const btn = document.createElement('button');
    btn.type = 'button';
    btn.id = `linear-step-${idx}`;
    btn.setAttribute('data-step-idx', String(idx));
    btn.className = `step-cell level-${step.level} ${isActive ? 'is-playing-step' : ''}`;
    const levelDot = step.level === 3 ? '●' : step.level === 2 ? '▲' : step.level === 1 ? '·' : '×';
    btn.innerHTML = `
      <span>${step.label}${step.subLabel ? `(${step.subLabel})` : ''}</span>
      <span>${levelDot}</span>
    `;
    strip.appendChild(btn);
  });
}

function updatePlayButtonUI() {
  const btn = document.getElementById('play-btn');
  const icon = document.getElementById('play-icon');
  const label = document.getElementById('play-label');
  btn.classList.toggle('is-playing', state.isPlaying);
  icon.textContent = state.isPlaying ? '■' : '▶';
  label.textContent = state.isPlaying ? '停止播放 (Space)' : '開始播放 (Space)';
}

function renderKitButtons() {
  document.querySelectorAll('.kit-btn').forEach(btn => {
    btn.classList.toggle('is-active', btn.getAttribute('data-kit') === audio.kit);
  });
}

function renderAll() {
  renderFamilyTabs();
  renderPaloGrid();
  renderPaloHeader();
  renderReloj();
  renderLinearStrip();
  renderKitButtons();
  updatePlayButtonUI();
}

// Delegated click handlers for Reloj SVG & Linear Strip (never lost across renders)
document.getElementById('reloj-svg').addEventListener('click', (e) => {
  const node = e.target.closest('.reloj-node');
  if (!node) return;
  cycleStepLevel(Number(node.getAttribute('data-step-idx')));
});

document.getElementById('linear-strip').addEventListener('click', (e) => {
  const cell = e.target.closest('.step-cell');
  if (!cell) return;
  cycleStepLevel(Number(cell.getAttribute('data-step-idx')));
});

// Bindings
document.getElementById('play-btn').addEventListener('click', togglePlay);
document.getElementById('tap-btn').addEventListener('click', handleTapTempo);
document.getElementById('reset-pattern-btn').addEventListener('click', resetPattern);

document.getElementById('bpm-slider').addEventListener('input', (e) => {
  setBpm(Number(e.target.value));
});

document.getElementById('apply-default-bpm-btn').addEventListener('click', () => {
  setBpm(getCurrentPalo().defaultBpm);
});

document.querySelectorAll('.bpm-step-btn').forEach(btn => {
  btn.addEventListener('click', () => {
    setBpm(state.bpm + Number(btn.getAttribute('data-bpm-delta')));
  });
});

document.querySelectorAll('.kit-btn').forEach(btn => {
  btn.addEventListener('click', () => {
    audio.kit = btn.getAttribute('data-kit');
    renderKitButtons();
    if (!state.isPlaying) {
      previewBeat(2);
    } else {
      audio.unlock(true);
    }
  });
});

document.getElementById('contratiempo-toggle').addEventListener('change', (e) => {
  audio.contratiempo = e.target.checked;
});

document.getElementById('bell-toggle').addEventListener('change', (e) => {
  audio.bellCue = e.target.checked;
});

document.getElementById('volume-slider').addEventListener('input', (e) => {
  const pct = Number(e.target.value);
  document.getElementById('volume-value').textContent = `${pct}%`;
  audio.setVolume(pct / 100);
});

const testSoundBtn = document.getElementById('test-sound-btn');
if (testSoundBtn) {
  testSoundBtn.addEventListener('click', () => {
    previewBeat(3);
  });
}

document.getElementById('subida-toggle').addEventListener('change', (e) => {
  state.subidaEnabled = e.target.checked;
  document.getElementById('subida-controls').classList.toggle('is-disabled', !state.subidaEnabled);
});

document.getElementById('subida-every').addEventListener('change', (e) => {
  state.subidaEvery = Number(e.target.value);
});

document.getElementById('subida-step').addEventListener('change', (e) => {
  state.subidaStep = Number(e.target.value);
});

document.getElementById('subida-max').addEventListener('change', (e) => {
  state.subidaMax = Math.max(50, Math.min(280, Number(e.target.value) || 220));
});

document.getElementById('blind-toggle').addEventListener('change', (e) => {
  state.blindEnabled = e.target.checked;
  if (!state.blindEnabled) {
    state.isBlindMutedCycle = false;
    document.getElementById('blind-badge').classList.add('hidden');
    updateActiveVisuals();
  }
});

window.addEventListener('resize', () => {
  const strip = document.getElementById('linear-strip');
  if (!strip) return;
  const N = state.steps.length;
  strip.style.gridTemplateColumns = (N === 12 && window.innerWidth < 640)
    ? 'repeat(6, minmax(0, 1fr))'
    : `repeat(${N}, minmax(0, 1fr))`;
});

window.addEventListener('keydown', (e) => {
  const tag = (e.target && e.target.tagName) ? e.target.tagName.toLowerCase() : '';
  if (tag === 'input' || tag === 'select' || tag === 'textarea') return;

  if (e.code === 'Space') {
    e.preventDefault();
    togglePlay();
  } else if (e.key === 't' || e.key === 'T') {
    e.preventDefault();
    handleTapTempo();
  } else if (e.key === 'ArrowUp') {
    e.preventDefault();
    setBpm(state.bpm + (e.shiftKey ? 5 : 1));
  } else if (e.key === 'ArrowDown') {
    e.preventDefault();
    setBpm(state.bpm - (e.shiftKey ? 5 : 1));
  } else if (e.key === 'r' || e.key === 'R') {
    e.preventDefault();
    resetPattern();
  }
});

// =========================================================================
// Screen Wake Lock (keeps phone screen awake while playing rhythms in PWA)
// =========================================================================
let activeWakeLock = null;

async function requestScreenWakeLock() {
  if (!('wakeLock' in navigator) || !state.isPlaying) return;
  try {
    if (activeWakeLock) return;
    activeWakeLock = await navigator.wakeLock.request('screen');
    activeWakeLock.addEventListener('release', () => {
      activeWakeLock = null;
    });
  } catch (_) {}
}

function releaseScreenWakeLock() {
  if (activeWakeLock) {
    try {
      activeWakeLock.release();
    } catch (_) {}
    activeWakeLock = null;
  }
}

document.addEventListener('visibilitychange', () => {
  if (document.visibilityState === 'visible' && state.isPlaying) {
    requestScreenWakeLock();
  }
});

// Hook wake lock into play/stop transitions
const _origStartPlayback = startPlayback;
startPlayback = function () {
  _origStartPlayback();
  requestScreenWakeLock();
};

const _origStopPlayback = stopPlayback;
stopPlayback = function () {
  _origStopPlayback();
  releaseScreenWakeLock();
};

// =========================================================================
// PWA Service Worker & 1-Tap App Installation (Android WebAPK & iOS Guide)
// =========================================================================
if ('serviceWorker' in navigator) {
  window.addEventListener('load', () => {
    navigator.serviceWorker.register('./sw.js').catch(() => {});
  });
}

let deferredInstallPrompt = null;
const installBtn = document.getElementById('install-pwa-btn');
const installModal = document.getElementById('install-modal');
const closeInstallModalBtn = document.getElementById('close-install-modal');

function isRunningStandalone() {
  return (
    (window.matchMedia && window.matchMedia('(display-mode: standalone)').matches) ||
    window.navigator.standalone === true
  );
}

function updateInstallButtonVisibility() {
  if (!installBtn) return;
  if (isRunningStandalone()) {
    installBtn.classList.add('hidden');
  } else {
    installBtn.classList.remove('hidden');
  }
}

window.addEventListener('beforeinstallprompt', (e) => {
  e.preventDefault();
  deferredInstallPrompt = e;
  updateInstallButtonVisibility();
});

window.addEventListener('appinstalled', () => {
  deferredInstallPrompt = null;
  if (installBtn) installBtn.classList.add('hidden');
  if (installModal) installModal.classList.add('hidden');
});

if (installBtn) {
  updateInstallButtonVisibility();
  installBtn.addEventListener('click', async () => {
    if (deferredInstallPrompt) {
      deferredInstallPrompt.prompt();
      try {
        const choice = await deferredInstallPrompt.userChoice;
        if (choice && choice.outcome === 'accepted') {
          deferredInstallPrompt = null;
          installBtn.classList.add('hidden');
        }
      } catch (_) {}
    } else if (installModal) {
      installModal.classList.remove('hidden');
    }
  });
}

if (closeInstallModalBtn && installModal) {
  closeInstallModalBtn.addEventListener('click', () => {
    installModal.classList.add('hidden');
  });
  installModal.addEventListener('click', (e) => {
    if (e.target === installModal) {
      installModal.classList.add('hidden');
    }
  });
}

selectPalo('solea', false, false);
