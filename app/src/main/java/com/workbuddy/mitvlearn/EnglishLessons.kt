package com.workbuddy.mitvlearn

/** 英语单词的分类：决定短剧场景、展示手势与图标画法。 */
enum class WordCategory {
    FRUIT, COLOR, RAINBOW, ANIMAL, NUMBER, SHAPE,
    FAMILY, BODY, FOOD, VEHICLE, SCHOOL, HOME, NATURE, TOY
}

/** 英语关卡图画类型：决定词卡图、短剧场景与动画画法。 */
enum class WordArt(val category: WordCategory) {
    // 水果（果园短剧：露西在树下指、接、吃水果）
    APPLE(WordCategory.FRUIT), BANANA(WordCategory.FRUIT), ORANGE(WordCategory.FRUIT),
    PEAR(WordCategory.FRUIT), GRAPE(WordCategory.FRUIT), PEACH(WordCategory.FRUIT),
    // 颜色（气球草地短剧：对应颜色的一串气球）
    RED(WordCategory.COLOR), YELLOW(WordCategory.COLOR), BLUE(WordCategory.COLOR),
    GREEN(WordCategory.COLOR), PINK(WordCategory.COLOR), PURPLE(WordCategory.COLOR),
    WHITE(WordCategory.COLOR), BLACK(WordCategory.COLOR), BROWN(WordCategory.COLOR),
    // 彩虹（雨后彩虹短剧）
    RAINBOW(WordCategory.RAINBOW),
    // 动物（草地 / 池塘短剧）
    CAT(WordCategory.ANIMAL), DOG(WordCategory.ANIMAL), BIRD(WordCategory.ANIMAL),
    FISH(WordCategory.ANIMAL), DUCK(WordCategory.ANIMAL), RABBIT(WordCategory.ANIMAL),
    PANDA(WordCategory.ANIMAL),
    // 数字 1~20（苹果计数短剧）
    ONE(WordCategory.NUMBER), TWO(WordCategory.NUMBER), THREE(WordCategory.NUMBER),
    FOUR(WordCategory.NUMBER), FIVE(WordCategory.NUMBER), SIX(WordCategory.NUMBER),
    SEVEN(WordCategory.NUMBER), EIGHT(WordCategory.NUMBER), NINE(WordCategory.NUMBER),
    TEN(WordCategory.NUMBER), ELEVEN(WordCategory.NUMBER), TWELVE(WordCategory.NUMBER),
    THIRTEEN(WordCategory.NUMBER), FOURTEEN(WordCategory.NUMBER), FIFTEEN(WordCategory.NUMBER),
    SIXTEEN(WordCategory.NUMBER), SEVENTEEN(WordCategory.NUMBER), EIGHTEEN(WordCategory.NUMBER),
    NINETEEN(WordCategory.NUMBER), TWENTY(WordCategory.NUMBER),
    // 形状（展示短剧，矢量图形）
    CIRCLE(WordCategory.SHAPE), SQUARE(WordCategory.SHAPE), TRIANGLE(WordCategory.SHAPE),
    STAR(WordCategory.SHAPE), HEART(WordCategory.SHAPE),
    // 家人
    MOM(WordCategory.FAMILY), DAD(WordCategory.FAMILY), BROTHER(WordCategory.FAMILY),
    SISTER(WordCategory.FAMILY), BABY(WordCategory.FAMILY), GRANDMA(WordCategory.FAMILY),
    GRANDPA(WordCategory.FAMILY),
    // 身体部位
    EYE(WordCategory.BODY), EAR(WordCategory.BODY), NOSE(WordCategory.BODY),
    MOUTH(WordCategory.BODY), HAND(WordCategory.BODY), FOOT(WordCategory.BODY),
    // 食物
    BREAD(WordCategory.FOOD), EGG(WordCategory.FOOD), MILK(WordCategory.FOOD),
    WATER(WordCategory.FOOD), RICE(WordCategory.FOOD), CAKE(WordCategory.FOOD),
    COOKIE(WordCategory.FOOD), CANDY(WordCategory.FOOD), ICE_CREAM(WordCategory.FOOD),
    JUICE(WordCategory.FOOD),
    // 交通工具
    CAR(WordCategory.VEHICLE), BUS(WordCategory.VEHICLE), BIKE(WordCategory.VEHICLE),
    TRAIN(WordCategory.VEHICLE), PLANE(WordCategory.VEHICLE), BOAT(WordCategory.VEHICLE),
    // 学习用品
    BOOK(WordCategory.SCHOOL), PEN(WordCategory.SCHOOL), PENCIL(WordCategory.SCHOOL),
    BAG(WordCategory.SCHOOL), RULER(WordCategory.SCHOOL), CRAYON(WordCategory.SCHOOL),
    // 家居
    CUP(WordCategory.HOME), SPOON(WordCategory.HOME), BED(WordCategory.HOME),
    DOOR(WordCategory.HOME), CLOCK(WordCategory.HOME),
    // 自然
    SUN(WordCategory.NATURE), MOON(WordCategory.NATURE), CLOUD(WordCategory.NATURE),
    RAIN(WordCategory.NATURE), SNOW(WordCategory.NATURE), TREE(WordCategory.NATURE),
    FLOWER(WordCategory.NATURE),
    // 玩具
    BALL(WordCategory.TOY), KITE(WordCategory.TOY), BALLOON(WordCategory.TOY),
    DOLL(WordCategory.TOY), ROBOT(WordCategory.TOY)
}

/** 是否水果类关卡（果园短剧与咬水果音效只用于水果关）。 */
val WordArt.isFruit: Boolean
    get() = category == WordCategory.FRUIT

/** 数字类关卡的数值（ONE→1 … TWENTY→20），非数字关为 null。 */
val WordArt.numberValue: Int?
    get() = when (this) {
        WordArt.ONE -> 1
        WordArt.TWO -> 2
        WordArt.THREE -> 3
        WordArt.FOUR -> 4
        WordArt.FIVE -> 5
        WordArt.SIX -> 6
        WordArt.SEVEN -> 7
        WordArt.EIGHT -> 8
        WordArt.NINE -> 9
        WordArt.TEN -> 10
        WordArt.ELEVEN -> 11
        WordArt.TWELVE -> 12
        WordArt.THIRTEEN -> 13
        WordArt.FOURTEEN -> 14
        WordArt.FIFTEEN -> 15
        WordArt.SIXTEEN -> 16
        WordArt.SEVENTEEN -> 17
        WordArt.EIGHTEEN -> 18
        WordArt.NINETEEN -> 19
        WordArt.TWENTY -> 20
        else -> null
    }

/** 英语关卡里的一句情景对话。 */
data class EnglishLine(
    val speaker: String,
    val en: String,
    val zh: String,
    val enAudio: String,
    val zhAudio: String
)

/**
 * 英语关卡数据：一个单词 + 一段情景短剧（三句）。
 * 短剧动画在 EnglishStageView 中按 [art] 分组绘制场景，角色动作时间轴各关一致。
 */
data class EnglishLesson(
    val id: String,
    val word: String,
    val translation: String,
    val art: WordArt,
    val wordAudioEn: String,
    val wordAudioZh: String,
    val titleEn: String,
    val titleZh: String,
    val titleAudio: String,
    val quizPromptAudio: String,
    val lines: List<EnglishLine>
)

object EnglishLessons {
    /**
     * 按统一命名规则构造一关（第 n 关，音频前缀 l<n>）：
     *  en_word_<id> / zh_word_<id> / en_l<n>_title / en_l<n>_01..03 / zh_l<n>_01..03 / en_quiz_<id>
     */
    private fun lesson(
        n: Int,
        id: String,
        word: String,
        translation: String,
        art: WordArt,
        titleEn: String,
        titleZh: String,
        l1: Pair<String, String>,
        l2: Pair<String, String>,
        l3: Pair<String, String>,
        quizAudio: String = "en_quiz_$id"
    ): EnglishLesson {
        val p = "l$n"
        return EnglishLesson(
            id = id,
            word = word,
            translation = translation,
            art = art,
            wordAudioEn = "en_word_$id",
            wordAudioZh = "zh_word_$id",
            titleEn = titleEn,
            titleZh = titleZh,
            titleAudio = "en_${p}_title",
            quizPromptAudio = quizAudio,
            lines = listOf(
                EnglishLine("Lucy", l1.first, l1.second, "en_${p}_01", "zh_${p}_01"),
                EnglishLine("Lucy", l2.first, l2.second, "en_${p}_02", "zh_${p}_02"),
                EnglishLine("Lucy", l3.first, l3.second, "en_${p}_03", "zh_${p}_03")
            )
        )
    }

    val list = listOf(
        // ---------------- 水果 1~6 ----------------
        lesson(
            1, "apple", "apple", "苹果", WordArt.APPLE, "The Apple Tree", "苹果树",
            "This is an apple." to "这是一个苹果。",
            "Yum! I am eating an apple." to "嗯，真好吃！我在吃一个苹果。",
            "I like apples." to "我喜欢苹果。",
            quizAudio = "en_quiz_prompt"
        ),
        lesson(
            2, "banana", "banana", "香蕉", WordArt.BANANA, "The Banana Tree", "香蕉树",
            "This is a banana." to "这是一根香蕉。",
            "Yum! I am eating a banana." to "嗯，真好吃！我在吃一根香蕉。",
            "I like bananas." to "我喜欢香蕉。"
        ),
        lesson(
            3, "orange", "orange", "橙子", WordArt.ORANGE, "The Orange Tree", "橙子树",
            "This is an orange." to "这是一个橙子。",
            "Yum! I am eating an orange." to "嗯，真好吃！我在吃一个橙子。",
            "I like oranges." to "我喜欢橙子。"
        ),
        lesson(
            4, "pear", "pear", "梨", WordArt.PEAR, "The Pear Tree", "梨树",
            "This is a pear." to "这是一个梨。",
            "Yum! I am eating a pear." to "嗯，真好吃！我在吃一个梨。",
            "I like pears." to "我喜欢梨。"
        ),
        lesson(
            5, "grape", "grape", "葡萄", WordArt.GRAPE, "The Grape Vine", "葡萄藤",
            "This is a grape." to "这是一颗葡萄。",
            "Yum! I am eating grapes." to "嗯，真好吃！我在吃葡萄。",
            "I like grapes." to "我喜欢葡萄。"
        ),
        lesson(
            6, "peach", "peach", "桃子", WordArt.PEACH, "The Peach Tree", "桃树",
            "This is a peach." to "这是一个桃子。",
            "Yum! I am eating a peach." to "嗯，真好吃！我在吃一个桃子。",
            "I like peaches." to "我喜欢桃子。"
        ),

        // ---------------- 颜色 7~13 ----------------
        lesson(
            7, "red", "red", "红色", WordArt.RED, "Red Balloons", "红气球",
            "This is red." to "这是红色。",
            "The balloon is red." to "气球是红色的。",
            "I like red." to "我喜欢红色。"
        ),
        lesson(
            8, "yellow", "yellow", "黄色", WordArt.YELLOW, "Yellow Balloons", "黄气球",
            "This is yellow." to "这是黄色。",
            "The balloon is yellow." to "气球是黄色的。",
            "I like yellow." to "我喜欢黄色。"
        ),
        lesson(
            9, "blue", "blue", "蓝色", WordArt.BLUE, "Blue Balloons", "蓝气球",
            "This is blue." to "这是蓝色。",
            "The balloon is blue." to "气球是蓝色的。",
            "I like blue." to "我喜欢蓝色。"
        ),
        lesson(
            10, "green", "green", "绿色", WordArt.GREEN, "Green Balloons", "绿气球",
            "This is green." to "这是绿色。",
            "The balloon is green." to "气球是绿色的。",
            "I like green." to "我喜欢绿色。"
        ),
        lesson(
            11, "pink", "pink", "粉色", WordArt.PINK, "Pink Balloons", "粉气球",
            "This is pink." to "这是粉色。",
            "The balloon is pink." to "气球是粉色的。",
            "I like pink." to "我喜欢粉色。"
        ),
        lesson(
            12, "purple", "purple", "紫色", WordArt.PURPLE, "Purple Balloons", "紫气球",
            "This is purple." to "这是紫色。",
            "The balloon is purple." to "气球是紫色的。",
            "I like purple." to "我喜欢紫色。"
        ),
        lesson(
            13, "white", "white", "白色", WordArt.WHITE, "White Balloons", "白气球",
            "This is white." to "这是白色。",
            "The balloon is white." to "气球是白色的。",
            "I like white." to "我喜欢白色。"
        ),

        // ---------------- 彩虹 14 ----------------
        lesson(
            14, "rainbow", "rainbow", "彩虹", WordArt.RAINBOW, "The Rainbow", "彩虹",
            "Look! A rainbow!" to "看！一道彩虹！",
            "It has many colors." to "它有很多种颜色。",
            "I love the rainbow." to "我爱彩虹。"
        ),

        // ---------------- 动物 15~21 ----------------
        lesson(
            15, "cat", "cat", "猫", WordArt.CAT, "The Little Cat", "小猫",
            "This is a cat." to "这是一只猫。",
            "The cat says meow." to "小猫喵喵叫。",
            "I like cats." to "我喜欢猫。"
        ),
        lesson(
            16, "dog", "dog", "狗", WordArt.DOG, "The Little Dog", "小狗",
            "This is a dog." to "这是一只狗。",
            "The dog says woof." to "小狗汪汪叫。",
            "I like dogs." to "我喜欢狗。"
        ),
        lesson(
            17, "bird", "bird", "鸟", WordArt.BIRD, "The Little Bird", "小鸟",
            "This is a bird." to "这是一只鸟。",
            "The bird can fly." to "小鸟会飞。",
            "I like birds." to "我喜欢鸟。"
        ),
        lesson(
            18, "fish", "fish", "鱼", WordArt.FISH, "The Little Fish", "小鱼",
            "This is a fish." to "这是一条鱼。",
            "The fish can swim." to "小鱼会游。",
            "I like fish." to "我喜欢鱼。"
        ),
        lesson(
            19, "duck", "duck", "鸭子", WordArt.DUCK, "The Little Duck", "小鸭",
            "This is a duck." to "这是一只鸭子。",
            "The duck says quack." to "鸭子嘎嘎叫。",
            "I like ducks." to "我喜欢鸭子。"
        ),
        lesson(
            20, "rabbit", "rabbit", "兔子", WordArt.RABBIT, "The Little Rabbit", "小兔",
            "This is a rabbit." to "这是一只兔子。",
            "The rabbit can hop." to "兔子会蹦蹦跳。",
            "I like rabbits." to "我喜欢兔子。"
        ),
        lesson(
            21, "panda", "panda", "熊猫", WordArt.PANDA, "The Little Panda", "熊猫",
            "This is a panda." to "这是一只熊猫。",
            "The panda eats bamboo." to "熊猫爱吃竹子。",
            "I like pandas." to "我喜欢熊猫。"
        )
    ) + EXT_LESSON_SEEDS.map { s ->
        // 第 22~100 关：数字 / 颜色 / 形状 / 家人 / 身体 / 食物 / 交通工具 / 学习用品 / 家居 / 自然 / 玩具
        lesson(
            s.n, s.id, s.word, s.zh, s.art, s.titleEn, s.titleZh,
            s.en1 to s.zh1, s.en2 to s.zh2, s.en3 to s.zh3
        )
    }
}
