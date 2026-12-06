package com.mythicpowers.listener;

import com.mythicpowers.MythicPowers;
import com.mythicpowers.combat.Combat;
import com.mythicpowers.fx.Fx;
import com.mythicpowers.power.AbilitySpec;
import com.mythicpowers.power.Combo;
import com.mythicpowers.power.Passive;
import com.mythicpowers.power.Power;
import com.mythicpowers.power.PowerManager;
import com.mythicpowers.power.Theme;
import com.mythicpowers.util.Keys;
import com.mythicpowers.util.Text;
import io.papermc.paper.event.player.PrePlayerAttackEntityEvent;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.title.Title;
import org.bukkit.Bukkit;
import org.bukkit.Input;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.SoundCategory;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.entity.EntityPotionEffectEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.PlayerChangedWorldEvent;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerInputEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerItemHeldEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerSwapHandItemsEvent;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitTask;

import java.time.Duration;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class PlayerListener implements Listener {

    /** Taps of the swap-offhand key that are still waiting to see if more taps follow. */
    private static final class Taps {
        final boolean sneak;
        int count;
        BukkitTask task;

        Taps(boolean sneak) {
            this.sneak = sneak;
        }
    }

    private final MythicPowers plugin;
    private final Map<UUID, Taps> taps = new HashMap<>();
    /** The last tick each player hit something, used an item or block, dropped an item or clicked in an inventory. */
    private final Map<UUID, Integer> lastAttack = new HashMap<>();
    private final Map<UUID, Integer> lastUse = new HashMap<>();
    private final Map<UUID, Integer> lastDrop = new HashMap<>();
    private final Map<UUID, Integer> lastInventoryClick = new HashMap<>();
    /** Which of the sneak, jump and sprint keys each player held in their last input (IN_* bits). */
    private final Map<UUID, Integer> lastInput = new HashMap<>();
    /** The tick each player last pressed sneak, to spot a double-tap of Shift. */
    private final Map<UUID, Integer> lastSneakPress = new HashMap<>();
    private static final int IN_SNEAK = 1, IN_JUMP = 2, IN_SPRINT = 4;

    public PlayerListener(MythicPowers plugin) {
        this.plugin = plugin;
    }

    /** Powers are turned on in the world this player is standing in (/power settings). */
    private boolean on(Player p) {
        return plugin.powers().worldEnabled(p.getWorld());
    }

    // ------------------------------------------------------------------ join / quit

    @EventHandler
    public void onJoin(PlayerJoinEvent e) {
        Player p = e.getPlayer();
        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            if (p.isOnline()) plugin.powers().applyWorld(p);
        }, 5L);
        // only spins in a world where powers are enabled; otherwise it waits until they go to one
        plugin.rolls().autoRollIfNeeded(p, plugin.getConfig().getLong("roll.delay-ticks", 40));
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent e) {
        UUID quitter = e.getPlayer().getUniqueId();
        Taps pending = taps.remove(quitter);
        if (pending != null && pending.task != null) pending.task.cancel();
        lastAttack.remove(quitter);
        lastUse.remove(quitter);
        lastDrop.remove(quitter);
        lastInventoryClick.remove(quitter);
        lastInput.remove(quitter);
        lastSneakPress.remove(quitter);
        plugin.keyCapture().forget(quitter);
        plugin.trust().forget(quitter);
        plugin.aura().remove(e.getPlayer());
        plugin.combat().forget(e.getPlayer().getUniqueId());
        plugin.rerollCard().forget(e.getPlayer().getUniqueId());
        plugin.rolls().onQuit(e.getPlayer());
        plugin.powers().cleanup(e.getPlayer());
    }

    // ------------------------------------------------------------------ changing worlds (Multiverse, portals, /mv tp...)

    @EventHandler
    public void onWorldChange(PlayerChangedWorldEvent e) {
        Player p = e.getPlayer();
        boolean wasOn = plugin.powers().worldEnabled(e.getFrom());
        boolean nowOn = on(p);
        Taps pending = taps.remove(p.getUniqueId());
        if (pending != null && pending.task != null) pending.task.cancel();

        plugin.powers().applyWorld(p);
        if (nowOn) {
            if (!wasOn && plugin.powers().has(p)) {
                p.sendActionBar(Component.text("✦ Your powers are active again", NamedTextColor.GREEN));
            }
            plugin.rolls().autoRollIfNeeded(p, 20L);
        } else if (wasOn && plugin.powers().has(p)) {
            p.sendActionBar(Component.text("✖ Powers are disabled in this world", NamedTextColor.GRAY));
        }
    }

    // ------------------------------------------------------------------ controls
    //  Every player casts with their own keys (/power keybinds), else the server's (controls.layout):
    //  Shift controls (the default): F on its own swaps hands like normal.
    //    Every power:  Shift+F -> 1   Shift+F F -> 2   Shift+F F F -> ultimate (3)
    //    Voidborn (5): Shift+F -> 1   Shift+F F -> 2   Shift+F F F -> 3   F F F -> 4   F F -> ultimate (5)
    //  Classic controls: F always casts, so it never swaps hands.
    //    Every power:  F -> 1   Shift+F -> 2   Shift+F F -> ultimate (3)
    //    Voidborn (5): F -> 1   Shift+F -> 2   Shift+F F F -> 3   Shift+F F -> 4   F F -> ultimate (5)
    //  A player may also pick Shift + Q (drop key), Shift + left click at the air, a double-tap of Shift,
    //  Shift + Jump, Shift + Sprint, Shift + a hotbar key (1-9), or no key at all (/power cast).
    //  While "Press a key" waits for a player's new key (KeyCapture), every key goes there first and casts nothing.

    /** How fast double and triple taps must be, in ticks (controls.double-tap-ticks). */
    private int tapWindow() {
        return Math.max(2, plugin.getConfig().getInt("controls.double-tap-ticks", 6));
    }

    /** The player's power if their keys may cast it right now (keys on, powers on in this world, permission), else null. */
    private Power castable(Player p) {
        if (!plugin.getConfig().getBoolean("controls.swap-hands", true)) return null;
        // in a disabled world (or without mythicpowers.use) every key does its normal job
        if (!on(p) || !plugin.powers().canUse(p)) return null;
        return plugin.powers().get(p);
    }

    @EventHandler(ignoreCancelled = true)
    public void onSwap(PlayerSwapHandItemsEvent e) {
        Player p = e.getPlayer();
        if (plugin.keyCapture().swap(p, p.isSneaking(), tapWindow())) {
            e.setCancelled(true);
            return;
        }
        Power power = castable(p);
        if (power == null) return;
        Combo[] keys = plugin.powers().combos(p, power);

        UUID id = p.getUniqueId();
        boolean sneak = p.isSneaking();
        Taps state = taps.get(id);
        if (state != null && state.sneak != sneak) {
            // switched sneak mid-combo: fire what was tapped so far, start fresh
            if (state.task != null) state.task.cancel();
            taps.remove(id);
            fire(p, power, state.sneak, state.count);
            state = null;
        }
        int max = Combo.maxTaps(keys, sneak);
        // no ability uses this key like this, so it swaps hands like normal
        if (max <= 0) return;
        if (state == null) {
            state = new Taps(sneak);
            taps.put(id, state);
        }
        state.count++;
        // When one tap casts nothing (only double or triple taps do), the first tap swaps hands like normal and the
        // second swaps them back, so a double tap casts without moving anything. Every other tap is cancelled.
        boolean singleSwaps = Combo.slotFor(keys, sneak, 1) == 0;
        if (!singleSwaps || state.count > 2) e.setCancelled(true);
        if (state.task != null) state.task.cancel();

        if (state.count >= max) {
            taps.remove(id);
            fire(p, power, sneak, state.count);
            return;
        }
        int window = tapWindow();
        final Taps waiting = state;
        state.task = Bukkit.getScheduler().runTaskLater(plugin, () -> {
            if (taps.get(id) == waiting) taps.remove(id);
            if (p.isOnline()) fire(p, power, waiting.sneak, waiting.count);
        }, window);
    }

    /** Casts what this many taps of the swap key do with the player's keys. */
    private void fire(Player p, Power power, boolean sneak, int count) {
        // their power may have changed while the taps were counted
        if (plugin.powers().get(p) != power) return;
        int slot = Combo.slotFor(plugin.powers().combos(p, power), sneak, count);
        if (slot > 0) plugin.powers().cast(p, slot);
    }

    /** Shift + Q (the drop key while sneaking), for players who gave it to an ability. */
    @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true)
    public void onDrop(PlayerDropItemEvent e) {
        Player p = e.getPlayer();
        UUID id = p.getUniqueId();
        int now = Bukkit.getCurrentTick();
        lastDrop.put(id, now);
        // Q over a slot, or an item thrown out of an open inventory, isn't the drop key
        if (recent(lastInventoryClick, id, now)) return;
        if (plugin.keyCapture().drop(p, p.isSneaking())) {
            e.setCancelled(true);
            return;
        }
        if (!p.isSneaking()) return;
        Power power = castable(p);
        if (power == null) return;
        int slot = Combo.slotOf(plugin.powers().combos(p, power), Combo.SHIFT_Q);
        if (slot <= 0) return;
        e.setCancelled(true);
        plugin.powers().cast(p, slot);
    }

    /** Shift + left click at the air, for players who gave it to an ability. */
    @EventHandler(priority = EventPriority.MONITOR)
    public void onClick(PlayerInteractEvent e) {
        Player p = e.getPlayer();
        UUID id = p.getUniqueId();
        int now = Bukkit.getCurrentTick();
        Action action = e.getAction();
        if (action == Action.RIGHT_CLICK_AIR || action == Action.RIGHT_CLICK_BLOCK) {
            lastUse.put(id, now);
            return;
        }
        if (action != Action.LEFT_CLICK_AIR) return;
        // the arm also swings after hitting something, using an item or dropping one: that isn't a click at the air
        if (recent(lastAttack, id, now) || recent(lastUse, id, now) || recent(lastDrop, id, now)) return;
        if (plugin.keyCapture().click(p, p.isSneaking())) return;
        if (!p.isSneaking()) return;
        Power power = castable(p);
        if (power == null) return;
        int slot = Combo.slotOf(plugin.powers().combos(p, power), Combo.SHIFT_CLICK);
        if (slot > 0) plugin.powers().cast(p, slot);
    }

    /**
     * The movement keys, for players who gave an ability a double-tap of Shift, Shift + Jump or Shift + Sprint. The game
     * sends the keys a player holds every time one changes, so a key counts when it goes down.
     */
    @EventHandler(priority = EventPriority.MONITOR)
    public void onInput(PlayerInputEvent e) {
        Player p = e.getPlayer();
        UUID id = p.getUniqueId();
        Input in = e.getInput();
        int held = (in.isSneak() ? IN_SNEAK : 0) | (in.isJump() ? IN_JUMP : 0) | (in.isSprint() ? IN_SPRINT : 0);
        Integer before = lastInput.put(id, held);
        int pressed = held & ~(before == null ? 0 : before);
        if (pressed == 0) return;
        if (plugin.keyCapture().active(p)) {
            plugin.keyCapture().input(p, (pressed & IN_SNEAK) != 0, (pressed & IN_JUMP) != 0, (pressed & IN_SPRINT) != 0,
                    (held & IN_SNEAK) != 0, tapWindow());
            return;
        }
        Power power = castable(p);
        if (power == null) return;
        Combo[] keys = plugin.powers().combos(p, power);

        if ((pressed & IN_SNEAK) != 0) {
            int slot = Combo.slotOf(keys, Combo.DOUBLE_SHIFT);
            if (slot > 0) {
                int now = Bukkit.getCurrentTick();
                Integer last = lastSneakPress.get(id);
                if (last != null && now - last <= tapWindow()) {
                    // a third quick tap starts a new double-tap instead of casting again
                    lastSneakPress.remove(id);
                    plugin.powers().cast(p, slot);
                } else {
                    lastSneakPress.put(id, now);
                }
            }
        }
        // Jump and Sprint only cast while Shift is held
        if ((held & IN_SNEAK) == 0) return;
        if ((pressed & IN_JUMP) != 0) {
            int slot = Combo.slotOf(keys, Combo.SHIFT_JUMP);
            if (slot > 0) plugin.powers().cast(p, slot);
        }
        if ((pressed & IN_SPRINT) != 0) {
            int slot = Combo.slotOf(keys, Combo.SHIFT_SPRINT);
            if (slot > 0) plugin.powers().cast(p, slot);
        }
    }

    /**
     * Shift + a hotbar key (1-9), for players who gave it to an ability: while they sneak, that key casts and the
     * selected slot stays where it was. Scrolling onto that slot while sneaking looks the same to the server.
     */
    @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true)
    public void onHotbar(PlayerItemHeldEvent e) {
        // the game also sends the slot it already had (after a cancelled change): that is no key
        if (e.getNewSlot() == e.getPreviousSlot()) return;
        Player p = e.getPlayer();
        boolean sneak = p.isSneaking();
        int number = e.getNewSlot() + 1;
        if (plugin.keyCapture().active(p)) {
            if (plugin.keyCapture().hotbar(p, sneak, number)) e.setCancelled(true);
            return;
        }
        if (!sneak) return;
        Power power = castable(p);
        if (power == null) return;
        Combo combo = Combo.hotbar(number);
        int slot = combo == null ? 0 : Combo.slotOf(plugin.powers().combos(p, power), combo);
        if (slot <= 0) return;
        e.setCancelled(true);
        plugin.powers().cast(p, slot);
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onAttack(PrePlayerAttackEntityEvent e) {
        lastAttack.put(e.getPlayer().getUniqueId(), Bukkit.getCurrentTick());
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onUseEntity(PlayerInteractEntityEvent e) {
        lastUse.put(e.getPlayer().getUniqueId(), Bukkit.getCurrentTick());
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onInventoryClick(InventoryClickEvent e) {
        if (e.getWhoClicked() instanceof Player p) lastInventoryClick.put(p.getUniqueId(), Bukkit.getCurrentTick());
    }

    /** True if the tick saved for this player is this tick or the one before. */
    private static boolean recent(Map<UUID, Integer> ticks, UUID id, int now) {
        Integer t = ticks.get(id);
        return t != null && now - t <= 1;
    }

    // ------------------------------------------------------------------ while rolling

    /** Keep the player in front of the spin wheel (they can still look around and jump). */
    @EventHandler(ignoreCancelled = true)
    public void onMove(PlayerMoveEvent e) {
        if (!plugin.powers().isRolling(e.getPlayer())) return;
        Location from = e.getFrom();
        Location to = e.getTo();
        if (from.getX() == to.getX() && from.getZ() == to.getZ()) return;
        Location fixed = to.clone();
        fixed.setX(from.getX());
        fixed.setZ(from.getZ());
        e.setTo(fixed);
    }

    @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true)
    public void onRollingDamage(EntityDamageEvent e) {
        if (!(e.getEntity() instanceof Player p) || !plugin.powers().isRolling(p)) return;
        if (e.getCause() == EntityDamageEvent.DamageCause.VOID || e.getCause() == EntityDamageEvent.DamageCause.KILL) return;
        e.setCancelled(true);
    }

    // ------------------------------------------------------------------ kills & unlocks

    @EventHandler
    public void onKill(EntityDeathEvent e) {
        LivingEntity dead = e.getEntity();
        Player killer = dead.getKiller();
        if (killer == null || killer.equals(dead)) return;
        // kills in a disabled world don't heal, show effects or count toward unlocks
        if (!on(killer)) return;
        Power power = plugin.powers().get(killer);
        boolean passives = plugin.powers().passiveOn(power);

        // Blood passive: heal on kill
        if (passives && power != null && power.passive().special() == Passive.Special.HEAL_ON_KILL) {
            Combat.heal(killer, plugin.powers().healOnKillHearts() * 2);
            Theme t = power.theme();
            Fx.column(killer.getLocation(), 2.2, 0.6, 0, t.primary(), t.accent(), 1.1f);
            Fx.line(dead.getLocation().add(0, 1, 0), killer.getLocation().add(0, 1, 0), 0.4, t.primary(), 1.0f);
            killer.playSound(killer.getLocation(), Sound.ENTITY_WARDEN_HEARTBEAT, 1f, 1.4f);
        }

        boolean isPlayer = dead instanceof Player;
        if (isPlayer && power != null && plugin.getConfig().getBoolean("vfx.kill-effects", true)) {
            plugin.displays().killFx(dead.getLocation(), power);
        }
        if (!isPlayer && !plugin.getConfig().getBoolean("unlock.count-mob-kills", false)) return;
        countKill(killer, dead.getUniqueId(), power);
    }

    private void countKill(Player killer, UUID victim, Power power) {
        PowerManager pm = plugin.powers();
        int before = pm.kills(killer);
        int maxNeed = 0;
        if (power != null) {
            for (int s = 1; s <= power.abilityCount(); s++) maxNeed = Math.max(maxNeed, pm.requiredKills(power, s));
        }
        if (!pm.tryCountKill(killer, victim)) {
            if (power != null && before < maxNeed) {
                pm.flash(killer, Component.text("⚔ Kill not counted: you killed this player too recently", NamedTextColor.GRAY), 50);
            }
            return;
        }
        int after = before + 1;
        if (power == null) return;

        // celebrate the highest slot this kill unlocked
        int unlockedSlot = 0;
        for (int s = 2; s <= power.abilityCount(); s++) {
            int need = pm.requiredKills(power, s);
            if (before < need && after >= need) unlockedSlot = s;
        }
        if (unlockedSlot != 0) {
            celebrateUnlock(killer, power, unlockedSlot);
            return;
        }

        // otherwise show progress toward the next locked ability
        for (int s = 2; s <= power.abilityCount(); s++) {
            int need = pm.requiredKills(power, s);
            if (after < need) {
                AbilitySpec a = pm.spec(power, s);
                pm.flash(killer, Component.text("⚔ Kill! ", NamedTextColor.RED).decoration(TextDecoration.BOLD, true)
                        .append(Component.text(after + "/" + need + " to unlock ", NamedTextColor.GRAY))
                        .append(Component.text(a.name(), power.theme().text())), 60);
                return;
            }
        }
    }

    private void celebrateUnlock(Player p, Power power, int slot) {
        Theme t = power.theme();
        AbilitySpec a = plugin.powers().spec(power, slot);
        boolean ult = power.isUltimate(slot);
        Combo combo = plugin.powers().combo(p, power, slot);
        Component key = Keys.howTo(combo, slot, NamedTextColor.YELLOW);

        p.showTitle(Title.title(
                Component.text(ult ? "✦ ULTIMATE UNLOCKED ✦" : "✦ ABILITY UNLOCKED ✦", t.text()).decoration(TextDecoration.BOLD, true),
                Component.text(a.name() + "  ", NamedTextColor.WHITE).append(Keys.combo(combo, NamedTextColor.YELLOW)),
                Title.Times.times(Duration.ofMillis(200), Duration.ofMillis(3000), Duration.ofMillis(800))));
        p.sendMessage(Text.msg(Component.text("You unlocked ", NamedTextColor.GRAY)
                .append(Component.text(a.name(), t.text()).decoration(TextDecoration.BOLD, true))
                .append(Component.text("! ", NamedTextColor.GRAY))
                .append(key)
                .append(Component.text(" to use it.", NamedTextColor.GRAY))));

        Location loc = p.getLocation();
        p.getWorld().playSound(loc, Sound.UI_TOAST_CHALLENGE_COMPLETE, SoundCategory.PLAYERS, 1f, 1.1f);
        p.getWorld().playSound(loc, t.cast(), SoundCategory.PLAYERS, 1.2f, 1f);
        plugin.displays().shockwave(loc.clone().add(0, 1, 0), t, 0.4, 4.0, 22, 9, 0.3f);
        plugin.displays().pillar(loc, t.accent(), 230, 0.6f, 14f, 3, 24);
        plugin.displays().flash(loc.clone().add(0, 1, 0), t.accent(), 2.5f, 7);
        plugin.displays().runeCircle(loc.clone().add(0, 0.3, 0), t, 1.8, 6, 50, 1.6f, 0);
        Fx.column(loc, 3.5, 0.9, 0, t.primary(), t.accent(), 1.3f);
        Fx.expandingRing(plugin, loc.clone().add(0, 0.1, 0), 4.0, 10, t.primary(), t.secondary());
    }

    // ------------------------------------------------------------------ passives

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onFall(EntityDamageEvent e) {
        if (!(e.getEntity() instanceof Player p)) return;
        if (e.getCause() != EntityDamageEvent.DamageCause.FALL) return;
        if (!on(p)) return;
        Power power = plugin.powers().get(p);
        if (plugin.powers().passiveOn(power) && power.passive().special() == Passive.Special.NO_FALL) e.setCancelled(true);
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onLethal(EntityDamageEvent e) {
        if (!(e.getEntity() instanceof Player p)) return;
        if (!on(p)) return;
        Power power = plugin.powers().get(p);
        if (!plugin.powers().passiveOn(power) || power.passive().special() != Passive.Special.REBIRTH) return;
        // the final damage is what is left after absorption hearts soaked up their part, so only health counts here
        if (e.getFinalDamage() < p.getHealth()) return;
        if (e.getCause() == EntityDamageEvent.DamageCause.VOID || e.getCause() == EntityDamageEvent.DamageCause.KILL) return;
        PlayerInventory inv = p.getInventory();
        if (inv.getItemInMainHand().getType() == Material.TOTEM_OF_UNDYING
                || inv.getItemInOffHand().getType() == Material.TOTEM_OF_UNDYING) return;
        if (!plugin.powers().rebirthReady(p)) return;

        e.setCancelled(true);
        plugin.powers().useRebirth(p, plugin.powers().rebirthSeconds());
        p.setHealth(Math.min(Combat.maxHealth(p), 10.0));
        p.setFireTicks(0);
        p.addPotionEffect(new PotionEffect(PotionEffectType.REGENERATION, 100, 1, false, false, true));
        p.addPotionEffect(new PotionEffect(PotionEffectType.FIRE_RESISTANCE, 200, 0, false, false, true));
        p.addPotionEffect(new PotionEffect(PotionEffectType.RESISTANCE, 40, 3, false, false, true));

        Theme t = power.theme();
        Location loc = p.getLocation();
        p.getWorld().playSound(loc, Sound.ITEM_TOTEM_USE, SoundCategory.PLAYERS, 1.2f, 0.8f);
        p.getWorld().playSound(loc, Sound.ENTITY_ENDER_DRAGON_FLAP, SoundCategory.PLAYERS, 1.5f, 0.7f);
        plugin.displays().shockwave(loc.clone().add(0, 1, 0), t, 0.4, 5, 28, 10, 0.35f);
        plugin.displays().pillar(loc, t.primary(), 140, 2.0f, 18f, 3, 26);
        plugin.displays().burst(loc.clone().add(0, 1, 0), t, 20, 2.5, 12);
        plugin.displays().runeCircle(loc.clone().add(0, 0.3, 0), t, 2.0, 6, 40, 1.8f, 0);
        Fx.column(loc, 4, 1.0, 0, t.primary(), t.secondary(), 1.6f);
        Fx.sphere(loc.clone().add(0, 1, 0), 2.0, 90, t.accent(), 1.5f);
        p.showTitle(Title.title(
                Component.text("❂ REBIRTH ❂", t.text()).decoration(TextDecoration.BOLD, true),
                Component.text("You rose from the ashes", NamedTextColor.GOLD),
                Title.Times.times(Duration.ofMillis(100), Duration.ofMillis(1500), Duration.ofMillis(500))));
    }

    @EventHandler(ignoreCancelled = true)
    public void onPotion(EntityPotionEffectEvent e) {
        if (!(e.getEntity() instanceof Player p)) return;
        if (e.getNewEffect() == null || !PotionEffectType.POISON.equals(e.getModifiedType())) return;
        if (!on(p)) return;
        Power power = plugin.powers().get(p);
        if (plugin.powers().passiveOn(power) && power.passive().special() == Passive.Special.POISON_IMMUNE) e.setCancelled(true);
    }
}
