package com.hysteria.practice.match.bot;

public enum BotDifficulty {
    EASY("Easy", "&a", 5, 2.0D, 0.18D, 1.5D),
    MEDIUM("Medium", "&e", 10, 3.0D, 0.24D, 2.0D),
    HARD("Hard", "&6", 15, 4.0D, 0.30D, 2.8D),
    EXPERT("Expert", "&c", 20, 5.0D, 0.34D, 3.0D),
    HACKER("Hacker", "&4", 25, 7.0D, 0.42D, 3.2D);

    private final String displayName;
    private final String color;
    private final int cps;
    private final double damage;
    private final double moveSpeed;
    private final double attackRange;

    BotDifficulty(String displayName, String color, int cps, double damage, double moveSpeed, double attackRange) {
        this.displayName = displayName;
        this.color = color;
        this.cps = cps;
        this.damage = damage;
        this.moveSpeed = moveSpeed;
        this.attackRange = attackRange;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getColor() {
        return color;
    }

    public int getCps() {
        return cps;
    }

    public double getDamage() {
        return damage;
    }

    public double getMoveSpeed() {
        return moveSpeed;
    }

    public double getAttackRange() {
        return attackRange;
    }
}
