package com.mythicpowers.listener;

import com.mythicpowers.MythicPowers;
import com.mythicpowers.power.AbilitySpec;
import com.mythicpowers.power.Combo;
import com.mythicpowers.power.Power;
import com.mythicpowers.util.Keys;
import com.mythicpowers.util.Text;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.title.Title;
import org.bukkit.Bukkit;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitTask;

import java.time.Duration;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * "Press a key" in /power keybinds: for a few seconds the next key (or Shift combo) a player presses becomes the key
 * of one ability, instead of doing what it normally does. PlayerListener hands every key to this first.
 *
 * Only keys Minecraft sends to a server can arrive (see Combo). When nothing arrives in time, the player is told how to
 * put a Minecraft control on the key they wanted (Options -> Controls -> Key Binds), so in the end any key works.
 */
public final class KeyCapture {

    /** How long a player has to press the key. */
    private static final int SECONDS = 10;

    private static final class Waiting {
        final Power power;
        final int ability;
        BukkitTask timeout;
        /** Shows the seconds left above the hotbar. */
        BukkitTask countdown;
        /** Taps of the swap key (F) counted so far, and whether Shift was held for them. */
        int swapTaps;
        boolean swapSneak;
        BukkitTask swapTask;
        /** The tick Shift was last pressed, to spot a double-tap of Shift. */
        int lastShift = Integer.MIN_VALUE / 2;

        Waiting(Power power, int ability) {
            this.power = power;
            this.ability = ability;
        }
    }

    private final MythicPowers plugin;
    private final Map<UUID, Waiting> waiting = new HashMap<>();

    public KeyCapture(MythicPowers plugin) {
        this.plugin = plugin;
    }

    /** True while this player's next key becomes a keybind. */
    public boolean active(Player p) {
        return waiting.containsKey(p.getUniqueId());
    }

    /** Waits for the key this player wants for one ability of their power. */
    public void start(Player p, Power power, int ability) {
        cancel(p);
        Waiting w = new Waiting(power, ability);
        UUID id = p.getUniqueId();
        waiting.put(id, w);
        p.closeInventory();

        AbilitySpec a = plugin.powers().spec(power, ability);
        p.showTitle(Title.title(
                Component.text("⌨ Press a key", NamedTextColor.YELLOW).decoration(TextDecoration.BOLD, true),
                Component.text("for " + a.name(), power.theme().text()),
                Title.Times.times(Duration.ofMillis(150), Duration.ofMillis(2500), Duration.ofMillis(400))));
        // the menu is closed now, so chat shows which keys work while they press one
        p.sendMessage(Text.msg(Component.text("Keys you can choose for ", NamedTextColor.GRAY)
                .append(Component.text(a.name(), power.theme().text()).decoration(TextDecoration.BOLD, true))
                .append(Component.text(":", NamedTextColor.GRAY))));
        for (Component line : Keys.choices(false)) p.sendMessage(Component.text("  ").append(line));
        p.sendMessage(Component.text("  Any other key (like R): put one of these controls on it first in ", NamedTextColor.GRAY)
                .append(Component.text("Esc → Options → Controls → Key Binds", NamedTextColor.YELLOW))
                .append(Component.text(".", NamedTextColor.GRAY)));
        p.sendMessage(Component.text("  ⌨ Press your key now (" + SECONDS + " seconds).", NamedTextColor.GREEN)
                .decoration(TextDecoration.BOLD, true));
        p.playSound(p.getLocation(), Sound.BLOCK_NOTE_BLOCK_HAT, 0.8f, 1.4f);

        // the seconds left, above the hotbar (a flash, so the cooldown HUD doesn't cover it)
        final int[] left = {SECONDS};
        w.countdown = Bukkit.getScheduler().runTaskTimer(plugin, () -> {
            if (waiting.get(id) != w || !p.isOnline() || left[0] <= 0) return;
            plugin.powers().flash(p, Component.text("⌨ Press your key for ", NamedTextColor.YELLOW)
                    .append(Component.text(a.name(), power.theme().text()).decoration(TextDecoration.BOLD, true))
                    .append(Component.text("  " + left[0] + "s", NamedTextColor.WHITE)), 30);
            left[0]--;
        }, 0L, 20L);
        w.timeout = Bukkit.getScheduler().runTaskLater(plugin, () -> {
            if (waiting.get(id) == w && p.isOnline()) timeout(p, w);
        }, SECONDS * 20L);
    }

    /** Stops waiting for this player's key (nothing is saved). */
    public void cancel(Player p) {
        if (forget(p.getUniqueId())) plugin.powers().clearFlash(p);
    }

    /** Stops waiting (also when a player leaves). True if this player was waiting. */
    public boolean forget(UUID id) {
        Waiting w = waiting.remove(id);
        if (w == null) return false;
        if (w.timeout != null) w.timeout.cancel();
        if (w.countdown != null) w.countdown.cancel();
        if (w.swapTask != null) w.swapTask.cancel();
        return true;
    }

    // ------------------------------------------------------------------ keys (from PlayerListener)

    /** The swap key (F). Counted like a cast, so 1-3 taps can be saved. True = it was used here (don't swap hands). */
    public boolean swap(Player p, boolean sneak, int tapWindow) {
        Waiting w = waiting.get(p.getUniqueId());
        if (w == null) return false;
        if (w.swapTaps > 0 && w.swapSneak != sneak) {
            // Shift changed between taps: save what was tapped so far
            save(p, w, Combo.swap(w.swapSneak, w.swapTaps));
            return true;
        }
        w.swapSneak = sneak;
        w.swapTaps++;
        if (w.swapTask != null) w.swapTask.cancel();
        if (w.swapTaps >= 3) {
            save(p, w, Combo.swap(sneak, 3));
            return true;
        }
        UUID id = p.getUniqueId();
        w.swapTask = Bukkit.getScheduler().runTaskLater(plugin, () -> {
            if (waiting.get(id) == w && p.isOnline()) save(p, w, Combo.swap(w.swapSneak, w.swapTaps));
        }, tapWindow);
        return true;
    }

    /** The drop key (Q). True = it was used here (don't drop the item). */
    public boolean drop(Player p, boolean sneak) {
        Waiting w = waiting.get(p.getUniqueId());
        if (w == null) return false;
        if (sneak) save(p, w, Combo.SHIFT_Q);
        else hint(p, Component.text("Q on its own drops items: hold ", NamedTextColor.GOLD)
                .append(Keys.sneak()).append(Component.text(" with it.", NamedTextColor.GOLD)));
        return true;
    }

    /** A left click at the air. True = it was used here. */
    public boolean click(Player p, boolean sneak) {
        Waiting w = waiting.get(p.getUniqueId());
        if (w == null) return false;
        if (sneak) save(p, w, Combo.SHIFT_CLICK);
        else hint(p, Component.text("A click on its own attacks: hold ", NamedTextColor.GOLD)
                .append(Keys.sneak()).append(Component.text(" with it.", NamedTextColor.GOLD)));
        return true;
    }

    /** A hotbar key (1-9). True = it was used here (don't change the selected slot). */
    public boolean hotbar(Player p, boolean sneak, int number) {
        Waiting w = waiting.get(p.getUniqueId());
        if (w == null) return false;
        Combo c = Combo.hotbar(number);
        if (!sneak || c == null) {
            hint(p, Component.text("Number keys pick your hotbar slot: hold ", NamedTextColor.GOLD)
                    .append(Keys.sneak()).append(Component.text(" with it.", NamedTextColor.GOLD)));
            return false;
        }
        save(p, w, c);
        return true;
    }

    /** Shift, Jump and Sprint going down (shiftHeld = Shift is held right now). */
    public void input(Player p, boolean shiftDown, boolean jumpDown, boolean sprintDown, boolean shiftHeld, int tapWindow) {
        Waiting w = waiting.get(p.getUniqueId());
        if (w == null) return;
        if (shiftDown) {
            int now = Bukkit.getCurrentTick();
            if (now - w.lastShift <= tapWindow) {
                save(p, w, Combo.DOUBLE_SHIFT);
                return;
            }
            w.lastShift = now;
        }
        // Jump and Sprint on their own just move you, so only count them with Shift
        if (!shiftHeld) return;
        if (jumpDown) save(p, w, Combo.SHIFT_JUMP);
        else if (sprintDown) save(p, w, Combo.SHIFT_SPRINT);
    }

    // ------------------------------------------------------------------ saving

    private void save(Player p, Waiting w, Combo combo) {
        forget(p.getUniqueId());
        Power power = plugin.powers().get(p);
        if (power != w.power || w.ability > power.abilityCount() || !plugin.powers().customKeys()) {
            plugin.powers().clearFlash(p);
            p.sendMessage(Text.msg("Nothing was saved: your power or the server's settings changed. Try /power keybinds again.",
                    NamedTextColor.RED));
            return;
        }
        Combo[] before = plugin.powers().combos(p, power);
        Combo old = before[w.ability - 1];
        int other = Combo.slotOf(before, combo);
        plugin.powers().setCombo(p, power, w.ability, combo);

        AbilitySpec a = plugin.powers().spec(power, w.ability);
        Component msg = Component.text("✔ ", NamedTextColor.GREEN)
                .append(Component.text(a.name(), power.theme().text()).decoration(TextDecoration.BOLD, true))
                .append(Component.text(" is now on ", NamedTextColor.GRAY))
                .append(Keys.combo(combo, NamedTextColor.YELLOW));
        if (other > 0 && other != w.ability) {
            msg = msg.append(Component.text(". " + plugin.powers().spec(power, other).name() + " had it, so it gets ", NamedTextColor.GRAY))
                    .append(Keys.combo(old, NamedTextColor.YELLOW));
        }
        p.sendMessage(Text.msg(msg));
        // replaces the countdown above the hotbar
        plugin.powers().flash(p, Component.text("✔ " + a.name() + ": ", NamedTextColor.GREEN)
                .append(Keys.combo(combo, NamedTextColor.YELLOW)), 40);
        p.showTitle(Title.title(Component.text("✔ Saved", NamedTextColor.GREEN).decoration(TextDecoration.BOLD, true),
                Keys.combo(combo, NamedTextColor.YELLOW),
                Title.Times.times(Duration.ofMillis(100), Duration.ofMillis(1200), Duration.ofMillis(300))));
        p.playSound(p.getLocation(), Sound.BLOCK_NOTE_BLOCK_PLING, 0.8f, 1.6f);
        Bukkit.getScheduler().runTask(plugin, () -> {
            if (p.isOnline()) plugin.gui().openKeys(p);
        });
    }

    /** Nothing the server can see was pressed in time: explain how to use any key. */
    private void timeout(Player p, Waiting w) {
        if (w.swapTaps > 0) {
            save(p, w, Combo.swap(w.swapSneak, w.swapTaps));
            return;
        }
        forget(p.getUniqueId());
        AbilitySpec a = plugin.powers().spec(w.power, Math.min(w.ability, w.power.abilityCount()));
        plugin.powers().flash(p, Component.text("✖ No key arrived, so nothing changed (see chat)", NamedTextColor.RED), 60);
        p.sendMessage(Text.msg(Component.text("No key arrived for " + a.name() + ", so nothing changed.", NamedTextColor.RED)));
        p.sendMessage(Component.text("  Minecraft only sends some keys to a server: ", NamedTextColor.GRAY)
                .append(Keys.offhand().color(NamedTextColor.YELLOW)).append(Component.text(", ", NamedTextColor.GRAY))
                .append(Keys.drop().color(NamedTextColor.YELLOW)).append(Component.text(", ", NamedTextColor.GRAY))
                .append(Keys.sneak().color(NamedTextColor.YELLOW)).append(Component.text(", ", NamedTextColor.GRAY))
                .append(Keys.jump().color(NamedTextColor.YELLOW)).append(Component.text(", ", NamedTextColor.GRAY))
                .append(Keys.sprint().color(NamedTextColor.YELLOW)).append(Component.text(", clicks and your hotbar keys.", NamedTextColor.GRAY)));
        p.sendMessage(Component.text("  To use any other key (like R), put a control on it first: ", NamedTextColor.GRAY)
                .append(Component.text("Esc → Options → Controls → Key Binds", NamedTextColor.YELLOW))
                .append(Component.text(", for example \"Swap Item With Offhand\" on R. Then press R here.", NamedTextColor.GRAY)));
        p.sendMessage(Component.text("  ▶ Click here to try again", NamedTextColor.YELLOW).decoration(TextDecoration.BOLD, true)
                .clickEvent(ClickEvent.runCommand("/power keybinds")));
        p.playSound(p.getLocation(), Sound.BLOCK_NOTE_BLOCK_BASS, 0.7f, 0.8f);
    }

    /** A short tip above the hotbar while waiting. */
    private void hint(Player p, Component text) {
        plugin.powers().flash(p, text, 50);
    }
}
