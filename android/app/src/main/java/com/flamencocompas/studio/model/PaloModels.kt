package com.flamencocompas.studio.model

data class BeatStep(
    val label: String,
    val subLabel: String = "",
    val clockSlot: Int,
    val isSub: Boolean = false,
    val level: Int // 0 = Mute, 1 = Pulse, 2 = Accent, 3 = Strong/Anchor
) {
    fun nextLevel(): BeatStep {
        val next = when (level) {
            1 -> 2
            2 -> 3
            3 -> 0
            else -> 1
        }
        return copy(level = next)
    }
}

data class PaloVariation(
    val name: String,
    val steps: List<BeatStep>
)

enum class PaloFamily(val label: String) {
    ALL("全部曲式"),
    TWELVE("12拍循環"),
    BINARY("4拍二元"),
    TERNARY("3拍三元")
}

enum class SoundKit(val id: String, val title: String, val subtitle: String) {
    CONJUNTO("conjunto", "合奏 Conjunto", "木箱鼓 + 擊掌"),
    SECAS("secas", "響掌 Secas", "清脆穿透擊掌"),
    SORDAS("sordas", "悶掌 Sordas", "溫暖低沉合掌"),
    CAJON("cajon", "木箱鼓 Cajón", "鼓肚低音與響線"),
    METRONOMO("metronomo", "木魚節拍器", "精準音高點擊")
}

data class Palo(
    val id: String,
    val name: String,
    val zhName: String,
    val family: PaloFamily,
    val badge: String,
    val stepsPerBeat: Int,
    val defaultBpm: Int,
    val minRecBpm: Int,
    val maxRecBpm: Int,
    val defaultContratiempo: Boolean,
    val startLabel: String,
    val desc: String,
    val variations: List<PaloVariation>
)

object PaloRepository {

    private fun make12ClockSteps(
        startBeat: Int,
        levelMap: Map<Int, Int>,
        subLabelMap: Map<Int, String> = emptyMap()
    ): List<BeatStep> {
        return (0 until 12).map { i ->
            val beatNum = ((startBeat - 1 + i) % 12) + 1
            val clockSlot = beatNum % 12 // 12 -> 0 (12 o'clock top)
            BeatStep(
                label = beatNum.toString(),
                subLabel = subLabelMap[beatNum] ?: "",
                clockSlot = clockSlot,
                isSub = false,
                level = levelMap[beatNum] ?: 1
            )
        }
    }

    private fun makeBinary8Steps(levels: List<Int>): List<BeatStep> {
        val labels = listOf("1", "&", "2", "&", "3", "&", "4", "&")
        return labels.mapIndexed { idx, lbl ->
            BeatStep(
                label = lbl,
                subLabel = "",
                clockSlot = idx,
                isSub = idx % 2 == 1,
                level = levels[idx]
            )
        }
    }

    private fun makeTernary6Steps(levels: List<Int>): List<BeatStep> {
        val labels = listOf("1", "&", "2", "&", "3", "&")
        return labels.mapIndexed { idx, lbl ->
            BeatStep(
                label = lbl,
                subLabel = "",
                clockSlot = idx,
                isSub = idx % 2 == 1,
                level = levels[idx]
            )
        }
    }

    val palos: List<Palo> = listOf(
        Palo(
            id = "solea",
            name = "Soleá",
            zhName = "孤獨調",
            family = PaloFamily.TWELVE,
            badge = "12 拍",
            stepsPerBeat = 1,
            defaultBpm = 82,
            minRecBpm = 68,
            maxRecBpm = 100,
            defaultContratiempo = false,
            startLabel = "第 1 拍起",
            desc = "佛朗明哥深沉吟唱（Cante Jondo）之母。從第 1 拍起算，重音穩健落於 3、6、8、10、12 拍，氣息莊重綿長。",
            variations = listOf(
                PaloVariation(
                    name = "傳統標準 (3 - 6 - 8 - 10 - 12)",
                    steps = make12ClockSteps(1, mapOf(3 to 2, 6 to 2, 8 to 2, 10 to 2, 12 to 3))
                ),
                PaloVariation(
                    name = "10 拍收尾留白 (Remate 11-12 靜音)",
                    steps = make12ClockSteps(1, mapOf(3 to 2, 6 to 2, 8 to 2, 10 to 3, 11 to 0, 12 to 0))
                ),
                PaloVariation(
                    name = "極簡骨架 (僅敲擊重音拍)",
                    steps = make12ClockSteps(
                        1,
                        mapOf(
                            1 to 0, 2 to 0, 3 to 2, 4 to 0, 5 to 0, 6 to 2,
                            7 to 0, 8 to 2, 9 to 0, 10 to 2, 11 to 0, 12 to 3
                        )
                    )
                )
            )
        ),
        Palo(
            id = "bulerias",
            name = "Bulerías",
            zhName = "喧囂調",
            family = PaloFamily.TWELVE,
            badge = "12 拍",
            stepsPerBeat = 1,
            defaultBpm = 208,
            minRecBpm = 175,
            maxRecBpm = 250,
            defaultContratiempo = false,
            startLabel = "第 12 拍起",
            desc = "最具爆發力與即興互動的慶典曲式（Fiesta）。傳統由鐘面頂端第 12 拍強音起拍，常見赫雷斯（Jerez）切分重音。",
            variations = listOf(
                PaloVariation(
                    name = "赫雷斯現代風 (12 - 3 - 7 - 8 - 10)",
                    steps = make12ClockSteps(12, mapOf(12 to 3, 3 to 2, 7 to 2, 8 to 2, 10 to 2))
                ),
                PaloVariation(
                    name = "傳統重音 (12 - 3 - 6 - 8 - 10)",
                    steps = make12ClockSteps(12, mapOf(12 to 3, 3 to 2, 6 to 2, 8 to 2, 10 to 2))
                ),
                PaloVariation(
                    name = "10 拍收尾留白 (Cierre en 10)",
                    steps = make12ClockSteps(12, mapOf(12 to 3, 3 to 2, 7 to 2, 8 to 2, 10 to 3, 11 to 0))
                ),
                PaloVariation(
                    name = "6 拍對稱擊掌 (A Dos: 12 - 3 - 6 - 9)",
                    steps = make12ClockSteps(12, mapOf(12 to 3, 3 to 2, 6 to 2, 9 to 2))
                )
            )
        ),
        Palo(
            id = "alegrias",
            name = "Alegrías",
            zhName = "喜悅調",
            family = PaloFamily.TWELVE,
            badge = "12 拍",
            stepsPerBeat = 1,
            defaultBpm = 138,
            minRecBpm = 118,
            maxRecBpm = 162,
            defaultContratiempo = true,
            startLabel = "第 1 拍起",
            desc = "源自海港加的斯（Cádiz）的明快大調曲式。與 Soleá 共享十二拍重音結構，搭配反拍擊掌更顯輕盈奔放。",
            variations = listOf(
                PaloVariation(
                    name = "加的斯標準律動 (3 - 6 - 8 - 10 - 12)",
                    steps = make12ClockSteps(1, mapOf(3 to 2, 6 to 2, 8 to 2, 10 to 2, 12 to 3))
                ),
                PaloVariation(
                    name = "舞段收尾 (Llamada 10 拍止)",
                    steps = make12ClockSteps(
                        1,
                        mapOf(1 to 2, 2 to 2, 3 to 2, 6 to 2, 8 to 2, 10 to 3, 11 to 0, 12 to 0)
                    )
                )
            )
        ),
        Palo(
            id = "solea_por_bulerias",
            name = "Soleá por Bulerías",
            zhName = "中快板孤獨調",
            family = PaloFamily.TWELVE,
            badge = "12 拍",
            stepsPerBeat = 1,
            defaultBpm = 146,
            minRecBpm = 125,
            maxRecBpm = 168,
            defaultContratiempo = true,
            startLabel = "第 1 拍起",
            desc = "兼具 Soleá 的厚重感與 Bulerías 的推進律動，速度適中且溝槽感（Groove）極強，是練習十二拍掌握度的絕佳曲式。",
            variations = listOf(
                PaloVariation(
                    name = "現代切分律動 (3 - 7 - 8 - 10 - 12)",
                    steps = make12ClockSteps(1, mapOf(3 to 2, 7 to 2, 8 to 2, 10 to 2, 12 to 3))
                ),
                PaloVariation(
                    name = "經典重音 (3 - 6 - 8 - 10 - 12)",
                    steps = make12ClockSteps(1, mapOf(3 to 2, 6 to 2, 8 to 2, 10 to 2, 12 to 3))
                )
            )
        ),
        Palo(
            id = "seguiriya",
            name = "Seguiriya",
            zhName = "悲歌調",
            family = PaloFamily.TWELVE,
            badge = "5 重音 / 12 細分",
            stepsPerBeat = 1,
            defaultBpm = 124,
            minRecBpm = 100,
            maxRecBpm = 148,
            defaultContratiempo = false,
            startLabel = "鐘面 8 起 (五拍骨架)",
            desc = "最深沉悲愴的曲式。在十二拍鐘面上從 8 起算（8 - 10 - 12 - 3 - 6），形成「短-短-長-長-短」（2+2+3+3+2）的五拍骨架。",
            variations = listOf(
                PaloVariation(
                    name = "傳統五拍骨架 (一8 · 二10 · 三12 · 四3 · 五6)",
                    steps = make12ClockSteps(
                        8,
                        mapOf(8 to 3, 10 to 2, 12 to 2, 3 to 2, 6 to 2),
                        mapOf(8 to "一", 10 to "二", 12 to "三", 3 to "四", 6 to "五")
                    )
                ),
                PaloVariation(
                    name = "純五重音留白 (僅敲擊 5 主拍)",
                    steps = make12ClockSteps(
                        8,
                        mapOf(
                            8 to 3, 9 to 0, 10 to 2, 11 to 0, 12 to 2, 1 to 0,
                            2 to 0, 3 to 2, 4 to 0, 5 to 0, 6 to 2, 7 to 0
                        ),
                        mapOf(8 to "一", 10 to "二", 12 to "三", 3 to "四", 6 to "五")
                    )
                )
            )
        ),
        Palo(
            id = "guajiras",
            name = "Guajiras",
            zhName = "古巴風情調",
            family = PaloFamily.TWELVE,
            badge = "3/4 + 6/8",
            stepsPerBeat = 1,
            defaultBpm = 154,
            minRecBpm = 132,
            maxRecBpm = 176,
            defaultContratiempo = false,
            startLabel = "第 12 拍起",
            desc = "往返殖民時期古巴與西班牙的曲式（Cantes de Ida y Vuelta），以前半 3/4（12-2-4）與後半 6/8（6-9）交錯的複合律動聞名。",
            variations = listOf(
                PaloVariation(
                    name = "傳統鐘面起拍 (12 - 2 - 4 | 6 - 9)",
                    steps = make12ClockSteps(12, mapOf(12 to 3, 2 to 2, 4 to 2, 6 to 2, 9 to 2))
                ),
                PaloVariation(
                    name = "6/8 + 3/4 先行數法 (1 - 4 | 7 - 9 - 11)",
                    steps = make12ClockSteps(1, mapOf(1 to 3, 4 to 2, 7 to 2, 9 to 2, 11 to 2))
                )
            )
        ),
        Palo(
            id = "tangos",
            name = "Tangos",
            zhName = "佛朗明哥探戈",
            family = PaloFamily.BINARY,
            badge = "4/4 拍",
            stepsPerBeat = 2,
            defaultBpm = 124,
            minRecBpm = 108,
            maxRecBpm = 152,
            defaultContratiempo = false,
            startLabel = "4 拍 (含反拍細分)",
            desc = "極具感染力的四拍二元曲式。重音常強調第 2、3、4 拍並搭配第 2 拍後半的反拍掌聲，第 1 拍則作為低音鼓錨點或留白。",
            variations = listOf(
                PaloVariation(
                    name = "經典擊掌與木箱鼓 (1 錨點 · 2& 切分)",
                    steps = makeBinary8Steps(listOf(3, 0, 2, 2, 2, 0, 2, 0))
                ),
                PaloVariation(
                    name = "傳統第 1 拍留白 ((1) - 2 - 3 - 4)",
                    steps = makeBinary8Steps(listOf(0, 1, 2, 1, 2, 0, 3, 0))
                ),
                PaloVariation(
                    name = "穩健四正拍基礎 (1 - 2 - 3 - 4)",
                    steps = makeBinary8Steps(listOf(3, 1, 2, 1, 2, 1, 2, 1))
                )
            )
        ),
        Palo(
            id = "tientos",
            name = "Tientos",
            zhName = "慢板探戈",
            family = PaloFamily.BINARY,
            badge = "4/4 拍",
            stepsPerBeat = 2,
            defaultBpm = 82,
            minRecBpm = 68,
            maxRecBpm = 96,
            defaultContratiempo = false,
            startLabel = "4 拍慢板",
            desc = "與 Tangos 同源但莊重深沉的慢板四拍曲式，富有戲劇張力與優雅的切分呼吸空間，常在尾段加速轉入 Tangos。",
            variations = listOf(
                PaloVariation(
                    name = "經典切分慢板 (1 - 2& - 3 - 4)",
                    steps = makeBinary8Steps(listOf(3, 1, 2, 2, 2, 1, 2, 0))
                ),
                PaloVariation(
                    name = "第 1 拍留白呼吸 ((1) - & - 2 - 3 - 4)",
                    steps = makeBinary8Steps(listOf(0, 2, 2, 1, 2, 0, 3, 0))
                )
            )
        ),
        Palo(
            id = "rumba",
            name = "Rumba Flamenca",
            zhName = "佛朗明哥倫巴",
            family = PaloFamily.BINARY,
            badge = "4/4 (3+3+2)",
            stepsPerBeat = 2,
            defaultBpm = 132,
            minRecBpm = 112,
            maxRecBpm = 162,
            defaultContratiempo = false,
            startLabel = "4 拍 Tresillo",
            desc = "熱情奔放的吉普賽倫巴（如 Gipsy Kings 風格），核心為八分音符「3 + 3 + 2」（第 1 拍、第 2 拍反拍、第 4 拍）重音律動。",
            variations = listOf(
                PaloVariation(
                    name = "經典 3+3+2 倫巴重音 (1 · 2& · 4)",
                    steps = makeBinary8Steps(listOf(3, 1, 1, 2, 1, 1, 2, 1))
                ),
                PaloVariation(
                    name = "派對雙反拍推進 (含反拍強擊掌)",
                    steps = makeBinary8Steps(listOf(3, 1, 0, 2, 1, 2, 2, 1))
                )
            )
        ),
        Palo(
            id = "fandangos",
            name = "Fandangos de Huelva",
            zhName = "韋爾瓦方丹戈",
            family = PaloFamily.TERNARY,
            badge = "3/4 拍",
            stepsPerBeat = 2,
            defaultBpm = 136,
            minRecBpm = 116,
            maxRecBpm = 160,
            defaultContratiempo = false,
            startLabel = "3 拍三元律動",
            desc = "安達魯西亞韋爾瓦省代表性的三拍子曲式，重音鮮明落在第 1 拍，常結合第 2 拍反拍與第 3 拍形成靈動推進感。",
            variations = listOf(
                PaloVariation(
                    name = "韋爾瓦傳統擊掌 (1 - 2 - 2& - 3)",
                    steps = makeTernary6Steps(listOf(3, 0, 2, 1, 2, 0))
                ),
                PaloVariation(
                    name = "反拍切分型 (1 - 2& - 3)",
                    steps = makeTernary6Steps(listOf(3, 0, 0, 2, 2, 0))
                ),
                PaloVariation(
                    name = "基礎三拍 (1 - 2 - 3)",
                    steps = makeTernary6Steps(listOf(3, 1, 2, 1, 2, 1))
                )
            )
        ),
        Palo(
            id = "sevillanas",
            name = "Sevillanas",
            zhName = "塞維亞納斯舞曲",
            family = PaloFamily.TERNARY,
            badge = "3/4 拍",
            stepsPerBeat = 2,
            defaultBpm = 132,
            minRecBpm = 115,
            maxRecBpm = 152,
            defaultContratiempo = false,
            startLabel = "3 拍春會舞曲",
            desc = "塞維亞春會（Feria de Abril）必跳的雙人民俗佛朗明哥舞曲。招牌擊掌為「1 — 2反拍 — 3」（PAM · pa-PAM）。",
            variations = listOf(
                PaloVariation(
                    name = "經典春會擊掌 (1 · 2& · 3)",
                    steps = makeTernary6Steps(listOf(3, 0, 0, 2, 2, 0))
                ),
                PaloVariation(
                    name = "飽滿伴奏律動 (含正拍輕墊音)",
                    steps = makeTernary6Steps(listOf(3, 0, 1, 2, 2, 1))
                )
            )
        )
    )

    fun tempoCharacter(bpm: Int): String = when {
        bpm < 76 -> "極慢深沉 (Lento)"
        bpm < 105 -> "莊重慢板 (Solemne)"
        bpm < 140 -> "穩健中板 (Compás Medio)"
        bpm < 180 -> "輕快活潑 (Aire Vivo)"
        bpm < 225 -> "慶典快板 (Fiesta)"
        else -> "極速炫技 (Vértigo)"
    }
}
