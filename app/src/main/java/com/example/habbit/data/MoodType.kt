package com.example.habbit.data

data class MoodType(
    val emoji: String,
    val name: String,
    val category: MoodCategory,
    val value: Int, // 1-5 scale for analytics
    val color: String // Hex color for charts
)

enum class MoodCategory {
    HAPPY, SAD, EXCITED, CALM, ENERGETIC, TIRED, 
    LOVED, ANXIOUS, CONFIDENT, NOSTALGIC, 
    GRATEFUL, FRUSTRATED, PEACEFUL, MOTIVATED
}

object MoodTypes {
    val allMoods = listOf(
        // HAPPY MOODS
        MoodType("😊", "Happy", MoodCategory.HAPPY, 4, "#66BB6A"),
        MoodType("😄", "Very Happy", MoodCategory.HAPPY, 5, "#4CAF50"),
        MoodType("😃", "Excited Happy", MoodCategory.HAPPY, 5, "#8BC34A"),
        MoodType("🙂", "Content", MoodCategory.HAPPY, 3, "#9CCC65"),
        MoodType("😌", "Peaceful Happy", MoodCategory.HAPPY, 4, "#AED581"),
        MoodType("🥰", "Loving", MoodCategory.HAPPY, 5, "#C8E6C9"),
        MoodType("😍", "Adoring", MoodCategory.HAPPY, 5, "#DCEDC8"),
        MoodType("🤗", "Hugging", MoodCategory.HAPPY, 4, "#F0F4C3"),
        MoodType("😘", "Kissing", MoodCategory.HAPPY, 4, "#F9FBE7"),
        MoodType("🥳", "Celebrating", MoodCategory.HAPPY, 5, "#FFF9C4"),
        
        // EXCITED MOODS
        MoodType("🤩", "Star Struck", MoodCategory.EXCITED, 5, "#FF9800"),
        MoodType("😆", "Laughing", MoodCategory.EXCITED, 4, "#FFB74D"),
        MoodType("🤪", "Zany", MoodCategory.EXCITED, 4, "#FFCC02"),
        MoodType("😜", "Winking", MoodCategory.EXCITED, 4, "#FFD54F"),
        MoodType("🤭", "Giggling", MoodCategory.EXCITED, 4, "#FFECB3"),
        MoodType("😋", "Savoring", MoodCategory.EXCITED, 4, "#FFF3E0"),
        MoodType("🤤", "Drooling", MoodCategory.EXCITED, 3, "#FFE0B2"),
        MoodType("🥴", "Woozy", MoodCategory.EXCITED, 3, "#FFCCBC"),
        
        // CALM MOODS
        MoodType("😌", "Relieved", MoodCategory.CALM, 3, "#81C784"),
        MoodType("😇", "Innocent", MoodCategory.CALM, 3, "#A5D6A7"),
        MoodType("🙃", "Upside Down", MoodCategory.CALM, 3, "#C8E6C9"),
        MoodType("😑", "Expressionless", MoodCategory.CALM, 2, "#E8F5E8"),
        MoodType("😶", "Silent", MoodCategory.CALM, 2, "#F1F8E9"),
        MoodType("🤐", "Zipper Mouth", MoodCategory.CALM, 2, "#F9FBE7"),
        MoodType("🤫", "Shushing", MoodCategory.CALM, 2, "#FFFDE7"),
        
        // ENERGETIC MOODS
        MoodType("💪", "Strong", MoodCategory.ENERGETIC, 4, "#FF5722"),
        MoodType("🔥", "Fire", MoodCategory.ENERGETIC, 5, "#FF6F00"),
        MoodType("⚡", "Lightning", MoodCategory.ENERGETIC, 5, "#FF8F00"),
        MoodType("🚀", "Rocket", MoodCategory.ENERGETIC, 5, "#FFA000"),
        MoodType("💥", "Explosion", MoodCategory.ENERGETIC, 4, "#FFB300"),
        MoodType("⭐", "Star", MoodCategory.ENERGETIC, 4, "#FFC107"),
        MoodType("🌟", "Glowing Star", MoodCategory.ENERGETIC, 5, "#FFD54F"),
        MoodType("✨", "Sparkles", MoodCategory.ENERGETIC, 4, "#FFECB3"),
        
        // SAD MOODS
        MoodType("😢", "Crying", MoodCategory.SAD, 1, "#F44336"),
        MoodType("😭", "Loud Crying", MoodCategory.SAD, 1, "#E57373"),
        MoodType("😔", "Pensive", MoodCategory.SAD, 2, "#EF9A9A"),
        MoodType("😞", "Disappointed", MoodCategory.SAD, 2, "#FFCDD2"),
        MoodType("😟", "Worried", MoodCategory.SAD, 2, "#FFEBEE"),
        MoodType("😕", "Confused", MoodCategory.SAD, 2, "#FCE4EC"),
        MoodType("🙁", "Slightly Frowning", MoodCategory.SAD, 2, "#F8BBD9"),
        MoodType("☹️", "Frowning", MoodCategory.SAD, 1, "#F48FB1"),
        MoodType("😣", "Persevering", MoodCategory.SAD, 2, "#F06292"),
        MoodType("😖", "Confounded", MoodCategory.SAD, 1, "#EC407A"),
        
        // TIRED MOODS
        MoodType("😴", "Sleeping", MoodCategory.TIRED, 2, "#9E9E9E"),
        MoodType("😪", "Sleepy", MoodCategory.TIRED, 2, "#BDBDBD"),
        MoodType("🥱", "Yawning", MoodCategory.TIRED, 2, "#E0E0E0"),
        MoodType("😵", "Dizzy", MoodCategory.TIRED, 2, "#EEEEEE"),
        MoodType("🤯", "Exploding Head", MoodCategory.TIRED, 2, "#F5F5F5"),
        MoodType("😩", "Weary", MoodCategory.TIRED, 2, "#FAFAFA"),
        MoodType("😫", "Tired", MoodCategory.TIRED, 2, "#FFFFFF"),
        
        // LOVED MOODS
        MoodType("💕", "Two Hearts", MoodCategory.LOVED, 5, "#E91E63"),
        MoodType("💖", "Sparkling Heart", MoodCategory.LOVED, 5, "#F06292"),
        MoodType("💗", "Growing Heart", MoodCategory.LOVED, 5, "#F48FB1"),
        MoodType("💘", "Heart Arrow", MoodCategory.LOVED, 5, "#F8BBD9"),
        MoodType("💝", "Heart Gift", MoodCategory.LOVED, 5, "#FCE4EC"),
        MoodType("💞", "Revolving Hearts", MoodCategory.LOVED, 5, "#FFEBEE"),
        MoodType("💟", "Heart Decoration", MoodCategory.LOVED, 4, "#FFF0F5"),
        MoodType("❤️", "Red Heart", MoodCategory.LOVED, 5, "#FF1744"),
        MoodType("🧡", "Orange Heart", MoodCategory.LOVED, 4, "#FF5722"),
        MoodType("💛", "Yellow Heart", MoodCategory.LOVED, 4, "#FFC107"),
        MoodType("💚", "Green Heart", MoodCategory.LOVED, 4, "#4CAF50"),
        MoodType("💙", "Blue Heart", MoodCategory.LOVED, 4, "#2196F3"),
        MoodType("💜", "Purple Heart", MoodCategory.LOVED, 4, "#9C27B0"),
        MoodType("🖤", "Black Heart", MoodCategory.LOVED, 3, "#424242"),
        MoodType("🤍", "White Heart", MoodCategory.LOVED, 4, "#E0E0E0"),
        MoodType("🤎", "Brown Heart", MoodCategory.LOVED, 3, "#8D6E63"),
        
        // ANXIOUS MOODS
        MoodType("😰", "Anxious", MoodCategory.ANXIOUS, 2, "#FF9800"),
        MoodType("😨", "Fearful", MoodCategory.ANXIOUS, 1, "#FF5722"),
        MoodType("😱", "Screaming", MoodCategory.ANXIOUS, 1, "#D32F2F"),
        MoodType("😳", "Flushed", MoodCategory.ANXIOUS, 2, "#F44336"),
        MoodType("😵‍💫", "Spiral Eyes", MoodCategory.ANXIOUS, 2, "#E57373"),
        MoodType("🤢", "Nauseated", MoodCategory.ANXIOUS, 1, "#EF5350"),
        MoodType("🤮", "Vomiting", MoodCategory.ANXIOUS, 1, "#E53935"),
        MoodType("🤧", "Sneezing", MoodCategory.ANXIOUS, 2, "#FF7043"),
        
        // CONFIDENT MOODS
        MoodType("😎", "Cool", MoodCategory.CONFIDENT, 4, "#3F51B5"),
        MoodType("🤓", "Nerdy", MoodCategory.CONFIDENT, 3, "#5C6BC0"),
        MoodType("🧐", "Monocle", MoodCategory.CONFIDENT, 3, "#7986CB"),
        MoodType("🤔", "Thinking", MoodCategory.CONFIDENT, 3, "#9FA8DA"),
        MoodType("🤨", "Raised Eyebrow", MoodCategory.CONFIDENT, 3, "#C5CAE9"),
        MoodType("😏", "Smirking", MoodCategory.CONFIDENT, 3, "#E8EAF6"),
        MoodType("😒", "Unamused", MoodCategory.CONFIDENT, 2, "#F3E5F5"),
        
        // NOSTALGIC MOODS
        MoodType("🥺", "Pleading", MoodCategory.NOSTALGIC, 3, "#9C27B0"),
        MoodType("😌", "Relieved", MoodCategory.NOSTALGIC, 3, "#BA68C8"),
        MoodType("😊", "Blushing", MoodCategory.NOSTALGIC, 4, "#CE93D8"),
        MoodType("🙂", "Slightly Smiling", MoodCategory.NOSTALGIC, 3, "#E1BEE7"),
        MoodType("😇", "Halo", MoodCategory.NOSTALGIC, 3, "#F3E5F5"),
        
        // GRATEFUL MOODS
        MoodType("🙏", "Praying", MoodCategory.GRATEFUL, 4, "#4CAF50"),
        MoodType("🤲", "Palms Up", MoodCategory.GRATEFUL, 4, "#66BB6A"),
        MoodType("👏", "Clapping", MoodCategory.GRATEFUL, 4, "#81C784"),
        MoodType("🙌", "Raising Hands", MoodCategory.GRATEFUL, 5, "#A5D6A7"),
        MoodType("👍", "Thumbs Up", MoodCategory.GRATEFUL, 4, "#C8E6C9"),
        MoodType("👌", "OK Hand", MoodCategory.GRATEFUL, 4, "#E8F5E8"),
        
        // FRUSTRATED MOODS
        MoodType("😤", "Huffing", MoodCategory.FRUSTRATED, 2, "#FF5722"),
        MoodType("😠", "Angry", MoodCategory.FRUSTRATED, 1, "#F44336"),
        MoodType("😡", "Pouting", MoodCategory.FRUSTRATED, 1, "#E53935"),
        MoodType("🤬", "Cursing", MoodCategory.FRUSTRATED, 1, "#D32F2F"),
        MoodType("👿", "Imp", MoodCategory.FRUSTRATED, 1, "#C62828"),
        MoodType("😈", "Smiling Imp", MoodCategory.FRUSTRATED, 2, "#B71C1C"),
        
        // PEACEFUL MOODS
        MoodType("🕊️", "Dove", MoodCategory.PEACEFUL, 4, "#E3F2FD"),
        MoodType("🌸", "Cherry Blossom", MoodCategory.PEACEFUL, 4, "#FCE4EC"),
        MoodType("🌺", "Hibiscus", MoodCategory.PEACEFUL, 4, "#F8BBD9"),
        MoodType("🌻", "Sunflower", MoodCategory.PEACEFUL, 4, "#FFF9C4"),
        MoodType("🌷", "Tulip", MoodCategory.PEACEFUL, 4, "#F1F8E9"),
        MoodType("🌹", "Rose", MoodCategory.PEACEFUL, 4, "#FFEBEE"),
        MoodType("🌼", "Daisy", MoodCategory.PEACEFUL, 4, "#FFFDE7"),
        MoodType("🌿", "Herb", MoodCategory.PEACEFUL, 4, "#E8F5E8"),
        MoodType("🍀", "Four Leaf Clover", MoodCategory.PEACEFUL, 4, "#C8E6C9"),
        MoodType("🌱", "Seedling", MoodCategory.PEACEFUL, 4, "#A5D6A7"),
        
        // MOTIVATED MOODS
        MoodType("💪", "Flexed Biceps", MoodCategory.MOTIVATED, 5, "#FF5722"),
        MoodType("🎯", "Direct Hit", MoodCategory.MOTIVATED, 5, "#FF9800"),
        MoodType("🏆", "Trophy", MoodCategory.MOTIVATED, 5, "#FFC107"),
        MoodType("🥇", "Gold Medal", MoodCategory.MOTIVATED, 5, "#FFD54F"),
        MoodType("🏅", "Sports Medal", MoodCategory.MOTIVATED, 4, "#FFECB3"),
        MoodType("🎖️", "Military Medal", MoodCategory.MOTIVATED, 4, "#FFF3E0"),
        MoodType("⚡", "High Voltage", MoodCategory.MOTIVATED, 5, "#FF8F00"),
        MoodType("🔥", "Fire", MoodCategory.MOTIVATED, 5, "#FF6F00"),
        MoodType("🚀", "Rocket", MoodCategory.MOTIVATED, 5, "#FFA000"),
        MoodType("💎", "Gem Stone", MoodCategory.MOTIVATED, 5, "#E1F5FE")
    )
    
    fun getMoodsByCategory(category: MoodCategory): List<MoodType> {
        return allMoods.filter { it.category == category }
    }
    
    fun getMoodByEmoji(emoji: String): MoodType? {
        return allMoods.find { it.emoji == emoji }
    }
    
    fun getRandomMoods(count: Int): List<MoodType> {
        return allMoods.shuffled().take(count)
    }
}


