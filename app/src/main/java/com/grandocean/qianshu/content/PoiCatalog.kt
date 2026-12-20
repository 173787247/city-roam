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
        PoiEntry(
            "湖畔村落",
            "马达加斯加 · 2025-03-18",
            "船停在湖湾，四周是山；甲板上的乘客和远处的帆船都在 360° 里。",
            "mada-lake",
        ),
        PoiEntry(
            "泥地推车",
            "马达加斯加 · 2025-03-20",
            "车陷进红土，周围的人围上来推；这是路上最真实的一段奇遇。",
            "mada-mud",
        ),
        PoiEntry(
            "红色村庄",
            "马达加斯加 · 2025-03-20",
            "红土、老房子和广场，抬头是云，四周是日常。",
            "mada-village",
        ),
        PoiEntry(
            "红土路",
            "马达加斯加 · 2025-03-21",
            "云影压着山脊，红土路伸向远方。",
            "mada-road",
        ),
        PoiEntry(
            "林间土路",
            "马达加斯加 · 2025-03-22",
            "树影、红泥和一条窄路，像刚开进去的时候。",
            "mada-path",
        ),
        PoiEntry(
            "山谷推车",
            "马达加斯加 · 2025-03-21",
            "车骑在红土坡上，人从两边围上来，一起把车推过去。",
            "mada-push",
        ),
        PoiEntry(
            "村口修车",
            "马达加斯加 · 2025-03-20",
            "村口的车和人，停下来处理小毛病。",
            "mada-fix",
        ),
        PoiEntry(
            "林荫大道",
            "马达加斯加 · 2025-03-23",
            "大树夹道，红土路伸向村子。",
            "mada-avenue",
        ),
    )

fun poiByScene(sceneId: String): PoiEntry? = poiCatalog.firstOrNull { it.sceneId == sceneId }
