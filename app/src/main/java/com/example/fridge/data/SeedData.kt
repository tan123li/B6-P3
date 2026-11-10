package com.example.fridge.data

import com.example.fridge.data.model.MealType
import com.example.fridge.data.model.Recipe

/**
 * 预置的家常菜谱种子数据，首次启动时写入 Room。
 * 食材名就是库存里常用的通用名（比如"猪肉"而不是"猪里脊"），
 * 推荐算法才能在用户添加食材后匹配上。
 * 共 62 道，分早餐、午餐、晚餐、全天四个餐段，含 8 道水果菜品。
 */
object SeedData {

    val recipes = listOf(

        // ========== 早餐（8 道） ==========
        Recipe(
            name = "番茄鸡蛋面", desc = "十分钟搞定的暖心汤面",
            steps = "1. 番茄炒出汁加水煮开\n2. 下面条煮3分钟\n3. 淋入蛋液搅成蛋花\n4. 加盐调味即可",
            requiredIngredients = "番茄、鸡蛋、面条", cookMinutes = 15, mealType = MealType.BREAKFAST.name
        ),
        Recipe(
            name = "蛋炒饭", desc = "隔夜米饭的最佳归宿",
            steps = "1. 鸡蛋炒熟盛出\n2. 下米饭炒散\n3. 倒回鸡蛋，加盐和少许生抽\n4. 大火翻炒均匀即可",
            requiredIngredients = "米饭、鸡蛋", cookMinutes = 10, mealType = MealType.BREAKFAST.name
        ),
        Recipe(
            name = "葱油拌面", desc = "香喷喷的快手早餐面",
            steps = "1. 面条煮熟捞入碗中\n2. 淋上热油爆香的葱花和生抽\n3. 加少许盐，趁热拌匀即可",
            requiredIngredients = "面条、小葱、生抽", cookMinutes = 10, mealType = MealType.BREAKFAST.name
        ),
        Recipe(
            name = "皮蛋瘦肉粥", desc = "软糯咸香的经典早餐",
            steps = "1. 大米加水煮开后转小火\n2. 加入切成丁的皮蛋和肉末\n3. 煮40分钟至米粒开花\n4. 出锅前加少许盐和小葱",
            requiredIngredients = "米饭、皮蛋、猪肉、小葱", cookMinutes = 45, mealType = MealType.BREAKFAST.name
        ),
        Recipe(
            name = "青菜鸡蛋面", desc = "简单清爽的家常汤面",
            steps = "1. 水开下面条煮2分钟\n2. 加入青菜和鸡蛋\n3. 加盐和少许生抽调味\n4. 煮至面熟出锅",
            requiredIngredients = "面条、青菜、鸡蛋", cookMinutes = 10, mealType = MealType.BREAKFAST.name
        ),
        Recipe(
            name = "火腿煎蛋饭", desc = "饱腹感十足的快手早餐",
            steps = "1. 热锅煎火腿片至边缘微焦\n2. 另起锅煎一个单面蛋\n3. 盖在米饭上淋少许生抽\n4. 可撒葱花增色",
            requiredIngredients = "米饭、火腿肠、鸡蛋", cookMinutes = 10, mealType = MealType.BREAKFAST.name
        ),
        Recipe(
            name = "牛奶燕麦粥", desc = "营养又低脂的健康早餐",
            steps = "1. 牛奶加热至微沸\n2. 加入燕麦片搅拌均匀\n3. 小火煮3-5分钟至浓稠\n4. 可加少许白糖调味",
            requiredIngredients = "燕麦、牛奶", cookMinutes = 8, mealType = MealType.BREAKFAST.name
        ),
        Recipe(
            name = "蒜蓉面包配炒蛋", desc = "西式风的营养早餐",
            steps = "1. 面包片抹上蒜末橄榄油烤5分钟\n2. 鸡蛋加少许牛奶打散\n3. 小火滑炒至半凝固\n4. 配烤面包片一起吃",
            requiredIngredients = "面包、鸡蛋、大蒜", cookMinutes = 12, mealType = MealType.BREAKFAST.name
        ),

        // ========== 午餐（24 道） ==========
        Recipe(
            name = "番茄炒蛋", desc = "国民家常菜，酸甜开胃",
            steps = "1. 鸡蛋打散，番茄切块\n2. 热油先把鸡蛋炒至八分熟盛出\n3. 下番茄炒出汁，加半勺糖\n4. 倒回鸡蛋翻炒均匀即可",
            requiredIngredients = "番茄、鸡蛋", cookMinutes = 10, mealType = MealType.LUNCH.name
        ),
        Recipe(
            name = "青椒土豆丝", desc = "脆爽下饭的经典素菜",
            steps = "1. 土豆切细丝泡水去淀粉，青椒切丝\n2. 热油下土豆丝大火快炒\n3. 加青椒丝、盐、少许醋\n4. 翻炒均匀出锅",
            requiredIngredients = "土豆、青椒", cookMinutes = 15, mealType = MealType.LUNCH.name
        ),
        Recipe(
            name = "麻婆豆腐", desc = "麻辣鲜香的川菜代表",
            steps = "1. 豆腐切块焯水备用\n2. 炒香牛肉末和豆瓣酱\n3. 加水烧开下豆腐煮3分钟\n4. 水淀粉勾芡，撒花椒粉出锅",
            requiredIngredients = "豆腐、牛肉、豆瓣酱", cookMinutes = 20, mealType = MealType.LUNCH.name
        ),
        Recipe(
            name = "黄瓜炒火腿", desc = "清爽快手的家常小炒",
            steps = "1. 黄瓜、火腿肠切片\n2. 热油先炒火腿片\n3. 下黄瓜片大火快炒\n4. 加盐调味即可",
            requiredIngredients = "黄瓜、火腿肠", cookMinutes = 10, mealType = MealType.LUNCH.name
        ),
        Recipe(
            name = "醋溜白菜", desc = "酸辣脆爽的下饭素菜",
            steps = "1. 白菜帮切片，叶切段分开\n2. 热油爆香干辣椒和蒜\n3. 先下白菜帮炒软再加菜叶\n4. 淋醋、加盐，翻炒均匀",
            requiredIngredients = "白菜、醋、干辣椒、大蒜", cookMinutes = 12, mealType = MealType.LUNCH.name
        ),
        Recipe(
            name = "鱼香肉丝", desc = "经典川菜，咸甜酸辣",
            steps = "1. 猪肉丝用生抽淀粉抓匀\n2. 热油滑炒肉丝至变色盛出\n3. 炒香木耳、胡萝卜、青椒丝\n4. 倒回肉丝，加鱼香汁翻炒",
            requiredIngredients = "猪肉、木耳、胡萝卜、青椒", cookMinutes = 20, mealType = MealType.LUNCH.name
        ),
        Recipe(
            name = "宫保鸡丁", desc = "咸鲜微辣的川菜名菜",
            steps = "1. 鸡胸肉切丁用生抽淀粉抓匀\n2. 热油爆香干辣椒段和花椒\n3. 下鸡丁滑炒至变色\n4. 加花生米，淋入宫保汁翻炒",
            requiredIngredients = "鸡胸肉、花生米、干辣椒", cookMinutes = 20, mealType = MealType.LUNCH.name
        ),
        Recipe(
            name = "红烧肉", desc = "入口即化的经典硬菜",
            steps = "1. 五花肉焯水后切块\n2. 少油小火煎至两面微黄\n3. 加冰糖炒出糖色，加生抽老抽\n4. 加水没过肉，小火炖45分钟收汁",
            requiredIngredients = "五花肉、冰糖、生抽", cookMinutes = 60, mealType = MealType.LUNCH.name
        ),
        Recipe(
            name = "地三鲜", desc = "东北家常三蔬合一",
            steps = "1. 茄子、土豆切滚刀块，青椒切块\n2. 少油煎茄子和土豆至表面微焦\n3. 爆香蒜末，回锅加青椒大火快炒\n4. 加盐和生抽出锅",
            requiredIngredients = "茄子、土豆、青椒", cookMinutes = 20, mealType = MealType.LUNCH.name
        ),
        Recipe(
            name = "木须肉", desc = "蛋香菜肉一应俱全",
            steps = "1. 鸡蛋炒熟盛出\n2. 滑炒猪肉片至变色\n3. 加黄瓜片和木耳翻炒\n4. 倒回鸡蛋，加盐生抽翻炒",
            requiredIngredients = "猪肉、鸡蛋、黄瓜、木耳", cookMinutes = 15, mealType = MealType.LUNCH.name
        ),
        Recipe(
            name = "红烧排骨", desc = "咸香浓郁的家常硬菜",
            steps = "1. 排骨焯水去血沫\n2. 少油煎至两面金黄\n3. 加冰糖生抽老抽翻炒上色\n4. 加水小火炖50分钟收汁",
            requiredIngredients = "排骨、冰糖、生抽", cookMinutes = 60, mealType = MealType.LUNCH.name
        ),
        Recipe(
            name = "冬瓜烧肉", desc = "汤鲜味美夏日必吃",
            steps = "1. 五花肉焯水切薄片\n2. 少油炒香五花肉\n3. 加冬瓜块和姜片翻炒\n4. 加水炖20分钟至冬瓜透明",
            requiredIngredients = "冬瓜、猪肉、生姜", cookMinutes = 35, mealType = MealType.LUNCH.name
        ),
        Recipe(
            name = "红烧豆腐", desc = "咸香入味的素食下饭",
            steps = "1. 豆腐切块焯水备用\n2. 少油煎至表面金黄\n3. 加生抽老抽和糖炒香\n4. 加水烧3分钟勾芡收汁",
            requiredIngredients = "豆腐、生抽", cookMinutes = 15, mealType = MealType.LUNCH.name
        ),
        Recipe(
            name = "干煸四季豆", desc = "香辣爽脆的下饭神器",
            steps = "1. 四季豆掰段热油煸至微焦\n2. 加肉末和豆瓣酱炒香\n3. 加干辣椒和花椒翻炒\n4. 加盐和少许糖调味",
            requiredIngredients = "四季豆、猪肉、豆瓣酱", cookMinutes = 20, mealType = MealType.LUNCH.name
        ),
        Recipe(
            name = "青椒回锅肉", desc = "香辣浓郁的经典川菜",
            steps = "1. 五花肉煮到七分熟切薄片\n2. 少油小火逼出油脂\n3. 加豆瓣酱炒香\n4. 下青椒片大火翻炒",
            requiredIngredients = "五花肉、青椒、豆瓣酱", cookMinutes = 25, mealType = MealType.LUNCH.name
        ),
        Recipe(
            name = "蒜蓉娃娃菜", desc = "清爽鲜香的快手素菜",
            steps = "1. 娃娃菜纵切四瓣焯水1分钟\n2. 摆入盘中\n3. 蒜末热油爆香淋在菜上\n4. 加少许生抽提鲜",
            requiredIngredients = "娃娃菜、大蒜", cookMinutes = 10, mealType = MealType.LUNCH.name
        ),
        Recipe(
            name = "酸辣土豆丝", desc = "酸辣开胃的经典素菜",
            steps = "1. 土豆切细丝泡水去淀粉\n2. 热油爆香干辣椒段\n3. 下土豆丝大火快炒\n4. 淋醋加盐翻炒均匀",
            requiredIngredients = "土豆、醋、干辣椒", cookMinutes = 15, mealType = MealType.LUNCH.name
        ),
        Recipe(
            name = "番茄炖牛腩", desc = "软烂浓郁的炖菜",
            steps = "1. 牛腩焯水切块\n2. 炒糖色下牛腩翻炒上色\n3. 加番茄块和水炖40分钟\n4. 下土豆块再炖20分钟",
            requiredIngredients = "牛肉、番茄、土豆", cookMinutes = 75, mealType = MealType.LUNCH.name
        ),
        Recipe(
            name = "蒸蛋羹", desc = "嫩滑如布丁的快手菜",
            steps = "1. 鸡蛋打散加1.5倍温水\n2. 过筛两次去除泡沫\n3. 水开后上锅蒸8-10分钟\n4. 出锅淋生抽和少许香油",
            requiredIngredients = "鸡蛋、生抽", cookMinutes = 15, mealType = MealType.LUNCH.name
        ),
        Recipe(
            name = "紫菜蛋花汤", desc = "5 分钟搞定的快手汤",
            steps = "1. 水烧开下紫菜煮1分钟\n2. 淋入打散的鸡蛋形成蛋花\n3. 加盐和少许生抽调味\n4. 滴香油出锅",
            requiredIngredients = "紫菜、鸡蛋", cookMinutes = 5, mealType = MealType.LUNCH.name
        ),
        Recipe(
            name = "番茄豆腐汤", desc = "酸甜开胃的家常汤",
            steps = "1. 番茄炒出汁加水烧开\n2. 下豆腐块煮3分钟\n3. 淋入蛋液搅成蛋花\n4. 加盐调味即可",
            requiredIngredients = "番茄、豆腐、鸡蛋", cookMinutes = 10, mealType = MealType.LUNCH.name
        ),
        Recipe(
            name = "青椒皮蛋", desc = "香辣开胃的凉拌菜",
            steps = "1. 皮蛋剥壳切瓣装盘\n2. 青椒切丁加蒜末\n3. 淋热油激发香味\n4. 加生抽、醋、少许盐淋在皮蛋上",
            requiredIngredients = "皮蛋、青椒、大蒜、醋", cookMinutes = 10, mealType = MealType.LUNCH.name
        ),
        Recipe(
            name = "芹菜炒肉", desc = "清香爽脆的家常小炒",
            steps = "1. 芹菜切段焯水30秒\n2. 猪肉丝用生抽淀粉抓匀\n3. 热油滑炒肉丝至变色\n4. 下芹菜大火翻炒加盐",
            requiredIngredients = "芹菜、猪肉", cookMinutes = 15, mealType = MealType.LUNCH.name
        ),
        Recipe(
            name = "萝卜干炒肉", desc = "咸香下饭的怀旧菜",
            steps = "1. 萝卜干泡软挤干水切段\n2. 猪肉丝滑炒至变色盛出\n3. 下萝卜干炒出香味\n4. 倒回肉丝加生抽翻炒",
            requiredIngredients = "萝卜干、猪肉", cookMinutes = 15, mealType = MealType.LUNCH.name
        ),

        // ========== 晚餐（18 道） ==========
        Recipe(
            name = "可乐鸡翅", desc = "甜咸入味，零失败硬菜",
            steps = "1. 鸡翅两面划刀，冷水下锅焯一下\n2. 少油煎至两面金黄\n3. 倒入可乐没过鸡翅，加生抽\n4. 中小火收汁到浓稠即可",
            requiredIngredients = "鸡翅、可乐", cookMinutes = 30, mealType = MealType.DINNER.name
        ),
        Recipe(
            name = "蒜蓉西兰花", desc = "清爽快手素菜",
            steps = "1. 西兰花掰小朵焯水1分钟\n2. 热油爆香蒜蓉\n3. 下西兰花大火翻炒\n4. 加盐调味出锅",
            requiredIngredients = "西兰花、大蒜", cookMinutes = 10, mealType = MealType.DINNER.name
        ),
        Recipe(
            name = "红烧茄子", desc = "软糯入味的下饭神器",
            steps = "1. 茄子切滚刀块，盐腌10分钟挤水\n2. 热油煎至表面微黄\n3. 加蒜末、生抽、少许糖和水\n4. 焖3分钟收汁出锅",
            requiredIngredients = "茄子、大蒜、生抽", cookMinutes = 20, mealType = MealType.DINNER.name
        ),
        Recipe(
            name = "土豆炖牛肉", desc = "软烂浓郁的炖菜",
            steps = "1. 牛肉切块焯水\n2. 炒糖色下牛肉翻炒上色\n3. 加水、生抽炖40分钟\n4. 下土豆、胡萝卜、洋葱再炖20分钟",
            requiredIngredients = "牛肉、土豆、胡萝卜、洋葱", cookMinutes = 70, mealType = MealType.DINNER.name
        ),
        Recipe(
            name = "洋葱炒牛肉", desc = "滑嫩下饭的家常炒菜",
            steps = "1. 牛肉逆纹切片，加生抽淀粉抓匀\n2. 热油滑炒牛肉至变色盛出\n3. 下洋葱炒软\n4. 倒回牛肉，加盐翻炒均匀",
            requiredIngredients = "牛肉、洋葱", cookMinutes = 15, mealType = MealType.DINNER.name
        ),
        Recipe(
            name = "清蒸鲈鱼", desc = "鲜嫩爽滑的宴客菜",
            steps = "1. 鲈鱼处理干净，两面划刀\n2. 身上铺姜片和葱段\n3. 水开后上锅蒸8分钟\n4. 倒掉水，淋热油和蒸鱼豉油",
            requiredIngredients = "鲈鱼、生姜、大葱", cookMinutes = 15, mealType = MealType.DINNER.name
        ),
        Recipe(
            name = "水煮鱼片", desc = "麻辣鲜香的川菜代表",
            steps = "1. 鱼肉切片用盐淀粉抓匀腌制\n2. 豆芽焯水垫底\n3. 热油爆香干辣椒花椒和豆瓣酱\n4. 加水煮鱼片3分钟倒在豆芽上",
            requiredIngredients = "鱼肉、豆芽、干辣椒、豆瓣酱", cookMinutes = 25, mealType = MealType.DINNER.name
        ),
        Recipe(
            name = "酸菜鱼", desc = "酸辣入味的川菜经典",
            steps = "1. 鱼片切片腌制15分钟\n2. 鱼骨煎香加水煮开\n3. 下酸菜煮3分钟\n4. 最后下鱼片煮2分钟出锅",
            requiredIngredients = "鱼肉、酸菜", cookMinutes = 25, mealType = MealType.DINNER.name
        ),
        Recipe(
            name = "清蒸大闸蟹", desc = "原汁原味的秋日美味",
            steps = "1. 大闸蟹用小刷子洗净\n2. 腹部朝上摆入蒸锅\n3. 身上铺姜片\n4. 水开后蒸15分钟即可",
            requiredIngredients = "大闸蟹、生姜", cookMinutes = 20, mealType = MealType.DINNER.name
        ),
        Recipe(
            name = "蒜蓉粉丝虾", desc = "鲜香弹牙的宴客菜",
            steps = "1. 粉丝泡软铺在盘底\n2. 虾开背去虾线摆好\n3. 蒜末热油爆香淋在虾上\n4. 水开后蒸8分钟出锅",
            requiredIngredients = "虾、粉丝、大蒜", cookMinutes = 20, mealType = MealType.DINNER.name
        ),
        Recipe(
            name = "苦瓜酿肉", desc = "清火又下饭的特色菜",
            steps = "1. 苦瓜切段去瓤焯水\n2. 猪肉末加葱姜盐生抽搅匀\n3. 塞入苦瓜段摆盘中\n4. 水开后蒸10分钟勾芡",
            requiredIngredients = "苦瓜、猪肉", cookMinutes = 25, mealType = MealType.DINNER.name
        ),
        Recipe(
            name = "蒜泥白肉", desc = "香辣浓郁的川菜凉菜",
            steps = "1. 五花肉加姜葱煮熟捞出\n2. 冷藏后切薄片摆盘\n3. 蒜末用热油爆香\n4. 加生抽、醋、辣椒油淋在肉上",
            requiredIngredients = "五花肉、大蒜、醋", cookMinutes = 30, mealType = MealType.DINNER.name
        ),
        Recipe(
            name = "韭菜炒鸡蛋", desc = "香气扑鼻的家常快炒",
            steps = "1. 韭菜切段洗净\n2. 鸡蛋打散加盐\n3. 热油下蛋液炒至半凝固\n4. 下韭菜大火快炒加盐",
            requiredIngredients = "韭菜、鸡蛋", cookMinutes = 8, mealType = MealType.DINNER.name
        ),
        Recipe(
            name = "蒜苗炒肉", desc = "咸香下饭的应季菜",
            steps = "1. 蒜苗切段，猪肉切丝\n2. 肉丝用生抽淀粉抓匀\n3. 热油滑炒肉丝至变色\n4. 下蒜苗大火翻炒加盐",
            requiredIngredients = "蒜苗、猪肉", cookMinutes = 15, mealType = MealType.DINNER.name
        ),
        Recipe(
            name = "蒜薹炒肉", desc = "清脆爽口的家常小炒",
            steps = "1. 蒜薹切段，猪肉切片\n2. 肉片滑炒至变色盛出\n3. 下蒜薹大火快炒\n4. 倒回肉片加盐生抽翻炒",
            requiredIngredients = "蒜薹、猪肉", cookMinutes = 15, mealType = MealType.DINNER.name
        ),
        Recipe(
            name = "香煎三文鱼", desc = "低脂高蛋白西餐风",
            steps = "1. 三文鱼块用盐和黑胡椒腌制10分钟\n2. 平底锅放少许黄油中火煎\n3. 每面煎3-4分钟至金黄\n4. 挤柠檬汁即可",
            requiredIngredients = "三文鱼、柠檬、黑胡椒", cookMinutes = 20, mealType = MealType.DINNER.name
        ),
        Recipe(
            name = "茄子肉末煲", desc = "香气浓郁的家常煲仔",
            steps = "1. 茄子切条煎软\n2. 炒香猪肉末和豆瓣酱\n3. 茄子肉末和蒜末一起入煲\n4. 加水焖5分钟收汁",
            requiredIngredients = "茄子、猪肉、大蒜、豆瓣酱", cookMinutes = 25, mealType = MealType.DINNER.name
        ),
        Recipe(
            name = "红烧鸡翅根", desc = "外皮焦香内里鲜嫩",
            steps = "1. 鸡翅根焯水洗干净\n2. 少油煎至两面金黄\n3. 加生抽冰糖少许醋\n4. 加水小火炖20分钟收汁",
            requiredIngredients = "鸡翅、冰糖、生抽", cookMinutes = 35, mealType = MealType.DINNER.name
        ),

        // ========== 全天（4 道） ==========
        Recipe(
            name = "香煎鸡胸肉", desc = "低脂高蛋白的健身餐",
            steps = "1. 鸡胸肉用刀背拍松，盐和黑胡椒腌15分钟\n2. 平底锅少油中小火煎\n3. 每面煎4分钟\n4. 静置2分钟切块",
            requiredIngredients = "鸡胸肉、黑胡椒", cookMinutes = 20, mealType = MealType.ANY.name
        ),
        Recipe(
            name = "蔬菜沙拉", desc = "清爽低卡的健康餐",
            steps = "1. 生菜撕片洗净沥干\n2. 番茄黄瓜切块\n3. 可以加烤鸡胸肉丝\n4. 淋沙拉酱拌匀即可",
            requiredIngredients = "生菜、番茄、黄瓜", cookMinutes = 10, mealType = MealType.ANY.name
        ),
        Recipe(
            name = "凉拌黄瓜", desc = "酸辣脆爽的万能凉菜",
            steps = "1. 黄瓜拍碎切段\n2. 蒜切末，小米椒切段\n3. 淋热油激发香味\n4. 加生抽、醋、少许盐拌匀",
            requiredIngredients = "黄瓜、大蒜、醋", cookMinutes = 10, mealType = MealType.ANY.name
        ),
        Recipe(
            name = "白灼虾", desc = "原汁原味的快手菜",
            steps = "1. 水烧开加姜片和葱段\n2. 下虾煮2-3分钟变红即可\n3. 捞出过冰水保持弹脆\n4. 蘸姜醋汁吃",
            requiredIngredients = "虾、生姜", cookMinutes = 10, mealType = MealType.ANY.name
        ),

        // ========== 水果餐（8 道，以早餐/全天为主） ==========
        Recipe(
            name = "香蕉燕麦杯", desc = "免开火的能量早餐",
            steps = "1. 香蕉压成泥\n2. 拌入燕麦和牛奶\n3. 冷藏一晚或静置10分钟\n4. 表面撒坚果碎即可",
            requiredIngredients = "香蕉、燕麦、牛奶", cookMinutes = 5, mealType = MealType.BREAKFAST.name
        ),
        Recipe(
            name = "苹果鸡蛋饼", desc = "果香清甜的快手饼",
            steps = "1. 苹果擦细丝\n2. 加鸡蛋和面粉搅成糊\n3. 平底锅少油小火煎\n4. 两面金黄即可出锅",
            requiredIngredients = "苹果、鸡蛋、面粉", cookMinutes = 12, mealType = MealType.BREAKFAST.name
        ),
        Recipe(
            name = "酸奶水果捞", desc = "颜值与营养并存的轻食",
            steps = "1. 苹果、香蕉、草莓切小块\n2. 倒入酸奶拌匀\n3. 可加燕麦或坚果增加口感",
            requiredIngredients = "酸奶、苹果、香蕉、草莓", cookMinutes = 5, mealType = MealType.BREAKFAST.name
        ),
        Recipe(
            name = "木瓜炖牛奶", desc = "温润香甜的滋补甜品",
            steps = "1. 木瓜去皮去籽切块\n2. 加牛奶和冰糖小火炖15分钟\n3. 关火焖2分钟即可",
            requiredIngredients = "木瓜、牛奶、冰糖", cookMinutes = 20, mealType = MealType.DINNER.name
        ),
        Recipe(
            name = "菠萝咕咾肉", desc = "酸甜开胃的经典粤菜",
            steps = "1. 猪肉切块裹淀粉炸至金黄\n2. 菠萝和青椒切块\n3. 番茄酱、糖、醋调成汁煮开\n4. 下肉块和菠萝翻炒均匀",
            requiredIngredients = "菠萝、猪肉、青椒、番茄酱", cookMinutes = 30, mealType = MealType.LUNCH.name
        ),
        Recipe(
            name = "芒果鸡丁", desc = "果香浓郁的东南亚风",
            steps = "1. 鸡胸肉切丁腌制滑炒\n2. 芒果切块备用\n3. 鸡丁炒熟后关火\n4. 拌入芒果块利用余温加热",
            requiredIngredients = "芒果、鸡胸肉", cookMinutes = 15, mealType = MealType.DINNER.name
        ),
        Recipe(
            name = "冰糖雪梨", desc = "润肺止咳的秋冬甜品",
            steps = "1. 雪梨顶部切开去核\n2. 中间放入冰糖\n3. 上锅蒸30分钟至软烂\n4. 连汤汁一起吃",
            requiredIngredients = "雪梨、冰糖", cookMinutes = 35, mealType = MealType.ANY.name
        ),
        Recipe(
            name = "水果沙拉", desc = "五彩缤纷的维生素大餐",
            steps = "1. 苹果、香蕉、橙子、草莓切小块\n2. 加酸奶或沙拉酱拌匀\n3. 冷藏后口感更佳",
            requiredIngredients = "苹果、香蕉、橙子、草莓", cookMinutes = 8, mealType = MealType.ANY.name
        )
    )
}
