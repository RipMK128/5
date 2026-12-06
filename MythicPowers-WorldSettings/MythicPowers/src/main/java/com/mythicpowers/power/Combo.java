package com.mythicpowers.power;

import java.util.Locale;

/**
 * One way to cast an ability: a key, maybe while holding Shift, maybe tapped more than once. Every player picks one
 * for each of their abilities with /power keybinds (or /power -> Controls); controls.layout gives the ones everybody
 * starts with.
 *
 * These are all the keys a server can see: Minecraft only tells it when a player swaps hands, drops an item, clicks,
 * picks a hotbar slot or presses a movement key (sneak, jump, sprint), never which other keys they press. A player can
 * still move "Swap Item With Offhand", "Drop Selected Item", "Sneak", "Jump", "Sprint", "Attack/Destroy" or a
 * "Hotbar Slot" to any key or mouse button in their own Minecraft controls, so any key works; the menus and the HUD
 * show their own keys. "Press a key" in /power keybinds saves whichever of these a player presses (KeyCapture).
 *
 * The names are saved in each player's data, so never rename one.
 */
public enum Combo {
    SHIFT_F(Key.SWAP, true, 1),
    SHIFT_F2(Key.SWAP, true, 2),
    SHIFT_F3(Key.SWAP, true, 3),
    F(Key.SWAP, false, 1),
    F2(Key.SWAP, false, 2),
    F3(Key.SWAP, false, 3),
    /** The drop key while sneaking. Only works while holding an item (with an empty hand the game sends nothing). */
    SHIFT_Q(Key.DROP, true, 1),
    /** A left click at the air while sneaking (hitting a mob or a player doesn't count). */
    SHIFT_CLICK(Key.ATTACK, true, 1),
    /** Tapping the sneak key twice quickly. */
    DOUBLE_SHIFT(Key.SNEAK, false, 2),
    /** The jump key while sneaking (the player jumps too). */
    SHIFT_JUMP(Key.JUMP, true, 1),
    /** The sprint key while sneaking (you can't sprint while sneaking, so it does nothing else). */
    SHIFT_SPRINT(Key.SPRINT, true, 1),
    /**
     * A hotbar key (1-9) while sneaking. That key then casts instead of picking the slot while the player sneaks.
     * Scrolling onto that slot while sneaking casts too (the server can't tell the two apart), and it does nothing
     * while that slot is already the selected one (the game sends nothing then).
     */
    SHIFT_1(Key.HOTBAR, true, 1, 1),
    SHIFT_2(Key.HOTBAR, true, 1, 2),
    SHIFT_3(Key.HOTBAR, true, 1, 3),
    SHIFT_4(Key.HOTBAR, true, 1, 4),
    SHIFT_5(Key.HOTBAR, true, 1, 5),
    SHIFT_6(Key.HOTBAR, true, 1, 6),
    SHIFT_7(Key.HOTBAR, true, 1, 7),
    SHIFT_8(Key.HOTBAR, true, 1, 8),
    SHIFT_9(Key.HOTBAR, true, 1, 9),
    /** No key: the ability is only cast with /power cast. */
    NONE(Key.NONE, false, 0);

    /**
     * The key a combo uses: Swap Item With Offhand (F), Drop Selected Item (Q), Attack (left click), Sneak (Shift),
     * Jump (Space), Sprint (Ctrl), a hotbar key (1-9), or none.
     */
    public enum Key { SWAP, DROP, ATTACK, SNEAK, JUMP, SPRINT, HOTBAR, NONE }

    private final Key key;
    private final boolean sneak;
    private final int taps;
    /** HOTBAR: which hotbar key (1-9). 0 for every other key. */
    private final int hotbar;

    Combo(Key key, boolean sneak, int taps) {
        this(key, sneak, taps, 0);
    }

    Combo(Key key, boolean sneak, int taps, int hotbar) {
        this.key = key;
        this.sneak = sneak;
        this.taps = taps;
        this.hotbar = hotbar;
    }

    public Key key() { return key; }
    public boolean sneak() { return sneak; }
    public int taps() { return taps; }
    public int hotbar() { return hotbar; }

    /** Shift + this hotbar key (1-9). Null for any other number. */
    public static Combo hotbar(int number) {
        for (Combo c : values()) {
            if (c.key == Key.HOTBAR && c.hotbar == number) return c;
        }
        return null;
    }

    /** The swap key (F) tapped this many times (1-3), with or without Shift. */
    public static Combo swap(boolean sneak, int taps) {
        int t = Math.max(1, Math.min(3, taps));
        for (Combo c : values()) {
            if (c.key == Key.SWAP && c.sneak == sneak && c.taps == t) return c;
        }
        return sneak ? SHIFT_F : F;
    }

    /** The most taps of the swap key these combos use with (or without) Shift. 0 = the key isn't used like that. */
    public static int maxTaps(Combo[] combos, boolean sneak) {
        int max = 0;
        for (Combo c : combos) {
            if (c.key == Key.SWAP && c.sneak == sneak) max = Math.max(max, c.taps);
        }
        return max;
    }

    /** Which ability (1-based) this many taps of the swap key cast: the exact count, else the closest lower one. 0 = none. */
    public static int slotFor(Combo[] combos, boolean sneak, int taps) {
        int best = 0, bestTaps = 0;
        for (int i = 0; i < combos.length; i++) {
            Combo c = combos[i];
            if (c.key != Key.SWAP || c.sneak != sneak || c.taps > taps) continue;
            if (c.taps > bestTaps) {
                bestTaps = c.taps;
                best = i + 1;
            }
        }
        return best;
    }

    /** Which ability (1-based) is cast with this combo. 0 = none. */
    public static int slotOf(Combo[] combos, Combo combo) {
        if (combo == NONE) return 0;
        for (int i = 0; i < combos.length; i++) {
            if (combos[i] == combo) return i + 1;
        }
        return 0;
    }

    /** Reads combos saved with format(), for a power with this many abilities. Null if they don't fit. */
    public static Combo[] parse(String raw, int count) {
        if (raw == null || raw.isBlank()) return null;
        String[] parts = raw.split(",");
        if (parts.length != count) return null;
        Combo[] out = new Combo[count];
        for (int i = 0; i < count; i++) {
            try {
                out[i] = valueOf(parts[i].trim().toUpperCase(Locale.ROOT));
            } catch (IllegalArgumentException e) {
                return null;
            }
            // one key never casts two abilities
            for (int j = 0; j < i; j++) {
                if (out[i] != NONE && out[j] == out[i]) return null;
            }
        }
        return out;
    }

    /** How a player's own keys are saved: "SHIFT_F,SHIFT_F2,F2". */
    public static String format(Combo[] combos) {
        StringBuilder b = new StringBuilder();
        for (Combo c : combos) {
            if (b.length() > 0) b.append(',');
            b.append(c.name());
        }
        return b.toString();
    }
}
