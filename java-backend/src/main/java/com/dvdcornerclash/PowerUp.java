package com.dvdcornerclash;

/**
 * Shared prediction-mode shop catalogue. Networking code can use this enum to
 * validate a purchase before broadcasting its visual effect to the clients.
 */
public enum PowerUp {
    MINI_LOGO("Mini Logo Bet", 15, 15, 0),
    ANGLE_SCRAMBLE("Angle Scramble", 55, 150, 0),
    TURBO("Turbo", 28, 25, 15),
    SLOW_FIELD("Slow Field", 22, 25, 15),
    GROW("Grow", 24, 25, 15),
    SHRINK("Shrink", 20, 25, 15),
    FIRE_DODGE("Fire Dodge", 36, 75, 60);

    private final String displayName;
    private final int price;
    private final int cooldownSeconds;
    private final int effectSeconds;

    PowerUp(String displayName, int price, int cooldownSeconds, int effectSeconds) {
        this.displayName = displayName;
        this.price = price;
        this.cooldownSeconds = cooldownSeconds;
        this.effectSeconds = effectSeconds;
    }

    public String displayName() { return displayName; }
    public int price() { return price; }
    public int cooldownSeconds() { return cooldownSeconds; }
    public int effectSeconds() { return effectSeconds; }

    public boolean canBuy(GameCore.Player player, long cooldownEndsAtMillis, long nowMillis) {
        return player.discs() >= price && nowMillis >= cooldownEndsAtMillis;
    }

    public long nextCooldownAt(long nowMillis) {
        return nowMillis + cooldownSeconds * 1_000L;
    }
}
