package com.grandocean.qianshu.content

/**
 * 地点目录：柏林六处实拍地点。
 *
 * 只写「站在这里能看到什么」和拍摄信息，不写历史考据、不写未核实的数字。
 */
data class PoiEntry(
    val name: String,
    val area: String,
    val note: String,
    /** 对应 PanoScene.id */
    val sceneId: String,
)

val poiCatalog =
    listOf(
        PoiEntry(
            "勃兰登堡门",
            "巴黎广场",
            "新古典主义城门，柏林最认得出的地标。站在门下往上看，12 根柱子排成一排。",
            "door",
        ),
        PoiEntry(
            "歌德碑",
            "蒂尔加滕公园",
            "公园里的一块纪念碑。同一天拍了晨、午两个时段，光不一样，地还是那块地。",
            "tier-b",
        ),
        PoiEntry(
            "查理检查站",
            "弗里德里希大街",
            "冷战时期最有名的过境点。街口还立着岗亭与标牌，四周是普通街景。",
            "checkpoint",
        ),
        PoiEntry(
            "东边画廊",
            "施普雷河畔",
            "柏林墙现存最长的一段。墙面是一整排壁画，走到跟前才看出尺度。",
            "gallery",
        ),
        PoiEntry(
            "Seydlitzstraße",
            "夏洛滕堡区",
            "一条普通的柏林街道。用来说明：不光地标能站进去，日常街景也可以。",
            "street",
        ),
        PoiEntry(
            "圣米歇尔山 · 堤道",
            "法国 · 诺曼底",
            "退潮时和陆地相连的长堤，尽头是修道院；两侧全是潮滩。",
            "sjm-010",
        ),
        PoiEntry(
            "圣米歇尔山 · 远景",
            "法国 · 诺曼底",
            "从堤道回望整座岛：尖顶、城墙、滩涂。",
            "sjm-008",
        ),
        PoiEntry(
            "圣米歇尔山 · 院墙外",
            "法国 · 诺曼底",
            "院墙外的石台，脚下直接就是滩涂；能看到游客沿墙排队。",
            "sjm-005",
        ),
        PoiEntry(
            "圣米歇尔山 · 另一侧",
            "法国 · 诺曼底",
            "同一条堤道的另一个方向，回望来路。",
            "sjm-011",
        ),
        PoiEntry(
            "夏洛滕堡宫前院",
            "夏洛滕堡区",
            "柏林现存最大的普鲁士宫殿。前院中轴对称，绕一圈是完整的 360°。",
            "charlottenburg",
        ),
    )

fun poiByScene(sceneId: String): PoiEntry? = poiCatalog.firstOrNull { it.sceneId == sceneId }
