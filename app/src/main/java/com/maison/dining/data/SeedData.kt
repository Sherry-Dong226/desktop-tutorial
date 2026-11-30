package com.maison.dining.data

/**
 * 首次启动时的示例数据：18 道菜 + 1 位会员。
 * 之后所有数据都来自 Room 数据库，可增删改，不再是硬编码界面。
 * imageAsset 指向 assets/images 下的本地菜品图，离线也能显示。
 */
object SeedData {

    fun dishes(): List<Dish> = listOf(
        /* ---------------- 前菜 ---------------- */
        Dish(
            id = "s1", name = "布列塔尼生蚝", nameEn = "Huîtres de Bretagne",
            category = Categories.STARTER, price = 188,
            description = "每日空运布列塔尼生蚝，佐红酒醋汁与柠檬。",
            tags = "生食,含海鲜,招牌", imageAsset = "dishes/oysters.jpg", signature = true
        ),
        Dish(
            id = "s2", name = "番茄布拉塔", nameEn = "Burrata & Tomate",
            category = Categories.STARTER, price = 128,
            description = "传家宝番茄与手工布拉塔，罗勒油点缀。",
            tags = "素食,奶制品", imageAsset = "dishes/salad.jpg"
        ),
        Dish(
            id = "s3", name = "南瓜丝绒汤", nameEn = "Velouté de Potiron",
            category = Categories.STARTER, price = 88,
            description = "南瓜慢烤后打成丝绒质地，配香烤南瓜籽。",
            tags = "素食,温热", imageAsset = "dishes/soup.jpg"
        ),
        Dish(
            id = "s4", name = "酸种面包篮", nameEn = "Pain au Levain",
            category = Categories.STARTER, price = 48,
            description = "每日现烤酸种面包，配手工发酵黄油。",
            tags = "现烤,含麸质", imageAsset = "dishes/bread.jpg"
        ),

        /* ---------------- 主菜 ---------------- */
        Dish(
            id = "m1", name = "黄油浸龙虾", nameEn = "Homard au Beurre",
            category = Categories.MAIN, price = 398,
            description = "布列塔尼蓝龙虾慢煮，藏红花海鲜泡沫。",
            tags = "含海鲜,主厨推荐", imageAsset = "dishes/lobster.jpg", signature = true
        ),
        Dish(
            id = "m2", name = "香煎鸭胸", nameEn = "Magret de Canard",
            category = Categories.MAIN, price = 268,
            description = "樱桃红醋汁，欧防风泥，鸭皮脆如焦糖。",
            tags = "禽类,七分熟", imageAsset = "dishes/duck.jpg"
        ),
        Dish(
            id = "m3", name = "黑松露手切面", nameEn = "Tagliatelle à la Truffe",
            category = Categories.MAIN, price = 288,
            description = "当日手切面，桌边现刨黑松露。",
            tags = "素食可选,桌边服务", imageAsset = "dishes/trufflePasta.jpg", signature = true
        ),
        Dish(
            id = "m4", name = "北海道扇贝", nameEn = "Saint-Jacques de Hokkaido",
            category = Categories.MAIN, price = 246,
            description = "香煎带子配花椰菜奶霜与鱼子酱。",
            tags = "含海鲜,含鱼子酱", imageAsset = "dishes/frenchPlate.jpg"
        ),

        /* ---------------- 牛排 ---------------- */
        Dish(
            id = "k1", name = "A5 和牛西冷", nameEn = "Wagyu A5 Sirloin",
            category = Categories.STEAK, price = 688,
            description = "A5 和牛西冷 150g，炭火直烤，仅佐海盐。",
            tags = "和牛,三人分食建议,招牌", imageAsset = "dishes/wagyu.jpg", signature = true
        ),
        Dish(
            id = "k2", name = "干式熟成战斧牛排", nameEn = "Tomahawk Dry-Aged 45 Days",
            category = Categories.STEAK, price = 988,
            description = "45 天干式熟成战斧，1.2kg，双人份。",
            tags = "双人份,45天熟成,桌边分切", imageAsset = "dishes/tomahawk.jpg", signature = true
        ),
        Dish(
            id = "k3", name = "菲力配黑松露汁", nameEn = "Filet de Bœuf",
            category = Categories.STEAK, price = 468,
            description = "240g 牛菲力，佩里戈黑松露汁。",
            tags = "低脂,柔嫩", imageAsset = "dishes/frenchPlate.jpg"
        ),
        Dish(
            id = "k4", name = "干式熟成西冷", nameEn = "Sirloin Dry-Aged",
            category = Categories.STEAK, price = 528,
            description = "300g 西冷，边缘脂肪焦香是精华。",
            tags = "经典,油脂丰富", imageAsset = "dishes/wagyu.jpg"
        ),

        /* ---------------- 甜品 ---------------- */
        Dish(
            id = "d1", name = "金箔巧克力塔", nameEn = "Tarte au Chocolat",
            category = Categories.DESSERT, price = 138,
            description = "70% 黑巧慕斯塔，覆盆子酱，食用金箔。",
            tags = "含奶,招牌", imageAsset = "dishes/dessert.jpg", signature = true
        ),
        Dish(
            id = "d2", name = "法式芝士拼盘", nameEn = "Plateau de Fromages",
            category = Categories.DESSERT, price = 168,
            description = "孔泰、布里、洛克福三款芝士，配蜂蜜与无花果。",
            tags = "奶制品,分享", imageAsset = "dishes/cheese.jpg"
        ),
        Dish(
            id = "d3", name = "餐后迷你甜点", nameEn = "Mignardises",
            category = Categories.DESSERT, price = 68,
            description = "三款当日手作小点，配浓缩咖啡。",
            tags = "含咖啡因", imageAsset = "dishes/teaCoffee.jpg"
        ),

        /* ---------------- 饮品 ---------------- */
        Dish(
            id = "w1", name = "勃艮第黑皮诺", nameEn = "Bourgogne Pinot Noir",
            category = Categories.DRINK, price = 168,
            description = "单杯 150ml。红果香气，单宁细腻。",
            tags = "含酒精,单杯", imageAsset = "dishes/wine.jpg"
        ),
        Dish(
            id = "w2", name = "MAISON 特调", nameEn = "Signature Cocktail",
            category = Categories.DRINK, price = 138,
            description = "金酒、洋甘菊、柚子，杯口橙皮烟熏。",
            tags = "含酒精,店内原创", imageAsset = "dishes/cocktail.jpg", signature = true
        ),
        Dish(
            id = "w3", name = "单一麦芽威士忌", nameEn = "Single Malt Whisky",
            category = Categories.DRINK, price = 198,
            description = "12 年斯佩塞产区，配手切冰球。",
            tags = "含酒精,餐后", imageAsset = "dishes/whisky.jpg"
        )
    )

    fun member(): Member = Member(
        id = 1,
        name = "董馨然",
        phone = "138 0000 8866",
        points = 1280,
        totalSpend = 12800,
        joinedAt = System.currentTimeMillis()
    )
}
