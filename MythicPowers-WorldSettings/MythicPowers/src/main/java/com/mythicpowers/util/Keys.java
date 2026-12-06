package com.mythicpowers.util;

import com.mythicpowers.power.Combo;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.format.TextDecoration;

import java.util.ArrayList;
import java.util.List;

/**
 * Keybind text that each player's own game fills in with THEIR key.
 * If someone rebinds "Swap Item With Offhand" to G, they see G, not F.
 */
public final class Keys {

    private Keys() {}

    public static Component offhand() {
        return Component.keybind("key.swapOffhand");
    }

    public static Component sneak() {
        return Component.keybind("key.sneak");
    }

    public static Component drop() {
        return Component.keybind("key.drop");
    }

    public static Component attack() {
        return Component.keybind("key.attack");
    }

    public static Component jump() {
        return Component.keybind("key.jump");
    }

    public static Component sprint() {
        return Component.keybind("key.sprint");
    }

    /** The player's own key for hotbar slot 1-9. */
    public static Component hotbar(int number) {
        return Component.keybind("key.hotbar." + Math.max(1, Math.min(9, number)));
    }

    /**
     * Every key a player can choose for an ability (/power keybinds), one line each, with the player's own key names:
     * "• Hold Shift + tap F 1, 2 or 3 times". withNone adds "No key". The keybind menus, "Press a key" and /power help
     * all show this list, so it must match the keys in Combo.
     */
    public static List<Component> choices(boolean withNone) {
        List<Component> out = new ArrayList<>();
        out.add(choice(gray("Tap "), yellow(offhand()), gray(" 1, 2 or 3 times")));
        out.add(choice(gray("Hold "), yellow(sneak()), gray(" + tap "), yellow(offhand()), gray(" 1, 2 or 3 times")));
        out.add(choice(gray("Hold "), yellow(sneak()), gray(" + a hotbar key, "), yellow(hotbar(1)), gray(" to "), yellow(hotbar(9))));
        out.add(choice(gray("Hold "), yellow(sneak()), gray(" + "), yellow(drop()), gray(" (drop)")));
        out.add(choice(gray("Hold "), yellow(sneak()), gray(" + "), yellow(attack()), gray(" at the air")));
        out.add(choice(gray("Hold "), yellow(sneak()), gray(" + "), yellow(jump()), gray(" (jump)")));
        out.add(choice(gray("Hold "), yellow(sneak()), gray(" + "), yellow(sprint()), gray(" (sprint)")));
        out.add(choice(gray("Double-tap "), yellow(sneak())));
        if (withNone) out.add(choice(gray("No key: type "), Component.text("/power cast", NamedTextColor.YELLOW)));
        return out;
    }

    /** choices() as one block for a hover in chat, with a title and the way to use any other key. */
    public static Component choicesHover() {
        TextComponent.Builder b = Component.text()
                .append(Component.text("Keys you can choose:", NamedTextColor.GOLD).decoration(TextDecoration.BOLD, true));
        for (Component c : choices(true)) b.append(Component.newline()).append(c);
        b.append(Component.newline())
                .append(gray("Any other key (like R): put one of these"))
                .append(Component.newline())
                .append(gray("controls on it in Options → Controls → Key Binds."))
                .append(Component.newline()).append(Component.newline())
                .append(Component.text("Click to open your keybinds", NamedTextColor.YELLOW));
        return b.build();
    }

    /** One line of choices(): a bullet, then the parts. */
    private static Component choice(Component... parts) {
        TextComponent.Builder b = Component.text().append(Component.text("• ", NamedTextColor.DARK_GRAY));
        for (Component part : parts) b.append(part);
        return b.build();
    }

    private static Component gray(String text) {
        return Component.text(text, NamedTextColor.GRAY);
    }

    private static Component yellow(Component key) {
        return key.color(NamedTextColor.YELLOW);
    }

    private static final String[] SUPER = {"", "", "²", "³"};
    private static final String[] TIMES = {"", "", " ×2", " ×3"};

    private static int taps(Combo combo) {
        return Math.max(1, Math.min(3, combo.taps()));
    }

    /** The key a combo presses: the player's own swap-offhand, drop, attack, sneak, jump, sprint or hotbar key. */
    private static Component key(Combo combo) {
        return switch (combo.key()) {
            case DROP -> drop();
            case ATTACK -> attack();
            case SNEAK -> sneak();
            case JUMP -> jump();
            case SPRINT -> sprint();
            case HOTBAR -> hotbar(combo.hotbar());
            default -> offhand();
        };
    }

    /**
     * e.g. [F], [Shift + F], [Shift + F ×2], [Shift + Q], [Shift + Left Button], [Shift ×2], [Shift + Space],
     * [Shift + Left Control], [Shift + 4], [no key].
     */
    public static Component combo(Combo combo, TextColor color) {
        Component inner;
        if (combo.key() == Combo.Key.NONE) {
            inner = Component.text("no key", color);
        } else {
            TextComponent.Builder b = Component.text();
            if (combo.sneak()) b.append(sneak()).append(Component.text(" + "));
            b.append(key(combo));
            if (taps(combo) > 1) b.append(Component.text(TIMES[taps(combo)]));
            inner = b.build().color(color);
        }
        return Component.text("[", NamedTextColor.DARK_GRAY)
                .append(inner)
                .append(Component.text("]", NamedTextColor.DARK_GRAY));
    }

    /** Tiny version for the compact HUD: F, ⇧F, F², ⇧F², ⇧F³, ⇧Q, ⇧Click, ⇧⇧, ⇧Space, ⇧Left Control, ⇧4, and ⌨ for no key. */
    public static Component shortCombo(Combo combo, TextColor color) {
        TextComponent.Builder b = Component.text();
        switch (combo.key()) {
            case NONE -> b.append(Component.text("⌨"));
            case ATTACK -> b.append(Component.text(combo.sneak() ? "⇧Click" : "Click"));
            case SNEAK -> b.append(Component.text("⇧⇧"));
            default -> {
                if (combo.sneak()) b.append(Component.text("⇧"));
                b.append(key(combo));
                if (taps(combo) > 1) b.append(Component.text(SUPER[taps(combo)]));
            }
        }
        return b.build().color(color);
    }

    /**
     * Full sentence for menus and chat, e.g. "Hold Shift and double-tap F", "Double-tap Shift", or "Type /power cast 3"
     * for no key.
     */
    public static Component howTo(Combo combo, int slot, TextColor color) {
        if (combo.key() == Combo.Key.NONE) {
            return Component.text("Type ", NamedTextColor.GRAY).append(Component.text("/power cast " + slot, color));
        }
        String tap = switch (taps(combo)) {
            case 2 -> "double-tap ";
            case 3 -> "triple-tap ";
            default -> "press ";
        };
        Component key = key(combo).color(color);
        if (!combo.sneak()) {
            String first = Character.toUpperCase(tap.charAt(0)) + tap.substring(1);
            return Component.text(first, NamedTextColor.GRAY).append(key);
        }
        return Component.text("Hold ", NamedTextColor.GRAY).append(sneak().color(color))
                .append(Component.text(" and " + tap, NamedTextColor.GRAY)).append(key);
    }
}
