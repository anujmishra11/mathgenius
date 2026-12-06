package com.gathin.mathtutor;

/**
 * 25-fruit progression unlocked every 10 solved practice questions (up to 250 questions).
 * Includes rarity tier, display color, and kid-friendly fun facts for My Fruit Book.
 */
final class FruitCatalog {

    static final int QUESTIONS_PER_FRUIT = 10;
    static final int MAX_FRUITS = 25;

    static final class Fruit {
        final int index;
        final String emoji;
        final String name;
        final String rarity;
        final int color;
        final String funFact;

        Fruit(int index, String emoji, String name, String rarity, int color, String funFact) {
            this.index = index;
            this.emoji = emoji;
            this.name = name;
            this.rarity = rarity;
            this.color = color;
            this.funFact = funFact;
        }

        int requiredSolved() {
            return (index + 1) * QUESTIONS_PER_FRUIT;
        }
    }

    static final Fruit[] FRUITS = {
            new Fruit(0, "🍎", "Apple", "Common", 0xFFEF4444, "Apples float in water because 25% of their volume is air!"),
            new Fruit(1, "🍌", "Banana", "Common", 0xFFFACC15, "Bananas grow pointing upward toward the sun, not down!"),
            new Fruit(2, "🍊", "Orange", "Common", 0xFFF97316, "Orange trees can live and bear fruit for over 100 years."),
            new Fruit(3, "🍐", "Pear", "Common", 0xFF84CC16, "Pears ripen best off the tree, from the inside out."),
            new Fruit(4, "🍑", "Peach", "Common", 0xFFFB7185, "Peaches and nectarines are almost identical twins—one is fuzzy!"),
            new Fruit(5, "🍍", "Pineapple", "Uncommon", 0xFFEAB308, "A single pineapple takes nearly 2 years to grow!"),
            new Fruit(6, "🥭", "Mango", "Uncommon", 0xFFF59E0B, "Mangoes are related to cashews and pistachios."),
            new Fruit(7, "🥝", "Kiwi", "Uncommon", 0xFF65A30D, "One small kiwi has more vitamin C than a whole orange!"),
            new Fruit(8, "🍓", "Strawberry", "Uncommon", 0xFFF43F5E, "Strawberries are the only fruit with seeds on the outside—about 200 each!"),
            new Fruit(9, "🍇", "Grapes", "Uncommon", 0xFFA855F7, "Grapes are made of about 80% water."),
            new Fruit(10, "🍉", "Watermelon", "Rare", 0xFF10B981, "Watermelons are both a fruit and a vegetable in the gourd family!"),
            new Fruit(11, "🍒", "Cherries", "Rare", 0xFFE11D48, "A cherry tree can produce up to 7,000 cherries in one season."),
            new Fruit(12, "🫐", "Blueberries", "Rare", 0xFF3B82F6, "Blueberries are one of the only naturally blue foods."),
            new Fruit(13, "🥥", "Coconut", "Rare", 0xFFD6D3D1, "Coconuts can float across whole oceans and sprout on new islands!"),
            new Fruit(14, "🍈", "Melon", "Rare", 0xFF34D399, "Honeydew melons grow on vines along the ground."),
            new Fruit(15, "🍋", "Lemon", "Epic", 0xFFFDE047, "Lemons actually contain more sugar than strawberries, hidden by sour juice!"),
            new Fruit(16, "🍏", "Green Apple", "Epic", 0xFF4ADE80, "Granny Smith apples were discovered by chance in Australia in 1868."),
            new Fruit(17, "🍅", "Heirloom Tomato", "Epic", 0xFFFB923C, "Botanically, tomatoes are fruits because they grow from flowers with seeds!"),
            new Fruit(18, "🫒", "Olive", "Epic", 0xFFA3E635, "Some olive trees in the Mediterranean are over 2,000 years old."),
            new Fruit(19, "🫑", "Sweet Bell", "Epic", 0xFF22C55E, "Green, yellow, and red bell peppers are the same fruit at different ripeness!"),
            new Fruit(20, "🌰", "Chestnut", "Mythic", 0xFFD97706, "Chestnuts have spiky outer burrs like little hedgehogs."),
            new Fruit(21, "🌶️", "Ember Pepper", "Mythic", 0xFFDC2626, "Birds cannot taste spice, so they spread pepper seeds everywhere!"),
            new Fruit(22, "🐉", "Dragon Fruit", "Mythic", 0xFFEC4899, "Dragon fruit flowers bloom only at night and close by sunrise!"),
            new Fruit(23, "✨", "Passion Fruit", "Legendary", 0xFFC084FC, "Passion fruit vines can grow 20 feet in a single year."),
            new Fruit(24, "🏆", "Golden Legendary Fruit", "Legendary", 0xFFFBBF24, "You solved 250+ problems! True Math Kangaroo Champion!")
    };

    private FruitCatalog() {}

    static int countUnlocked(int totalSolved) {
        if (totalSolved <= 0) return 0;
        return Math.min(MAX_FRUITS, totalSolved / QUESTIONS_PER_FRUIT);
    }

    static int solvedTowardNext(int totalSolved) {
        if (countUnlocked(totalSolved) >= MAX_FRUITS) return QUESTIONS_PER_FRUIT;
        return totalSolved % QUESTIONS_PER_FRUIT;
    }

    static int remainingForNext(int totalSolved) {
        if (countUnlocked(totalSolved) >= MAX_FRUITS) return 0;
        return QUESTIONS_PER_FRUIT - solvedTowardNext(totalSolved);
    }
}
