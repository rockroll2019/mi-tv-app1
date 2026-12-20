package com.workbuddy.mitvlearn

/**
 * 英语扩展关卡（第 22~100 关）的数据种子。
 * 本文件由 assets/gen_lesson_seeds.py 根据 assets/english_lessons_ext.py 自动生成，
 * 请勿手改；修改关卡文案 / 句型后重新运行脚本，并运行 gen_english_audio.py 补语音。
 */
internal data class LessonSeed(
    val n: Int,
    val id: String,
    val word: String,
    val zh: String,
    val art: WordArt,
    val titleEn: String,
    val titleZh: String,
    val en1: String, val zh1: String,
    val en2: String, val zh2: String,
    val en3: String, val zh3: String
)

internal val EXT_LESSON_SEEDS: List<LessonSeed> = listOf(
    LessonSeed(
        22, "one", "one", "数字一", WordArt.ONE,
        "One Apple", "一个苹果",
        "I have one apple.", "我有一个苹果。",
        "One apple is red.", "一个苹果是红色的。",
        "I can count to one.", "我会数到一。"
    ),
    LessonSeed(
        23, "two", "two", "数字二", WordArt.TWO,
        "Two Apples", "两个苹果",
        "I have two apples.", "我有两个苹果。",
        "Two apples in my bag.", "我的包里有两个苹果。",
        "I can count to two.", "我会数到二。"
    ),
    LessonSeed(
        24, "three", "three", "数字三", WordArt.THREE,
        "Three Apples", "三个苹果",
        "I see three apples.", "我看见三个苹果。",
        "Three apples on the tree.", "树上有三个苹果。",
        "I can count to three.", "我会数到三。"
    ),
    LessonSeed(
        25, "four", "four", "数字四", WordArt.FOUR,
        "Four Apples", "四个苹果",
        "I have four apples.", "我有四个苹果。",
        "Four apples in the basket.", "篮子里有四个苹果。",
        "I can count to four.", "我会数到四。"
    ),
    LessonSeed(
        26, "five", "five", "数字五", WordArt.FIVE,
        "Five Apples", "五个苹果",
        "I have five apples.", "我有五个苹果。",
        "Five apples in my bag.", "我的包里有五个苹果。",
        "I can count to five.", "我会数到五。"
    ),
    LessonSeed(
        27, "six", "six", "数字六", WordArt.SIX,
        "Six Apples", "六个苹果",
        "I see six apples.", "我看见六个苹果。",
        "Six apples on the plate.", "盘子里有六个苹果。",
        "I can count to six.", "我会数到六。"
    ),
    LessonSeed(
        28, "seven", "seven", "数字七", WordArt.SEVEN,
        "Seven Apples", "七个苹果",
        "I have seven apples.", "我有七个苹果。",
        "Seven apples look yummy.", "七个苹果看起来真好吃。",
        "I can count to seven.", "我会数到七。"
    ),
    LessonSeed(
        29, "eight", "eight", "数字八", WordArt.EIGHT,
        "Eight Apples", "八个苹果",
        "I see eight apples.", "我看见八个苹果。",
        "Eight apples in a row.", "八个苹果排成一排。",
        "I can count to eight.", "我会数到八。"
    ),
    LessonSeed(
        30, "nine", "nine", "数字九", WordArt.NINE,
        "Nine Apples", "九个苹果",
        "I have nine apples.", "我有九个苹果。",
        "Nine apples in the box.", "盒子里有九个苹果。",
        "I can count to nine.", "我会数到九。"
    ),
    LessonSeed(
        31, "ten", "ten", "数字十", WordArt.TEN,
        "Ten Apples", "十个苹果",
        "I see ten apples.", "我看见十个苹果。",
        "Ten apples for my friends.", "十个苹果分给我的朋友。",
        "I can count to ten.", "我会数到十。"
    ),
    LessonSeed(
        32, "eleven", "eleven", "数字十一", WordArt.ELEVEN,
        "Eleven Apples", "十一个苹果",
        "I have eleven apples.", "我有十一个苹果。",
        "Eleven apples in the basket.", "篮子里有十一个苹果。",
        "I can count to eleven.", "我会数到十一。"
    ),
    LessonSeed(
        33, "twelve", "twelve", "数字十二", WordArt.TWELVE,
        "Twelve Apples", "十二个苹果",
        "I see twelve apples.", "我看见十二个苹果。",
        "Twelve apples on the table.", "桌子上有十二个苹果。",
        "I can count to twelve.", "我会数到十二。"
    ),
    LessonSeed(
        34, "thirteen", "thirteen", "数字十三", WordArt.THIRTEEN,
        "Thirteen Apples", "十三个苹果",
        "I have thirteen apples.", "我有十三个苹果。",
        "Thirteen apples in two rows.", "十三个苹果排成两行。",
        "I can count to thirteen.", "我会数到十三。"
    ),
    LessonSeed(
        35, "fourteen", "fourteen", "数字十四", WordArt.FOURTEEN,
        "Fourteen Apples", "十四个苹果",
        "I see fourteen apples.", "我看见十四个苹果。",
        "Fourteen apples are red and sweet.", "十四个苹果又红又甜。",
        "I can count to fourteen.", "我会数到十四。"
    ),
    LessonSeed(
        36, "fifteen", "fifteen", "数字十五", WordArt.FIFTEEN,
        "Fifteen Apples", "十五个苹果",
        "I have fifteen apples.", "我有十五个苹果。",
        "Fifteen apples in the box.", "盒子里有十五个苹果。",
        "I can count to fifteen.", "我会数到十五。"
    ),
    LessonSeed(
        37, "sixteen", "sixteen", "数字十六", WordArt.SIXTEEN,
        "Sixteen Apples", "十六个苹果",
        "I see sixteen apples.", "我看见十六个苹果。",
        "Sixteen apples grow on the tree.", "树上结了十六个苹果。",
        "I can count to sixteen.", "我会数到十六。"
    ),
    LessonSeed(
        38, "seventeen", "seventeen", "数字十七", WordArt.SEVENTEEN,
        "Seventeen Apples", "十七个苹果",
        "I have seventeen apples.", "我有十七个苹果。",
        "Seventeen apples smell so good.", "十七个苹果闻起来真香。",
        "I can count to seventeen.", "我会数到十七。"
    ),
    LessonSeed(
        39, "eighteen", "eighteen", "数字十八", WordArt.EIGHTEEN,
        "Eighteen Apples", "十八个苹果",
        "I see eighteen apples.", "我看见十八个苹果。",
        "Eighteen apples for the party.", "聚会有十八个苹果。",
        "I can count to eighteen.", "我会数到十八。"
    ),
    LessonSeed(
        40, "nineteen", "nineteen", "数字十九", WordArt.NINETEEN,
        "Nineteen Apples", "十九个苹果",
        "I have nineteen apples.", "我有十九个苹果。",
        "Nineteen apples on the grass.", "草地上有十九个苹果。",
        "I can count to nineteen.", "我会数到十九。"
    ),
    LessonSeed(
        41, "twenty", "twenty", "数字二十", WordArt.TWENTY,
        "Twenty Apples", "二十个苹果",
        "I have twenty apples.", "我有二十个苹果。",
        "Twenty apples fill the box.", "二十个苹果装满箱子。",
        "I can count to twenty!", "我会数到二十！"
    ),
    LessonSeed(
        42, "black", "black", "黑色", WordArt.BLACK,
        "Black Balloons", "黑气球",
        "This is black.", "这是黑色。",
        "The cat is black.", "这只猫是黑色的。",
        "I like black.", "我喜欢黑色。"
    ),
    LessonSeed(
        43, "brown", "brown", "棕色", WordArt.BROWN,
        "Brown Balloons", "棕气球",
        "This is brown.", "这是棕色。",
        "The bear is brown.", "这只熊是棕色的。",
        "I like brown.", "我喜欢棕色。"
    ),
    LessonSeed(
        44, "circle", "circle", "圆形", WordArt.CIRCLE,
        "The Little Circle", "小圆形",
        "This is a circle.", "这是一个圆形。",
        "A circle is round.", "圆形是圆圆的。",
        "I can draw a circle.", "我会画圆形。"
    ),
    LessonSeed(
        45, "square", "square", "正方形", WordArt.SQUARE,
        "The Little Square", "小正方形",
        "This is a square.", "这是一个正方形。",
        "A square has four sides.", "正方形有四条边。",
        "I can draw a square.", "我会画正方形。"
    ),
    LessonSeed(
        46, "triangle", "triangle", "三角形", WordArt.TRIANGLE,
        "The Little Triangle", "小三角形",
        "This is a triangle.", "这是一个三角形。",
        "A triangle has three sides.", "三角形有三条边。",
        "I can draw a triangle.", "我会画三角形。"
    ),
    LessonSeed(
        47, "star", "star", "星星", WordArt.STAR,
        "The Little Star", "小星星",
        "This is a star.", "这是一颗星星。",
        "The star shines at night.", "星星在夜晚闪耀。",
        "I can draw a star.", "我会画星星。"
    ),
    LessonSeed(
        48, "heart", "heart", "爱心", WordArt.HEART,
        "The Little Heart", "小爱心",
        "This is a heart.", "这是一颗爱心。",
        "A heart means I love you.", "爱心表示我爱你。",
        "I can draw a heart.", "我会画爱心。"
    ),
    LessonSeed(
        49, "mom", "mom", "妈妈", WordArt.MOM,
        "My Mom", "我的妈妈",
        "This is my mom.", "这是我的妈妈。",
        "My mom gives me a hug.", "妈妈给我一个拥抱。",
        "I love my mom.", "我爱我的妈妈。"
    ),
    LessonSeed(
        50, "dad", "dad", "爸爸", WordArt.DAD,
        "My Dad", "我的爸爸",
        "This is my dad.", "这是我的爸爸。",
        "My dad plays with me.", "爸爸陪我玩。",
        "I love my dad.", "我爱我的爸爸。"
    ),
    LessonSeed(
        51, "brother", "brother", "哥哥", WordArt.BROTHER,
        "My Brother", "我的哥哥",
        "This is my brother.", "这是我的哥哥。",
        "My brother reads with me.", "哥哥陪我读书。",
        "I love my brother.", "我爱我的哥哥。"
    ),
    LessonSeed(
        52, "sister", "sister", "姐姐", WordArt.SISTER,
        "My Sister", "我的姐姐",
        "This is my sister.", "这是我的姐姐。",
        "My sister sings with me.", "姐姐陪我唱歌。",
        "I love my sister.", "我爱我的姐姐。"
    ),
    LessonSeed(
        53, "baby", "baby", "宝宝", WordArt.BABY,
        "The Little Baby", "小宝宝",
        "This is a baby.", "这是一个小宝宝。",
        "The baby smiles at me.", "小宝宝对我笑。",
        "The baby is so cute.", "小宝宝真可爱。"
    ),
    LessonSeed(
        54, "grandma", "grandma", "奶奶", WordArt.GRANDMA,
        "My Grandma", "我的奶奶",
        "This is my grandma.", "这是我的奶奶。",
        "My grandma tells me stories.", "奶奶给我讲故事。",
        "I love my grandma.", "我爱我的奶奶。"
    ),
    LessonSeed(
        55, "grandpa", "grandpa", "爷爷", WordArt.GRANDPA,
        "My Grandpa", "我的爷爷",
        "This is my grandpa.", "这是我的爷爷。",
        "My grandpa walks with me.", "爷爷陪我散步。",
        "I love my grandpa.", "我爱我的爷爷。"
    ),
    LessonSeed(
        56, "eye", "eye", "眼睛", WordArt.EYE,
        "My Eyes", "我的眼睛",
        "This is an eye.", "这是一只眼睛。",
        "I see with my eyes.", "我用眼睛看。",
        "Close your eyes!", "闭上眼睛！"
    ),
    LessonSeed(
        57, "ear", "ear", "耳朵", WordArt.EAR,
        "My Ears", "我的耳朵",
        "This is an ear.", "这是一只耳朵。",
        "I hear with my ears.", "我用耳朵听。",
        "Listen with your ears!", "用小耳朵听！"
    ),
    LessonSeed(
        58, "nose", "nose", "鼻子", WordArt.NOSE,
        "My Nose", "我的鼻子",
        "This is a nose.", "这是一个鼻子。",
        "I smell with my nose.", "我用鼻子闻。",
        "Touch your nose!", "摸摸鼻子！"
    ),
    LessonSeed(
        59, "mouth", "mouth", "嘴巴", WordArt.MOUTH,
        "My Mouth", "我的嘴巴",
        "This is a mouth.", "这是一张嘴巴。",
        "I eat with my mouth.", "我用嘴巴吃东西。",
        "Open your mouth!", "张开嘴巴！"
    ),
    LessonSeed(
        60, "hand", "hand", "手", WordArt.HAND,
        "My Hands", "我的小手",
        "This is a hand.", "这是一只手。",
        "I clap with my hands.", "我用小手拍一拍。",
        "Wash your hands!", "洗洗小手！"
    ),
    LessonSeed(
        61, "foot", "foot", "脚", WordArt.FOOT,
        "My Feet", "我的小脚",
        "This is a foot.", "这是一只脚。",
        "I walk with my feet.", "我用小脚走路。",
        "Touch your feet!", "摸摸小脚！"
    ),
    LessonSeed(
        62, "bread", "bread", "面包", WordArt.BREAD,
        "Yummy Bread", "香香的面包",
        "This is bread.", "这是面包。",
        "I eat bread for breakfast.", "我早餐吃面包。",
        "I like bread.", "我喜欢面包。"
    ),
    LessonSeed(
        63, "egg", "egg", "鸡蛋", WordArt.EGG,
        "The Little Egg", "小鸡蛋",
        "This is an egg.", "这是一个鸡蛋。",
        "I eat an egg in the morning.", "我早上吃一个鸡蛋。",
        "Eggs are yummy.", "鸡蛋真好吃。"
    ),
    LessonSeed(
        64, "milk", "milk", "牛奶", WordArt.MILK,
        "A Glass of Milk", "一杯牛奶",
        "This is milk.", "这是牛奶。",
        "I drink milk every day.", "我每天喝牛奶。",
        "Milk makes me strong.", "牛奶让我身体棒。"
    ),
    LessonSeed(
        65, "water", "water", "水", WordArt.WATER,
        "A Cup of Water", "一杯水",
        "This is water.", "这是水。",
        "I drink water when I am thirsty.", "我口渴的时候喝水。",
        "Water is good for us.", "水对我们有好处。"
    ),
    LessonSeed(
        66, "rice", "rice", "米饭", WordArt.RICE,
        "A Bowl of Rice", "一碗米饭",
        "This is rice.", "这是米饭。",
        "I eat rice with a spoon.", "我用勺子吃米饭。",
        "Rice makes me full.", "米饭让我吃得饱。"
    ),
    LessonSeed(
        67, "cake", "cake", "蛋糕", WordArt.CAKE,
        "A Birthday Cake", "生日蛋糕",
        "This is a cake.", "这是一个蛋糕。",
        "We eat cake on my birthday.", "我生日的时候吃蛋糕。",
        "The cake is sweet.", "蛋糕甜甜的。"
    ),
    LessonSeed(
        68, "cookie", "cookie", "饼干", WordArt.COOKIE,
        "A Yummy Cookie", "香香的饼干",
        "This is a cookie.", "这是一块饼干。",
        "I share my cookies.", "我分享我的饼干。",
        "Cookies are sweet.", "饼干甜甜的。"
    ),
    LessonSeed(
        69, "candy", "candy", "糖果", WordArt.CANDY,
        "Sweet Candy", "甜甜的糖果",
        "This is candy.", "这是糖果。",
        "I eat one candy a day.", "我每天吃一颗糖。",
        "Too much candy is not good.", "吃太多糖不好。"
    ),
    LessonSeed(
        70, "icecream", "ice cream", "冰淇淋", WordArt.ICE_CREAM,
        "Yummy Ice Cream", "好吃的冰淇淋",
        "This is ice cream.", "这是冰淇淋。",
        "I like ice cream in summer.", "夏天我喜欢吃冰淇淋。",
        "Ice cream is cold and sweet.", "冰淇淋又冷又甜。"
    ),
    LessonSeed(
        71, "juice", "juice", "果汁", WordArt.JUICE,
        "A Glass of Juice", "一杯果汁",
        "This is juice.", "这是果汁。",
        "I drink orange juice.", "我喝橙汁。",
        "Juice is sweet and yummy.", "果汁又甜又好喝。"
    ),
    LessonSeed(
        72, "car", "car", "小汽车", WordArt.CAR,
        "The Little Car", "小汽车",
        "This is a car.", "这是一辆小汽车。",
        "The car goes fast.", "小汽车跑得快。",
        "Let's go in the car!", "我们坐小汽车出发吧！"
    ),
    LessonSeed(
        73, "bus", "bus", "公交车", WordArt.BUS,
        "The Big Bus", "大公交车",
        "This is a bus.", "这是一辆公交车。",
        "I go to school by bus.", "我坐公交车去上学。",
        "The bus is big and yellow.", "公交车又大又黄。"
    ),
    LessonSeed(
        74, "bike", "bike", "自行车", WordArt.BIKE,
        "My Little Bike", "我的小自行车",
        "This is a bike.", "这是一辆自行车。",
        "I ride my bike in the park.", "我在公园里骑自行车。",
        "Ride safely!", "骑车要注意安全！"
    ),
    LessonSeed(
        75, "train", "train", "火车", WordArt.TRAIN,
        "The Choo Choo Train", "呜呜小火车",
        "This is a train.", "这是一列火车。",
        "The train goes choo choo.", "火车呜呜地叫。",
        "I like to ride the train.", "我喜欢坐火车。"
    ),
    LessonSeed(
        76, "plane", "plane", "飞机", WordArt.PLANE,
        "The Big Plane", "大飞机",
        "This is a plane.", "这是一架飞机。",
        "The plane flies in the sky.", "飞机在天上飞。",
        "I want to fly on a plane.", "我想坐飞机飞上天。"
    ),
    LessonSeed(
        77, "boat", "boat", "小船", WordArt.BOAT,
        "The Little Boat", "小船",
        "This is a boat.", "这是一条小船。",
        "The boat sails on the water.", "小船在水上航行。",
        "Row row row your boat!", "划呀划呀划小船！"
    ),
    LessonSeed(
        78, "book", "book", "书", WordArt.BOOK,
        "My Little Book", "我的小书",
        "This is a book.", "这是一本书。",
        "I read a book every day.", "我每天读一本书。",
        "Books are fun.", "书很有趣。"
    ),
    LessonSeed(
        79, "pen", "pen", "钢笔", WordArt.PEN,
        "My Pen", "我的钢笔",
        "This is a pen.", "这是一支钢笔。",
        "I write with a pen.", "我用钢笔写字。",
        "Put the cap on the pen.", "给钢笔盖上笔帽。"
    ),
    LessonSeed(
        80, "pencil", "pencil", "铅笔", WordArt.PENCIL,
        "The Little Pencil", "小铅笔",
        "This is a pencil.", "这是一支铅笔。",
        "I draw with a pencil.", "我用铅笔画画。",
        "My pencil is yellow.", "我的铅笔是黄色的。"
    ),
    LessonSeed(
        81, "bag", "bag", "书包", WordArt.BAG,
        "My School Bag", "我的书包",
        "This is a bag.", "这是一个书包。",
        "My bag is full of books.", "我的书包里装满了书。",
        "I take my bag to school.", "我背着书包去上学。"
    ),
    LessonSeed(
        82, "ruler", "ruler", "尺子", WordArt.RULER,
        "The Little Ruler", "小尺子",
        "This is a ruler.", "这是一把尺子。",
        "I draw a line with a ruler.", "我用尺子画直线。",
        "My ruler is long.", "我的尺子长长的。"
    ),
    LessonSeed(
        83, "crayon", "crayon", "蜡笔", WordArt.CRAYON,
        "Colorful Crayons", "彩色蜡笔",
        "This is a crayon.", "这是一支蜡笔。",
        "I draw with crayons.", "我用蜡笔画画。",
        "Crayons are colorful.", "蜡笔五颜六色。"
    ),
    LessonSeed(
        84, "cup", "cup", "杯子", WordArt.CUP,
        "My Little Cup", "我的小杯子",
        "This is a cup.", "这是一个杯子。",
        "I drink water with my cup.", "我用杯子喝水。",
        "Put the cup on the table.", "把杯子放在桌子上。"
    ),
    LessonSeed(
        85, "spoon", "spoon", "勺子", WordArt.SPOON,
        "The Little Spoon", "小勺子",
        "This is a spoon.", "这是一把勺子。",
        "I eat rice with a spoon.", "我用勺子吃米饭。",
        "I can use a spoon.", "我会用勺子。"
    ),
    LessonSeed(
        86, "bed", "bed", "床", WordArt.BED,
        "My Little Bed", "我的小床",
        "This is a bed.", "这是一张床。",
        "I sleep in my bed at night.", "我晚上睡在自己的床上。",
        "Make your bed!", "整理自己的小床！"
    ),
    LessonSeed(
        87, "door", "door", "门", WordArt.DOOR,
        "The Little Door", "小门",
        "This is a door.", "这是一扇门。",
        "Please open the door.", "请打开门。",
        "Close the door, please.", "请把门关上。"
    ),
    LessonSeed(
        88, "clock", "clock", "时钟", WordArt.CLOCK,
        "The Little Clock", "小时钟",
        "This is a clock.", "这是一个时钟。",
        "The clock says tick tock.", "时钟滴答滴答地走。",
        "It is time to sleep.", "该睡觉啦。"
    ),
    LessonSeed(
        89, "sun", "sun", "太阳", WordArt.SUN,
        "The Bright Sun", "明亮的太阳",
        "Look! The sun is up.", "看！太阳升起来了。",
        "The sun is bright and warm.", "太阳又亮又暖。",
        "I like the sun.", "我喜欢太阳。"
    ),
    LessonSeed(
        90, "moon", "moon", "月亮", WordArt.MOON,
        "The Little Moon", "小月亮",
        "Look! The moon is up.", "看！月亮出来了。",
        "The moon shines at night.", "月亮在夜晚发光。",
        "Good night, moon!", "晚安，月亮！"
    ),
    LessonSeed(
        91, "cloud", "cloud", "云朵", WordArt.CLOUD,
        "The White Cloud", "白云",
        "This is a cloud.", "这是一朵云。",
        "The cloud is soft and white.", "云朵又软又白。",
        "Clouds float in the sky.", "云朵在天上飘。"
    ),
    LessonSeed(
        92, "rain", "rain", "雨", WordArt.RAIN,
        "Rain Rain", "下雨啦",
        "Look! It is raining.", "看！下雨了。",
        "I like to play in the rain.", "我喜欢在雨中玩。",
        "Rain makes the flowers grow.", "雨水让花儿长大。"
    ),
    LessonSeed(
        93, "snow", "snow", "雪", WordArt.SNOW,
        "White Snow", "白白的雪",
        "This is snow.", "这是雪。",
        "Snow is white and cold.", "雪又白又冷。",
        "Let's build a snowman!", "我们来堆雪人吧！"
    ),
    LessonSeed(
        94, "tree", "tree", "树", WordArt.TREE,
        "The Big Tree", "大树",
        "This is a tree.", "这是一棵树。",
        "The tree is tall and green.", "大树又高又绿。",
        "Birds sing in the tree.", "小鸟在树上唱歌。"
    ),
    LessonSeed(
        95, "flower", "flower", "花", WordArt.FLOWER,
        "The Little Flower", "小花",
        "This is a flower.", "这是一朵花。",
        "The flower smells sweet.", "花儿闻起来香香的。",
        "I water the flowers.", "我给花儿浇水。"
    ),
    LessonSeed(
        96, "ball", "ball", "球", WordArt.BALL,
        "Play with the Ball", "一起玩球",
        "This is a ball.", "这是一个球。",
        "I play with my ball.", "我玩我的球。",
        "Throw the ball to me!", "把球扔给我！"
    ),
    LessonSeed(
        97, "kite", "kite", "风筝", WordArt.KITE,
        "Fly a Kite", "放风筝",
        "This is a kite.", "这是一个风筝。",
        "I fly a kite in the park.", "我在公园里放风筝。",
        "The kite flies high.", "风筝飞得高高的。"
    ),
    LessonSeed(
        98, "balloon", "balloon", "气球", WordArt.BALLOON,
        "The Red Balloon", "红气球",
        "This is a balloon.", "这是一个气球。",
        "I have a big red balloon.", "我有一个大大的红气球。",
        "Balloons can fly up high.", "气球能飞得高高的。"
    ),
    LessonSeed(
        99, "doll", "doll", "洋娃娃", WordArt.DOLL,
        "My Little Doll", "我的洋娃娃",
        "This is a doll.", "这是一个洋娃娃。",
        "I play with my doll.", "我和我的洋娃娃一起玩。",
        "I love my doll.", "我爱我的洋娃娃。"
    ),
    LessonSeed(
        100, "robot", "robot", "机器人", WordArt.ROBOT,
        "The Little Robot", "小机器人",
        "This is a robot.", "这是一个机器人。",
        "The robot can walk and dance.", "机器人会走路也会跳舞。",
        "I like my robot.", "我喜欢我的机器人。"
    )
)
