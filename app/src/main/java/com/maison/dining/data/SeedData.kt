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
            detail = "来自布列塔尼贝隆河口以南的岩礁海域，每日凌晨采捕后冷链直送，抵店不超过 36 小时。\n开壳后只淋一点红酒醋汁、挤半滴柠檬，海水咸鲜与榛果尾韵一起留在舌根。\n建议作为第一道，配干型香槟或气泡水，把味蕾彻底打开。",
            tags = "生食,含海鲜,招牌", imageAsset = "dishes/oysters.jpg", signature = true
        ),
        Dish(
            id = "s2", name = "番茄布拉塔", nameEn = "Burrata & Tomate",
            category = Categories.STARTER, price = 128,
            description = "传家宝番茄与手工布拉塔，罗勒油点缀。",
            detail = "布拉塔每天上午由厨房现拆，外层马苏里拉锁住内里的凝乳与淡奶油。\n配三种颜色的传家宝番茄，只撒海盐、现磨黑胡椒和罗勒油。\n切开时奶油会自然流出，趁凉吃最能体会它的柔软与清甜。",
            tags = "素食,奶制品", imageAsset = "dishes/salad.jpg"
        ),
        Dish(
            id = "s3", name = "南瓜丝绒汤", nameEn = "Velouté de Potiron",
            category = Categories.STARTER, price = 88,
            description = "南瓜慢烤后打成丝绒质地，配香烤南瓜籽。",
            detail = "贝贝南瓜带皮慢烤 90 分钟，烤到边缘焦糖化，再与鸡高汤一起打成细泥。\n过筛两次，质地像丝绒一样顺滑，表面点几滴南瓜籽油、撒上烤南瓜籽。\n温度控制在 65℃ 左右，入口温热不烫，适合作为秋冬季的开场。",
            tags = "素食,温热", imageAsset = "dishes/soup.jpg"
        ),
        Dish(
            id = "s4", name = "酸种面包篮", nameEn = "Pain au Levain",
            category = Categories.STARTER, price = 48,
            description = "每日现烤酸种面包，配手工发酵黄油。",
            detail = "天然酵种每日喂养，低温发酵 18 小时，进炉前割包、喷蒸汽。\n外壳薄脆，内里湿润带蜂窝，麦香里有一点乳酸的回甘。\n配自制发酵黄油，黄油里拌了海盐和少许蜂蜜，抹厚一点更好吃。",
            tags = "现烤,含麸质", imageAsset = "dishes/bread.jpg"
        ),

        /* ---------------- 主菜 ---------------- */
        Dish(
            id = "m1", name = "黄油浸龙虾", nameEn = "Homard au Beurre",
            category = Categories.MAIN, price = 398,
            description = "布列塔尼蓝龙虾慢煮，藏红花海鲜泡沫。",
            detail = "选用布列塔尼蓝龙虾，一斤出头的规格肉质最甜。\n整只低温慢煮后拆壳，用澄清黄油反复浇淋，把汁水锁在里面。\n垫一层藏红花海鲜泡沫，龙虾钳肉单独摆在最上面，第一口就能吃到。",
            tags = "含海鲜,主厨推荐", imageAsset = "dishes/lobster.jpg", signature = true
        ),
        Dish(
            id = "m2", name = "香煎鸭胸", nameEn = "Magret de Canard",
            category = Categories.MAIN, price = 268,
            description = "樱桃红醋汁，欧防风泥，鸭皮脆如焦糖。",
            detail = "露杰鸭胸提前 3 天风干熟成，皮面划十字纹，冷锅下锅慢慢逼出油脂。\n皮脆如焦糖，肉心保持 55℃ 的七分熟，切面是均匀的玫瑰色。\n配樱桃红醋汁和欧防风泥，酸甜解腻，也把鸭肉的野味收住。",
            tags = "禽类,七分熟", imageAsset = "dishes/duck.jpg"
        ),
        Dish(
            id = "m3", name = "黑松露手切面", nameEn = "Tagliatelle à la Truffe",
            category = Categories.MAIN, price = 288,
            description = "当日手切面，桌边现刨黑松露。",
            detail = "面团只用蛋黄和 00 号粉，醒足 4 小时后手工切成宽面。\n煮到 al dente，与黄油、帕玛森在锅里快速乳化，酱汁裹住每一根面。\n上桌前推到桌边现刨黑松露薄片，热气一烘，香气立刻散开。",
            tags = "素食可选,桌边服务", imageAsset = "dishes/trufflePasta.jpg", signature = true
        ),
        Dish(
            id = "m4", name = "北海道扇贝", nameEn = "Saint-Jacques de Hokkaido",
            category = Categories.MAIN, price = 246,
            description = "香煎带子配花椰菜奶霜与鱼子酱。",
            detail = "北海道宗谷海峡的野生扇贝，只取柱肉，厚度接近 3 厘米。\n高温铸铁锅两面各煎 45 秒，形成薄薄一层焦壳，中心保持半透明。\n底下铺花椰菜奶霜，顶上点一勺鱼子酱，咸鲜与奶香叠在一起。",
            tags = "含海鲜,含鱼子酱", imageAsset = "dishes/frenchPlate.jpg"
        ),

        /* ---------------- 牛排 ---------------- */
        Dish(
            id = "k1", name = "A5 和牛西冷", nameEn = "Wagyu A5 Sirloin",
            category = Categories.STEAK, price = 688,
            description = "A5 和牛西冷 150g，炭火直烤，仅佐海盐。",
            detail = "A5 等级、BMS 10 以上的西冷，切 150g，油花纹理细密如雪。\n炭火直烤到表面微焦，中心三分熟，只佐海盐和一点现磨山葵。\n油脂香气很重，建议两到三人分食，配一杯单宁柔和的干红。",
            tags = "和牛,三人分食建议,招牌", imageAsset = "dishes/wagyu.jpg", signature = true
        ),
        Dish(
            id = "k2", name = "干式熟成战斧牛排", nameEn = "Tomahawk Dry-Aged 45 Days",
            category = Categories.STEAK, price = 988,
            description = "45 天干式熟成战斧，1.2kg，双人份。",
            detail = "整块战斧在熟成柜里吊 45 天，水分蒸发约 20%，风味更集中。\n1.2kg 带骨上桌，炭火先封边再进烤箱，静置 8 分钟后桌边分切。\n骨边的肉最香，建议先切给同桌的长辈或主宾。",
            tags = "双人份,45天熟成,桌边分切", imageAsset = "dishes/tomahawk.jpg", signature = true
        ),
        Dish(
            id = "k3", name = "菲力配黑松露汁", nameEn = "Filet de Bœuf",
            category = Categories.STEAK, price = 468,
            description = "240g 牛菲力，佩里戈黑松露汁。",
            detail = "牛菲力取中段 240g，几乎不含筋膜，是整头牛最嫩的位置。\n铸铁锅两面煎上色，再进烤箱 4 分钟，中心保持五分熟。\n淋佩里戈黑松露熬的汁，酱汁收得稠，能稳稳挂在肉上。",
            tags = "低脂,柔嫩", imageAsset = "dishes/frenchPlate.jpg"
        ),
        Dish(
            id = "k4", name = "干式熟成西冷", nameEn = "Sirloin Dry-Aged",
            category = Categories.STEAK, price = 528,
            description = "300g 西冷，边缘脂肪焦香是精华。",
            detail = "300g 西冷熟成 28 天，外层修净，保留一圈乳白的油边。\n油边煎到焦脆是这道菜的精华，切的时候记得带上一小块。\n配海盐和芥末籽就够了，不需要多余的酱汁。",
            tags = "经典,油脂丰富", imageAsset = "dishes/wagyu.jpg"
        ),

        /* ---------------- 甜品 ---------------- */
        Dish(
            id = "d1", name = "金箔巧克力塔", nameEn = "Tarte au Chocolat",
            category = Categories.DESSERT, price = 138,
            description = "70% 黑巧慕斯塔，覆盆子酱，食用金箔。",
            detail = "塔壳用可可粉和杏仁粉烤成，薄而脆，切开有清脆的一声。\n内馅是 70% 黑巧甘纳许，冷藏定型后刨上巧克力屑、贴一片食用金箔。\n旁边配覆盆子酱，酸度刚好压住巧克力的厚重。",
            tags = "含奶,招牌", imageAsset = "dishes/dessert.jpg", signature = true
        ),
        Dish(
            id = "d2", name = "法式芝士拼盘", nameEn = "Plateau de Fromages",
            category = Categories.DESSERT, price = 168,
            description = "孔泰、布里、洛克福三款芝士，配蜂蜜与无花果。",
            detail = "孔泰 24 个月、布里、洛克福蓝纹，三款按由淡到浓的顺序摆盘。\n配蜂蜜、无花果酱、核桃和几片酸种面包，用小刀切着分享。\n建议从布里开始、最后吃蓝纹，配一杯甜酒或波特收尾。",
            tags = "奶制品,分享", imageAsset = "dishes/cheese.jpg"
        ),
        Dish(
            id = "d3", name = "餐后迷你甜点", nameEn = "Mignardises",
            category = Categories.DESSERT, price = 68,
            description = "三款当日手作小点，配浓缩咖啡。",
            detail = "每日现做的三款小点：柠檬挞、可露丽、覆盆子软糖。\n一口一个的分量，配一小杯浓缩咖啡，苦味把甜收得干干净净。\n放在最后上，给整顿饭一个轻一点的收尾。",
            tags = "含咖啡因", imageAsset = "dishes/teaCoffee.jpg"
        ),

        /* ---------------- 饮品 ---------------- */
        Dish(
            id = "w1", name = "勃艮第黑皮诺", nameEn = "Bourgogne Pinot Noir",
            category = Categories.DRINK, price = 168,
            description = "单杯 150ml。红果香气，单宁细腻。",
            detail = "勃艮第大区级黑皮诺，单杯 150ml，饮用温度 14℃ 左右。\n红樱桃和覆盆子的香气，单宁细、酸度明亮，配禽类和菌菇最合适。\n开瓶后静置 20 分钟再上，香气会更舒展。",
            tags = "含酒精,单杯", imageAsset = "dishes/wine.jpg"
        ),
        Dish(
            id = "w2", name = "MAISON 特调", nameEn = "Signature Cocktail",
            category = Categories.DRINK, price = 138,
            description = "金酒、洋甘菊、柚子，杯口橙皮烟熏。",
            detail = "店内原创配方：金酒为基底，加洋甘菊浸渍液与新鲜柚子汁。\n上桌前用橙皮在杯口擦一圈并点燃烟熏，杯口留一点苦橙的香。\n酒精度不高，适合作为开场第一杯，或者配前菜。",
            tags = "含酒精,店内原创", imageAsset = "dishes/cocktail.jpg", signature = true
        ),
        Dish(
            id = "w3", name = "单一麦芽威士忌", nameEn = "Single Malt Whisky",
            category = Categories.DRINK, price = 198,
            description = "12 年斯佩塞产区，配手切冰球。",
            detail = "12 年斯佩塞产区单一麦芽，果香与花蜜为主调，泥煤气息很轻。\n纯饮配手切冰球，冰球融化慢，能把酒精度一点点放下来。\n建议餐后上，配一小块黑巧克力。",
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
