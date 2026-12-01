package com.maison.dining.data

/**
 * 首次启动时的示例数据：48 道菜 + 1 位会员。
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
        ),
        /* ---------------- 前菜 · 新增 ---------------- */
        Dish(
            id = "s5", name = "香煎鹅肝配无花果", nameEn = "Foie Gras Poêlé",
            category = Categories.STARTER, price = 168,
            description = "厚切鹅肝两面煎脆，配无花果酱与布里欧修。",
            detail = "鹅肝切 1.5 厘米厚，只用盐和胡椒调味，铸铁锅大火两面各煎 40 秒。\n外壳焦脆、里面还是奶油状，配无花果酱的酸甜解腻，布里欧修吸走多余的油脂。\n建议配一杯苏玳甜白，甜配油脂是法餐里最经典的一组。",
            tags = "含脂肪肝,奶制品", imageAsset = "dishes/foieGras.jpg"
        ),
        Dish(
            id = "s6", name = "烟熏三文鱼塔", nameEn = "Tartare de Saumon Fumé",
            category = Categories.STARTER, price = 138,
            description = "苏格兰三文鱼冷熏后手切，配莳萝奶油与酸豆。",
            detail = "三文鱼冷熏 12 小时，只取中段，手切成 3 毫米的小丁，保留口感。\n拌莳萝、柠檬皮屑和一点第戎芥末，用圆模压成塔状，顶上放酸豆和鱼子。\n温度控制在 8℃ 左右上桌，配烤过的酸种面包片一起吃。",
            tags = "生食,含海鲜", imageAsset = "dishes/salmonTartare.jpg"
        ),

        /* ---------------- 主菜 · 新增 ---------------- */
        Dish(
            id = "m5", name = "勃艮第红酒炖牛肉", nameEn = "Bœuf Bourguignon",
            category = Categories.MAIN, price = 298,
            description = "牛肋条与勃艮第红酒慢炖三小时，配小洋葱与蘑菇。",
            detail = "牛肋条先煎上色，再用勃艮第黑皮诺、小牛高汤和番茄膏一起炖。\n小火三个小时，肉纤维一压就散，酱汁收到能挂勺，最后加入炒香的小洋葱和蘑菇。\n配土豆泥或乡村面包，把酱汁蘸干净才算吃完。",
            tags = "含酒精,温热", imageAsset = "dishes/bourguignon.jpg"
        ),
        Dish(
            id = "m6", name = "香草烤羊排", nameEn = "Carré d'Agneau",
            category = Categories.MAIN, price = 368,
            description = "新西兰羔羊排裹香草烤至五分，配迷迭香汁。",
            detail = "整扇羔羊排先低温慢烤，出炉前裹上欧芹、百里香、蒜末和面包糠压成的香草脆壳。\n再回炉两分钟上色，静置五分钟切开，肉心保持粉红。\n迷迭香汁用羊骨和红酒收浓，配烤时蔬一起上。",
            tags = "温热,羊肉", imageAsset = "dishes/lambRack.jpg"
        ),
        Dish(
            id = "m7", name = "马赛鱼汤", nameEn = "Bouillabaisse",
            category = Categories.MAIN, price = 258,
            description = "五种海鱼与时蔬同煮，配蒜香面包与藏红花蛋黄酱。",
            detail = "用岩鱼、鲂鱼、海鳗等五种鱼，加上番茄、茴香和橙皮，滚煮 40 分钟。\n汤色橙红透亮，藏红花的香气最先出来，接着是茴香的清甜。\n配烤过的蒜香面包和一块 rouille 蛋黄酱，抹在面包上再蘸汤。",
            tags = "含海鲜,温热", imageAsset = "dishes/bouillabaisse.jpg"
        ),
        Dish(
            id = "m8", name = "香草黄油焗蜗牛", nameEn = "Escargots à la Bourguignonne",
            category = Categories.MAIN, price = 148,
            description = "勃艮第蜗牛配欧芹蒜香黄油，焗到黄油起泡。",
            detail = "蜗牛提前用香草高汤煮软，回填蜗牛壳，塞满欧芹、大蒜和黄油打的香草黄油。\n高温焗到黄油冒泡、表面微焦，趁烫上桌。\n用配套的小叉取出蜗牛，剩下的黄油别浪费，蘸面包最好吃。",
            tags = "含贝类,含奶制品", imageAsset = "dishes/escargot.jpg"
        ),
        Dish(
            id = "m9", name = "牛肝菌烩饭", nameEn = "Risotto aux Cèpes",
            category = Categories.MAIN, price = 208,
            description = "卡纳罗利米慢烩牛肝菌，出锅拌帕玛森与黄油。",
            detail = "卡纳罗利米先用干白炒香，再一勺一勺加牛肝菌高汤，边加边搅 18 分钟。\n牛肝菌单独煎香后拌进去，保住菌子的香气和嚼劲。\n出锅前关火拌黄油和帕玛森，米饭要能「流动」，盘子放平会自然摊开。",
            tags = "素食,含奶制品", imageAsset = "dishes/risotto.jpg"
        ),

        /* ---------------- 牛排 · 新增 ---------------- */
        Dish(
            id = "k5", name = "惠灵顿牛排", nameEn = "Bœuf Wellington",
            category = Categories.STEAK, price = 588,
            description = "菲力包蘑菇泥与火腿，酥皮烤至金黄，现切现上。",
            detail = "整条菲力先煎封四面，抹上第戎芥末，裹一层炒干的蘑菇泥和帕尔马火腿。\n外面包酥皮，刷蛋液进烤箱，烤好后静置十分钟再切。\n切开能看到酥皮、火腿、蘑菇泥和粉红牛肉四层，配黑松露汁。需提前 30 分钟预订。",
            tags = "招牌,需预订", imageAsset = "dishes/wellington.jpg", signature = true
        ),

        /* ---------------- 甜品 · 新增 ---------------- */
        Dish(
            id = "d4", name = "焦糖布丁", nameEn = "Crème Brûlée",
            category = Categories.DESSERT, price = 68,
            description = "香草籽蛋奶烤凝，上桌前现烧一层脆焦糖。",
            detail = "马达加斯加香草籽刮进蛋奶液，低温水浴烤到刚好凝固，冷藏四小时。\n上桌前撒一层细砂糖，用喷枪烧成琥珀色的脆壳，敲开时能听到清脆的一声。\n脆壳和冰凉的内芯一起吃，温度差是这道甜点的重点。",
            tags = "含奶制品,含蛋", imageAsset = "dishes/cremeBrulee.jpg"
        ),
        Dish(
            id = "d5", name = "大马尼尔舒芙蕾", nameEn = "Soufflé au Grand Marnier",
            category = Categories.DESSERT, price = 78,
            description = "现烤舒芙蕾，橙酒香气，出炉后三分钟内最佳。",
            detail = "蛋白霜打到硬性发泡，拌入卡仕达酱和大马尼尔橙酒，装入烤盅抹平边缘。\n烤 12 分钟，只靠蛋白撑起高度，出炉后会慢慢回落，所以要马上吃。\n外层微脆、里面湿润，橙酒的香气在热气里最明显。",
            tags = "含酒精,含蛋,现烤", imageAsset = "dishes/souffle.jpg"
        ),
        Dish(
            id = "d6", name = "柠檬塔", nameEn = "Tarte au Citron",
            category = Categories.DESSERT, price = 62,
            description = "手擀酥塔皮配西西里柠檬凝乳，表面轻烧。",
            detail = "塔皮用手擀黄油酥皮，盲烤到浅金色，冷却后填入柠檬凝乳。\n凝乳用西西里柠檬的皮和汁，酸度明亮但不刺，表面撒糖再轻烧出焦斑。\n配一勺无糖打发鲜奶油，酸和奶香一起入口。",
            tags = "含奶制品,含麸质", imageAsset = "dishes/lemonTart.jpg"
        ),

        /* ---------------- 饮品 · 新增 ---------------- */
        Dish(
            id = "w4", name = "手冲耶加雪菲", nameEn = "Café Yirgacheffe",
            category = Categories.DRINK, price = 58,
            description = "埃塞俄比亚水洗豆手冲，柑橘与茉莉花香。",
            detail = "埃塞俄比亚耶加雪菲水洗豆，中浅烘焙，研磨后静置 30 秒再冲。\n92℃ 水温、三段注水，总时长控制在两分半，花香和柑橘酸最清楚。\n建议餐后单独喝，不要加糖加奶，才喝得到产区本来的味道。",
            tags = "含咖啡因,餐后", imageAsset = "dishes/pourOver.jpg"
        ),
        Dish(
            id = "w5", name = "法式 75", nameEn = "French 75",
            category = Categories.DRINK, price = 98,
            description = "金酒、柠檬与香槟，气泡细密，适合开场。",
            detail = "金酒、鲜榨柠檬汁和糖浆摇匀后滤入香槟杯，再补满干型起泡酒。\n柠檬皮的香气先出来，接着是金酒的杜松子和气泡的轻盈。\n酒精度不低但入口很顺，适合作为开场第一杯，配前菜和生蚝都好。",
            tags = "含酒精,气泡", imageAsset = "dishes/negroni.jpg"
        ),
        Dish(
            id = "w6", name = "无酒精莫吉托", nameEn = "Mojito Sans Alcool",
            category = Categories.DRINK, price = 68,
            description = "青柠、薄荷与苏打，清爽无酒精，随时可点。",
            detail = "青柠角与薄荷叶轻压出香气，加一点糖浆和碎冰，补满苏打水。\n薄荷不要压太狠，压碎了会苦，只要叶子边缘的油释放出来就够。\n全程无酒精，餐中配油腻的主菜最合适，开车也能安心喝。",
            tags = "无酒精,含薄荷", imageAsset = "dishes/mojito.jpg"
        ),
        Dish(
            id = "m10", name = "香草黄油烤鸡", nameEn = "Poulet Rôti aux Herbes",
            category = Categories.MAIN, price = 228,
            description = "整只童子鸡抹香草黄油烤制，配烤时蔬与鸡汁。",
            detail = "童子鸡用盐、百里香和柠檬腌一夜，皮下塞香草黄油，烤到皮脆肉嫩。\n中途多次淋汁，让表皮均匀上色，出炉静置十分钟再切。\n鸡汁用烤盘里的精华加白葡萄酒收浓，配烤胡萝卜和土豆一起上。",
            tags = "温热,含奶制品", imageAsset = "dishes/roastChicken.jpg"
        ),
        Dish(
            id = "m11", name = "香煎多宝鱼", nameEn = "Turbot Rôti",
            category = Categories.MAIN, price = 328,
            description = "多宝鱼柳带骨煎至金黄，配柠檬黄油与时蔬。",
            detail = "多宝鱼取整块带骨鱼柳，鱼皮朝下用重物压着煎，皮脆肉嫩不卷边。\n出锅前加黄油、柠檬汁和一点刺山柑，把锅里的汁淋在鱼上。\n配季节时蔬，鱼骨可以留着做第二天的鱼汤。",
            tags = "含海鲜,含奶制品", imageAsset = "dishes/turbot.jpg"
        ),
        Dish(
            id = "m12", name = "红酒炖鸡", nameEn = "Coq au Vin",
            category = Categories.MAIN, price = 248,
            description = "公鸡块与勃艮第红酒慢炖，配培根与蘑菇。",
            detail = "公鸡切块后用红酒、香草束腌一夜，第二天取出煎上色。\n回到红酒里小火炖一个半小时，最后加煎过的培根、蘑菇和小洋葱。\n酱汁收到浓稠挂勺，配土豆泥或面包，是勃艮第最家常的一道。",
            tags = "含酒精,温热", imageAsset = "dishes/coqAuVin.jpg"
        ),
        Dish(
            id = "m13", name = "松露土豆泥", nameEn = "Purée à la Truffe",
            category = Categories.MAIN, price = 168,
            description = "法国土豆泥拌黄油与奶油，刨黑松露片。",
            detail = "用拉特土豆（Ratte）蒸熟后过筛两次，只用压泥器，不能用料理机打。\n拌入大量冷黄油和热奶油，搅到能拉出丝滑的纹路。\n上桌前刨几片新鲜黑松露，靠余温把香气逼出来。",
            tags = "素食,含奶制品", imageAsset = "dishes/truffleMash.jpg"
        ),
        Dish(
            id = "m14", name = "油封鸭腿", nameEn = "Confit de Canard",
            category = Categories.MAIN, price = 268,
            description = "鸭腿用鸭油低温油封，皮煎到酥脆。",
            detail = "鸭腿用粗盐、蒜和百里香腌 12 小时，洗净后浸在鸭油里 85℃ 慢煮 2.5 小时。\n冷却后连油一起存放，出餐前把皮朝下煎到金黄酥脆。\n配烤土豆和一点醋渍小洋葱，解腻又提味。",
            tags = "温热,鸭肉", imageAsset = "dishes/confitDuck.jpg"
        ),
        Dish(
            id = "m15", name = "蒜香黄油大虾", nameEn = "Gambas à l'Ail",
            category = Categories.MAIN, price = 288,
            description = "大虾用蒜片黄油煎香，配少量欧芹与柠檬。",
            detail = "大虾开背去肠，虾头留着炼油，虾身用高温快速煎到变色。\n下蒜片和黄油，让虾肉在蒜香里再滚一圈，出锅撒欧芹碎。\n配柠檬角和酸种面包，面包蘸剩下的蒜香黄油最好吃。",
            tags = "含海鲜,含奶制品", imageAsset = "dishes/prawns.jpg"
        ),
        Dish(
            id = "m16", name = "羊肚菌烩鸡", nameEn = "Poulet aux Morilles",
            category = Categories.MAIN, price = 318,
            description = "鸡腿肉与干羊肚菌同烩，奶油白酒收汁。",
            detail = "干羊肚菌提前用温水泡发，泡菌水沉淀后留下做羹底。\n鸡腿肉煎上色，加白葡萄酒和菌水一起小火烩 40 分钟。\n最后加淡奶油和黄油，把汁收到能挂勺，菌香是这道菜的主角。",
            tags = "含奶制品,温热", imageAsset = "dishes/morelChicken.jpg"
        ),
        Dish(
            id = "m17", name = "蟹肉焗烤", nameEn = "Gratin de Crabe",
            category = Categories.MAIN, price = 248,
            description = "蟹肉与奶油白汁同焗，表面金黄香脆。",
            detail = "梭子蟹蒸熟拆肉，只取蟹身，保留完整的蟹肉纹理。\n白汁用奶油、面粉和一点蟹壳熬的高汤调成，拌入蟹肉装入焗碗。\n表面撒面包糠和帕玛森，焗到金黄起泡即可，趁烫吃。",
            tags = "含海鲜,含奶制品", imageAsset = "dishes/crabGratin.jpg"
        ),
        /* ---------------- 主菜 · 素食 ---------------- */
        Dish(
            id = "m18", name = "普罗旺斯炖菜", nameEn = "Ratatouille",
            category = Categories.MAIN, price = 168,
            description = "茄子、西葫芦与番茄切片叠烤，配罗勒油。",
            detail = "茄子、西葫芦、黄番茄、红番茄分别切 3 毫米薄片，一层层叠进烤盘。\n底下铺番茄洋葱酱，表面刷橄榄油和百里香，160℃ 烤 50 分钟。\n出炉淋罗勒油，冷吃热吃都行，配酸种面包最合适。",
            tags = "素食,含橄榄油", imageAsset = "dishes/ratatouille.jpg"
        ),
        Dish(
            id = "m19", name = "蔬菜千层", nameEn = "Lasagnes de Légumes",
            category = Categories.MAIN, price = 188,
            description = "手工面皮与烤时蔬层层叠起，白汁与帕玛森同焗。",
            detail = "手工鸡蛋面皮擀薄，和烤过的西葫芦、菠菜、蘑菇交替叠五层。\n每层之间抹白汁、撒帕玛森，最上面再厚厚铺一层芝士。\n200℃ 焗 25 分钟到表面金黄，静置十分钟再切，切面才整齐。",
            tags = "素食,含奶制品,含麸质", imageAsset = "dishes/vegLasagna.jpg"
        ),
        Dish(
            id = "m20", name = "菠菜乳清饺子", nameEn = "Ravioli Ricotta-Épinards",
            category = Categories.MAIN, price = 178,
            description = "手工包菠菜与里科塔，配焦化黄油与鼠尾草。",
            detail = "里科塔沥干水分，和焯过切碎的菠菜、帕玛森拌成馅。\n面皮包好后下盐水煮 2 分钟，捞出直接进黄油锅。\n黄油煮到微微发褐，下鼠尾草叶炸香，浇在饺子上，撒坚果碎。",
            tags = "素食,含奶制品,含蛋", imageAsset = "dishes/ravioli.jpg"
        ),
        Dish(
            id = "m21", name = "南瓜玉棋", nameEn = "Gnocchi de Potiron",
            category = Categories.MAIN, price = 168,
            description = "南瓜与土豆做的玉棋，配鼠尾草黄油与水瓜柳。",
            detail = "烤熟的贝贝南瓜压泥，与土豆泥、面粉和蛋黄揉成不粘手的面团。\n搓成小枕状在叉背上压出纹路，煮到浮起即可捞出。\n用鼠尾草黄油煎到边缘微焦，加水瓜柳和帕玛森，酸甜解腻。",
            tags = "素食,含奶制品,含蛋", imageAsset = "dishes/gnocchi.jpg"
        ),
        Dish(
            id = "m22", name = "烤花椰菜排", nameEn = "Chou-fleur Rôti",
            category = Categories.MAIN, price = 148,
            description = "整块花椰菜厚切烤到焦边，配坚果酱汁。",
            detail = "整颗花椰菜切两指厚的「排」，抹橄榄油、盐和孜然，切面朝下煎上色。\n再进烤箱 200℃ 烤 20 分钟，边缘焦糖化、内里还是脆嫩。\n配烤榛子打成的酱汁和一点欧芹碎，是全素里最像主菜的一道。",
            tags = "素食,含坚果", imageAsset = "dishes/cauliflowerSteak.jpg"
        ),
        Dish(
            id = "m23", name = "土豆千层", nameEn = "Gratin Dauphinois",
            category = Categories.MAIN, price = 128,
            description = "土豆薄片与奶油焗到金黄，传统多菲内做法。",
            detail = "土豆切 2 毫米薄片，与牛奶、蒜和百里香小火煮 10 分钟。\n装入烤盘，倒上淡奶油，表面撒格吕耶尔芝士。\n170℃ 焗 45 分钟，出炉静置十五分钟，切块才不会散。",
            tags = "素食,含奶制品", imageAsset = "dishes/potatoGratin.jpg"
        ),
        Dish(
            id = "m24", name = "香草烤什锦菌", nameEn = "Champignons Rôtis",
            category = Categories.MAIN, price = 158,
            description = "四种菌菇与百里香同烤，配蒜香欧芹黄油。",
            detail = "口蘑、杏鲍菇、鸡油菌和香菇切块，先用干锅煸出水汽。\n加橄榄油、百里香和蒜瓣，220℃ 烤 15 分钟到边缘焦香。\n出锅拌欧芹黄油，趁热吃，配烤面包或意面都行。",
            tags = "素食,含奶制品", imageAsset = "dishes/roastedMushrooms.jpg"
        ),
        Dish(
            id = "m25", name = "法式蔬菜挞", nameEn = "Tarte aux Légumes",
            category = Categories.MAIN, price = 138,
            description = "酥皮上铺烤时蔬与山羊奶酪，配芝麻菜。",
            detail = "酥皮盲烤到半熟，抹一层第戎芥末和山羊奶酪。\n铺上烤过的西葫芦、彩椒和樱桃番茄，撒百里香再烤 15 分钟。\n出炉放一把芝麻菜，淋初榨橄榄油，配一杯干白很搭。",
            tags = "素食,含奶制品,含麸质", imageAsset = "dishes/vegTart.jpg"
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
