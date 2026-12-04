package com.maison.dining.data

/**
 * 门店桌位方案：订座时按大/中/小桌显示余位。
 * 单店桌数固定，真实项目里应来自后台配置。
 */
object TablePlan {

    data class Kind(
        val key: String,
        val label: String,
        val seats: Int,
        val total: Int,
        val hint: String
    )

    val kinds = listOf(
        Kind("small", "小桌", 2, 6, "1–2 人"),
        Kind("medium", "中桌", 4, 5, "3–4 人"),
        Kind("large", "大桌", 8, 3, "5–8 人")
    )

    /** 人数落在哪一档桌位。 */
    fun kindFor(guests: Int): Kind = when {
        guests <= 2 -> kinds[0]
        guests <= 4 -> kinds[1]
        else -> kinds[2]
    }

    /** 把一条订座记录归到某一档。 */
    fun kindOf(guests: Int): String = kindFor(guests).key
}
