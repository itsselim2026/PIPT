package com.example.data.model

data class SexPositionItem(
    val id: Int,
    val defaultNameEn: String,
    val defaultNameBn: String,
    val categoryEn: String,
    val categoryBn: String,
    val iconSymbol: String = "✨"
)

object PositionsData {
    val default50Positions: List<SexPositionItem> = listOf(
        SexPositionItem(1, "Missionary (Classic)", "মিশনারি (ক্লাসিক)", "Classic", "ক্লাসিক", "🌸"),
        SexPositionItem(2, "Lotus (Embrace)", "পদ্মাসন (আলিঙ্গন)", "Intimate", "ঘনিষ্ঠ", "🪷"),
        SexPositionItem(3, "Spooning (Side by Side)", "স্পুনিং (পাশাপাশি)", "Intimate", "ঘনিষ্ঠ", "🌙"),
        SexPositionItem(4, "Cowgirl (On Top)", "কাউগার্ল (উপরে)", "Playful", "আনন্দদায়ক", "✨"),
        SexPositionItem(5, "Reverse Cowgirl", "রিভার্স কাউগার্ল", "Playful", "আনন্দদায়ক", "💫"),
        SexPositionItem(6, "The Butterfly", "প্রজাপতি আসন", "Intimate", "ঘনিষ্ঠ", "🦋"),
        SexPositionItem(7, "The Bridge", "সেতুবন্ধন আসন", "Acrobatic", "অ্যাক্রোবেটিক", "🌉"),
        SexPositionItem(8, "Seated Lap", "কোলে বসা আসন", "Intimate", "ঘনিষ্ঠ", "🕊️"),
        SexPositionItem(9, "The Waterfall", "ঝর্ণা আসন", "Sensual", "আবেগঘন", "🌊"),
        SexPositionItem(10, "Doggy Style (Gentle)", "ডগি স্টাইল (কোমল)", "Classic", "ক্লাসিক", "🐾"),
        SexPositionItem(11, "The Arch", "তিলক বা আর্চ", "Sensual", "আবেগঘন", "🏹"),
        SexPositionItem(12, "Side Scissors", "কাঁচি আসন", "Intimate", "ঘনিষ্ঠ", "✂️"),
        SexPositionItem(13, "Standing Embrace", "দাঁড়িয়ে আলিঙ্গন", "Standing", "দাঁড়ানো", "🌿"),
        SexPositionItem(14, "Chair of Romance", "রোমান্টিক চেয়ার আসন", "Sitting", "বসা", "🪑"),
        SexPositionItem(15, "Elevated Hips", "কোমর উঁচু আসন", "Deep Connection", "গভীর সংযোগ", "🌺"),
        SexPositionItem(16, "The Coital Alignment (CAT)", "সিএটি টেকনিক", "Sensual", "আবেগঘন", "🪐"),
        SexPositionItem(17, "The Pretzel Dip", "প্রেটজেল ডিপ", "Intimate", "ঘনিষ্ঠ", "🥨"),
        SexPositionItem(18, "The Fusion", "সংমিশ্রণ আসন", "Deep Connection", "গভীর সংযোগ", "💞"),
        SexPositionItem(19, "The Clench", "ক্লিন্চ আসন", "Sensual", "আবেগঘন", "💫"),
        SexPositionItem(20, "Table Top", "টেবিল টপ ভঙ্গি", "Elevated", "উচ্চতর", "🪴"),
        SexPositionItem(21, "The Crab", "কর্কট আসন", "Acrobatic", "অ্যাক্রোবেটিক", "🦀"),
        SexPositionItem(22, "Ballet Dancer", "ব্যালেরিনা ভঙ্গি", "Standing", "দাঁড়ানো", "🩰"),
        SexPositionItem(23, "The Mermaid", "জলপরী আসন", "Sensual", "আবেগঘন", "🧜‍♀️"),
        SexPositionItem(24, "X Marks The Spot", "এক্স ক্রস ভঙ্গি", "Intimate", "ঘনিষ্ঠ", "⚔️"),
        SexPositionItem(25, "The Crescent Moon", "অর্ধচন্দ্র আসন", "Intimate", "ঘনিষ্ঠ", "🌙"),
        SexPositionItem(26, "Bed Edge Wonder", "খাটের কিনারা আসন", "Classic", "ক্লাসিক", "🛏️"),
        SexPositionItem(27, "The Accordion", "হারমোনিয়াম ভঙ্গি", "Playful", "আনন্দদায়ক", "🪗"),
        SexPositionItem(28, "The Spider", "মাকড়সা আসন", "Playful", "আনন্দদায়ক", "🕷️"),
        SexPositionItem(29, "The Starfish", "তারামাছ ভঙ্গি", "Relaxed", "রিল্যাক্সড", "⭐"),
        SexPositionItem(30, "The Lazy Dog", "রিলাক্সড ডগি", "Relaxed", "রিল্যাক্সড", "🐾"),
        SexPositionItem(31, "The G-Spotter", "জি-স্পট আসন", "Sensual", "আবেগঘন", "🎯"),
        SexPositionItem(32, "The Standing Wheel", "হুইল আসন", "Acrobatic", "অ্যাক্রোবেটিক", "🎡"),
        SexPositionItem(33, "Kneeling Romance", "হাঁটু গেড়ে রোম্যান্স", "Intimate", "ঘনিষ্ঠ", "🕯️"),
        SexPositionItem(34, "The Corkscrew", "কর্কস্ক্রু ভঙ্গি", "Sensual", "আবেগঘন", "🌀"),
        SexPositionItem(35, "The Snail", "শামুক ভঙ্গি", "Intimate", "ঘনিষ্ঠ", "🐌"),
        SexPositionItem(36, "The Seashell", "ঝিনুক আসন", "Intimate", "ঘনিষ্ঠ", "🐚"),
        SexPositionItem(37, "The T-Square", "টি-স্কয়ার ভঙ্গি", "Deep Connection", "গভীর সংযোগ", "📐"),
        SexPositionItem(38, "The Helix", "হেলিক্স ভঙ্গি", "Sensual", "আবেগঘন", "🧬"),
        SexPositionItem(39, "The Mountain Peak", "পর্বত শিখর আসন", "Sensual", "আবেগঘন", "🏔️"),
        SexPositionItem(40, "The Tulip", "টিউলিপ আসন", "Intimate", "ঘনিষ্ঠ", "🌷"),
        SexPositionItem(41, "The Swing", "দোলনা ভঙ্গি", "Playful", "আনন্দদায়ক", "🎠"),
        SexPositionItem(42, "The Anchor", "নোঙর আসন", "Deep Connection", "গভীর সংযোগ", "⚓"),
        SexPositionItem(43, "Side by Side Glance", "মুখোমুখি পাশে শোয়া", "Intimate", "ঘনিষ্ঠ", "👀"),
        SexPositionItem(44, "The Horizon", "দিগন্ত ভঙ্গি", "Relaxed", "রিল্যাক্সড", "🌅"),
        SexPositionItem(45, "The Pillar", "স্তম্ভ আসন", "Standing", "দাঁড়ানো", "🏛️"),
        SexPositionItem(46, "The Velvet Wrap", "মখমল জড়িয়ে থাকা", "Intimate", "ঘনিষ্ঠ", "🧣"),
        SexPositionItem(47, "The Eagle", "ঈগল ভঙ্গি", "Acrobatic", "অ্যাক্রোবেটিক", "🦅"),
        SexPositionItem(48, "The Prism", "প্রিজম ভঙ্গি", "Sensual", "আবেগঘন", "💎"),
        SexPositionItem(49, "The Serenade", "সংগীতময় আলিঙ্গন", "Intimate", "ঘনিষ্ঠ", "🎻"),
        SexPositionItem(50, "The Infinity Loop", "অনন্ত সংযোগ আসন", "Deep Connection", "গভীর সংযোগ", "♾️")
    )

    val defaultPlaces = listOf(
        "Master Bed",
        "Bathroom",
        "Floor Bed",
        "Sofa",
        "Chair",
        "Table",
        "In Front of Mirror",
        "Bathtub"
    )

    val defaultCoupleActivities = listOf(
        "Head Massage",
        "Body Massage",
        "Shower Together",
        "Sleeping Together",
        "Dinner Together",
        "Coffee / Tea / Drink Together",
        "Movie / TV Together",
        "Travel / Trip Together",
        "Gift / Surprise",
        "Deep Conversation",
        "Dance Together",
        "Song Together",
        "Celebration Occasion"
    )

    val defaultSexualActivities = listOf(
        "Intercourse",
        "Foreplay",
        "Love Bite",
        "Fingering",
        "Handjob",
        "Oral Sex (receiving)",
        "Oral Sex (giving)",
        "Anal Intercourse"
    )

    val defaultSymptoms = listOf(
        "Cramps",
        "Headache",
        "Bloating",
        "Fatigue",
        "Mood Swings",
        "Backache",
        "Tender Breasts",
        "Acne",
        "Food Cravings",
        "Nausea",
        "Insomnia",
        "Anxiety"
    )
}
