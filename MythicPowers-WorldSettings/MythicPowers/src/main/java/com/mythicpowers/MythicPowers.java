package com.mythicpowers;

import com.mythicpowers.ability.AbilityEngine;
import com.mythicpowers.combat.Combat;
import com.mythicpowers.combat.Trust;
import com.mythicpowers.command.PowerCommand;
import com.mythicpowers.fx.Aura;
import com.mythicpowers.fx.Displays;
import com.mythicpowers.fx.Fx;
import com.mythicpowers.gui.AdminGui;
import com.mythicpowers.gui.ConfigGui;
import com.mythicpowers.gui.GuiListener;
import com.mythicpowers.gui.PowersGui;
import com.mythicpowers.gui.RollManager;
import com.mythicpowers.hud.HudTask;
import com.mythicpowers.item.RerollCard;
import com.mythicpowers.listener.KeyCapture;
import com.mythicpowers.listener.PlayerListener;
import com.mythicpowers.power.AbilitySpec;
import com.mythicpowers.power.Archetype;
import com.mythicpowers.power.Passive;
import com.mythicpowers.power.Power;
import com.mythicpowers.util.Text;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.configuration.InvalidConfigurationException;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import com.mythicpowers.power.PowerManager;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.command.PluginCommand;
import org.bukkit.entity.Player;
import org.bukkit.plugin.PluginManager;
import org.bukkit.plugin.java.JavaPlugin;

public final class MythicPowers extends JavaPlugin {

    private Displays displays;
    private Combat combat;
    private PowerManager powers;
    private AbilityEngine engine;
    private RollManager rolls;
    private PowersGui gui;
    private HudTask hud;
    private Aura aura;
    private RerollCard rerollCard;
    private ConfigGui configGui;
    private AdminGui adminGui;
    /** "Press a key" in /power keybinds. */
    private KeyCapture keyCapture;
    /** /power trust: whom each player's abilities leave alone. */
    private Trust trust;
    /**
     * True while config.yml has a mistake that YAML can't read. The plugin then keeps the settings it has
     * (the defaults, if it happened at startup) and never saves over the file, so a typo can't wipe it.
     */
    private boolean configBroken;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        configBroken = !configReadable();
        if (configBroken) {
            getLogger().severe("MythicPowers runs on its DEFAULT settings until config.yml is fixed. Your file was not changed.");
        }
        applyDefaults();

        displays = new Displays(this);
        Fx.init(displays);
        aura = new Aura(this);
        trust = new Trust(this);
        combat = new Combat(this);
        powers = new PowerManager(this);
        engine = new AbilityEngine(this);
        rolls = new RollManager(this);
        gui = new PowersGui(this);
        rerollCard = new RerollCard(this);
        configGui = new ConfigGui(this);
        adminGui = new AdminGui(this);
        keyCapture = new KeyCapture(this);

        PluginManager pm = getServer().getPluginManager();
        pm.registerEvents(combat, this);
        pm.registerEvents(rerollCard, this);
        pm.registerEvents(configGui, this);
        pm.registerEvents(adminGui, this);
        rerollCard.registerRecipe();
        pm.registerEvents(new PlayerListener(this), this);
        pm.registerEvents(new GuiListener(this), this);

        PowerCommand cmd = new PowerCommand(this);
        PluginCommand pc = getCommand("power");
        if (pc != null) {
            pc.setExecutor(cmd);
            pc.setTabCompleter(cmd);
        }

        hud = new HudTask(this);
        hud.runTaskTimer(this, 20L, 2L);

        for (Player p : Bukkit.getOnlinePlayers()) powers.applyWorld(p);
        if (pm.getPlugin("Multiverse-Core") != null) {
            getLogger().info("Multiverse-Core found: use /power settings to turn powers on or off per world.");
        }
        getLogger().info("MythicPowers enabled with " + Power.values().length + " powers.");
    }

    @Override
    public void onDisable() {
        if (hud != null) {
            try {
                hud.cancel();
            } catch (IllegalStateException ignored) {
            }
        }
        if (rolls != null) rolls.shutdown();
        if (rerollCard != null) rerollCard.unregisterRecipe();
        if (aura != null) aura.removeAll();
        if (displays != null) displays.cleanup();
    }

    public Aura aura() { return aura; }

    /**
     * Reloads config.yml from disk and re-applies everything.
     * @return false if config.yml has a mistake: then the settings already loaded are kept and the file is not touched
     */
    public boolean reloadAll() {
        boolean readable = configReadable();
        configBroken = !readable;
        if (readable) reloadConfig();
        applyDefaults(); // saves only if the file could be read
        if (powers != null) {
            // disabled-worlds may have been edited by hand
            for (Player p : Bukkit.getOnlinePlayers()) powers.applyWorld(p);
        }
        if (rerollCard != null) rerollCard.registerRecipe();
        return readable;
    }

    /** True while config.yml can't be read: changes work, but are not saved. */
    public boolean configBroken() { return configBroken; }

    /** Tells an admin that a change works for now but could not be saved, because config.yml has a mistake. */
    public void warnIfUnsaved(CommandSender to) {
        if (!configBroken) return;
        to.sendMessage(Text.msg("This works for now but was NOT saved: config.yml has a mistake (see the console). "
                + "Fix the file, then run /power reload.", NamedTextColor.YELLOW));
    }

    /** Never writes over a config.yml that only failed to load because of a mistake in it. */
    @Override
    public void saveConfig() {
        if (configBroken) return;
        super.saveConfig();
    }

    /** False (with the reason in the console) if config.yml has a mistake that YAML can't read. */
    private boolean configReadable() {
        File file = new File(getDataFolder(), "config.yml");
        if (!file.isFile()) return true;
        try {
            new YamlConfiguration().load(file);
            return true;
        } catch (IOException | InvalidConfigurationException ex) {
            getLogger().severe("config.yml has a mistake and can't be read, so it was not loaded or changed: " + ex.getMessage());
            getLogger().severe("Fix it (often a missing space after ':' or a wrong indent), then run /power reload.");
            return false;
        }
    }

    public RerollCard rerollCard() { return rerollCard; }
    public ConfigGui configGui() { return configGui; }
    public AdminGui adminGui() { return adminGui; }
    public KeyCapture keyCapture() { return keyCapture; }
    public Trust trust() { return trust; }

    /**
     * Writes a settings section for every power (and every ability) into config.yml,
     * plus any new options, without touching values the owner already changed.
     */
    public void applyDefaults() {
        FileConfiguration cfg = getConfig();
        // 1.2.0 rebuilt Eclipse as a 5-ability VOIDBORN power. The 3-ability Eclipse settings in an older
        // config.yml would override the new abilities, so they are replaced once (they have no ability 4).
        if (!cfg.contains("powers.eclipse.abilities.4", true)) cfg.set("powers.eclipse", null);
        // 1.3.0 made the VOIDBORN powers' effects much stronger and 1.4.0 raised StrikeDown's again. A config.yml
        // from before still holds the old effect strengths; they are raised once, only if the owner never changed them.
        int version = cfg.getInt("config-version", 1);
        if (version < 2) {
            replaceOldDefault(cfg, "powers.void.vfx-intensity", 2.0, 3.0);
            replaceOldDefault(cfg, "powers.eclipse.vfx-intensity", 2.25, 3.0);
            replaceOldDefault(cfg, "powers.strikedown.vfx-intensity", 2.5, 6.0);
        }
        if (version < 3) {
            replaceOldDefault(cfg, "powers.strikedown.vfx-intensity", 4.5, 6.0);
            cfg.set("config-version", 3);
        }
        // 1.6.0 gave every power of a rarity its own ability types. The abilities that changed have new names and
        // numbers, so their old settings are cleared once and come back below with the new defaults.
        if (version < 4) {
            for (String changed : CHANGED_IN_1_6) cfg.set("powers." + changed, null);
            cfg.set("config-version", 4);
        }
        // 1.6.1 shrank StrikeDown's meteor reach from 1000 to 100 blocks (only if the owner never changed it).
        if (version < 5) {
            replaceOldDefault(cfg, "powers.strikedown.abilities.5.range", 1000.0, 100.0);
            cfg.set("config-version", 5);
        }
        // 1.7.0 gave every power more visual effects and made abilities hit harder (with matching damage caps).
        if (version < 6) {
            replaceOldDefault(cfg, "vfx.intensity", 1.5, 2.0);
            replaceOldDefault(cfg, "damage.multiplier", 1.0, 1.5);
            replaceOldDefault(cfg, "damage.protection.max-per-hit", 8.0, 10.0);
            replaceOldDefault(cfg, "damage.protection.burst-cap", 14.0, 18.0);
            cfg.set("config-version", 6);
        }
        // 1.10.0: rarer powers hit much harder (and their max damage per hit grows with their rarity), and the burst
        // cap no longer shrinks hits to 0.1 hearts. Only settings still at their old defaults are changed.
        if (version < 7) {
            String rm = "damage.rarity-multipliers.";
            replaceOldDefault(cfg, rm + "COMMON", 0.9, 1.0);
            replaceOldDefault(cfg, rm + "RARE", 1.0, 1.2);
            replaceOldDefault(cfg, rm + "EPIC", 1.1, 1.4);
            replaceOldDefault(cfg, rm + "LEGENDARY", 1.2, 1.6);
            replaceOldDefault(cfg, rm + "MYTHIC", 1.35, 1.8);
            replaceOldDefault(cfg, rm + "VOIDBORN", 1.5, 2.0);
            String pr = "damage.protection.";
            replaceOldDefault(cfg, pr + "max-per-hit", 10.0, 8.0);
            replaceOldDefault(cfg, pr + "burst-cap", 18.0, 20.0);
            replaceOldDefault(cfg, pr + "burst-reduction", 0.7, 0.5);
            // the old comments in config.yml describe the old rules, so they are swapped for the new ones
            setComment(cfg, "damage.rarity-multipliers",
                    "Rarer powers hit harder: Common is the weakest, Voidborn the strongest. Every ability's damage is",
                    "multiplied by its power's rarity, and so is the max damage one hit can do (protection.max-per-hit).");
            setComment(cfg, pr + "max-per-hit",
                    "Max damage of one ability hit for a power with rarity multiplier 1.0 (8 = 4 hearts).",
                    "Rarer powers get this times their rarity multiplier: Common 4, Rare 4.8, Epic 5.6,",
                    "Legendary 6.4, Mythic 7.2 and Voidborn 8 hearts per hit. 0 = no limit.");
            setComment(cfg, pr + "burst-cap",
                    "After taking burst-cap ability damage within burst-window-seconds,",
                    "any more ability damage in that window is reduced by burst-reduction (0.5 = 50% less).");
            // (min-per-hit itself comes from the plugin's own config.yml: in hearts since 1.13.0)
            cfg.set("config-version", 7);
        }
        // 1.11.0 made Void the strongest power there is: harder, faster abilities, a real passive, a higher damage cap
        // and by far the most visual effects. Only Void settings still at their old defaults are changed.
        if (version < 8) {
            String v = "powers.void.";
            replaceOldDefault(cfg, v + "vfx-intensity", 3.0, defaultVfx(Power.VOID));
            // (since 1.13.0 this multiplier is part of each ability's damage, see convertDamage)
            replaceOldDefault(cfg, v + "damage-multiplier", 1.0, 1.25);
            String fx = v + "passive.effects";
            if (cfg.contains(fx, true) && cfg.isList(fx) && cfg.getStringList(fx).isEmpty()) {
                List<String> effects = new ArrayList<>();
                for (Passive.Buff buff : Power.VOID.passive().buffs()) effects.add(Passive.format(buff));
                cfg.set(fx, effects);
            }
            // Void's old numbers per ability: damage, cooldown, radius, range, duration
            double[][] old = {{6, 6, 1.5, 32, 0}, {6, 8, 4, 20, 0}, {3.5, 10, 3, 34, 5}, {8, 14, 0, 24, 30}, {1.5, 100, 10, 0, 120}};
            for (int slot = 1; slot <= old.length; slot++) {
                AbilitySpec now = Power.VOID.ability(slot);
                String ab = v + "abilities." + slot + ".";
                double[] o = old[slot - 1];
                replaceOldDefault(cfg, ab + "damage", o[0], now.damage());
                replaceOldDefault(cfg, ab + "cooldown", o[1], now.cooldown());
                replaceOldDefault(cfg, ab + "radius", o[2], now.radius());
                replaceOldDefault(cfg, ab + "range", o[3], now.range());
                replaceOldDefault(cfg, ab + "duration", (int) o[4], now.duration());
            }
            setComment(cfg, "vfx.intensity",
                    "How much of every visual effect there is: 1.0 = normal, 2.0 = double (default).",
                    "From 1.8 up every power also gets extra layers (twin beams, double implosions, a halo on every cast).",
                    "Each power multiplies this by its own vfx-intensity (Eclipse 3.0, StrikeDown 6.0, Void 10.0).",
                    "The total is capped at 10, except Void, which goes up to 20. Lower it if a big fight makes players lag.");
            setComment(cfg, "damage.protection.max-per-hit",
                    "Max damage of one ability hit for a power with rarity multiplier 1.0 (8 = 4 hearts).",
                    "Rarer powers get this times their rarity multiplier: Common 4, Rare 4.8, Epic 5.6,",
                    "Legendary 6.4, Mythic 7.2 and Voidborn 8 hearts per hit. A power whose own damage-multiplier",
                    "is above 1 gets that much more too (Void: 1.25, so 10 hearts). 0 = no limit.");
            cfg.set("config-version", 8);
        }
        // Void's passive briefly also had Resistance I and Regeneration I; they were taken out again. A config.yml that
        // still has exactly that old list gets the new one (a list the owner changed is left alone).
        if (version < 9) {
            String fx = "powers.void.passive.effects";
            List<String> old = List.of("SPEED 2", "STRENGTH 3", "RESISTANCE 1", "REGENERATION 1", "FIRE_RESISTANCE 1");
            if (cfg.contains(fx, true) && cfg.getStringList(fx).equals(old)) {
                List<String> effects = new ArrayList<>();
                for (Passive.Buff buff : Power.VOID.passive().buffs()) effects.add(Passive.format(buff));
                cfg.set(fx, effects);
            }
            cfg.set("config-version", 9);
        }
        // 1.12.0: the effects made big fights lag. The per-tick limits are much lower and a new limit caps how many
        // effects can be on screen at once. Only limits still at their old defaults are lowered.
        if (version < 10) {
            replaceOldDefault(cfg, "vfx.max-sparks-per-tick", 500, 150);
            replaceOldDefault(cfg, "vfx.void-extra-sparks-per-tick", 1000, 100);
            replaceOldDefault(cfg, "vfx.custom-particles-per-tick", 250, 100);
            if (!cfg.contains("vfx.max-live-effects", true)) cfg.set("vfx.max-live-effects", 2000);
            setComment(cfg, "vfx.custom-particles-per-tick",
                    "Max custom light motes created per tick for the whole server (keeps huge fights smooth).");
            setComment(cfg, "vfx.max-sparks-per-tick",
                    "Max sparks of light made per tick for the whole server (the flying sparks in bursts, shockwaves and trails).",
                    "Every spark is a small entity sent to every player nearby, so extra ones are skipped to stop lag.",
                    "Lower it if big fights lag, raise it for even more effects. 0 = no limit.");
            setComment(cfg, "vfx.void-extra-sparks-per-tick",
                    "Void is the strongest power and has by far the most effects: once max-sparks-per-tick is used up,",
                    "Void's bursts and shockwaves may still make this many more per tick. 0 = no extra.");
            setComment(cfg, "vfx.max-live-effects",
                    "Max small effects (sparks, motes, glows) on screen at once in the whole server. When there are this many,",
                    "new ones are skipped until some fade. This is what stops huge fights from lagging. 0 = no limit.");
            setComment(cfg, "vfx.intensity",
                    "How much of every visual effect there is: 1.0 = normal, 2.0 = double (default).",
                    "From 1.8 up every power also gets extra layers (twin beams, double implosions, a halo on every cast).",
                    "Each power multiplies this by its own vfx-intensity (Eclipse 3.0, StrikeDown 6.0, Void 10.0).",
                    "The total is capped at 10, except Void, which goes up to 20. Above 2.0 the effects grow more slowly",
                    "(Void's 20 makes about 6x the sparks of 1.0, not 20x). Lower it if a big fight makes players lag.");
            cfg.set("config-version", 10);
        }
        // 1.13.0: damage and cooldowns are simply what config.yml says (see convertDamage)
        if (version < 11) {
            convertDamage(cfg);
            cfg.set("config-version", 11);
        }
        // 1.15.0: nothing makes a hit bigger or smaller than its number anymore (see exactDamage)
        if (version < 12) {
            exactDamage(cfg);
            cfg.set("config-version", 12);
        }
        // 1.16.0: vfx.max-live-effects now also covers beams, pillars, flashes, floor glows and Void's black holes
        if (version < 13) {
            setComment(cfg, "vfx.max-live-effects",
                    "Max effects on screen at once in the whole server: sparks, motes and glows, and also beams, pillars, flashes,",
                    "floor glows and Void's black holes. When there are this many, new ones are skipped until some fade (only how",
                    "an ability looks, never what it does). This is what stops huge fights from lagging. 0 = no limit.");
            cfg.set("config-version", 13);
        }
        // 1.17.0: a new balance. Hits are smaller (no single hit can kill a player from full health) and cooldowns are
        // about twice as long. Only numbers still at their old defaults change; anything the owner set stays.
        if (version < 14) {
            rebalance(cfg);
            cfg.set("config-version", 14);
        }
        // 1.17.1: F swaps items between your hands like normal again, and abilities are cast by holding Shift and tapping
        // F (controls.layout: shift). The old controls, where F alone casts, are still there as controls.layout: classic.
        if (version < 15) {
            if (!cfg.contains("controls.layout", true)) cfg.set("controls.layout", "shift");
            setComment(cfg, "controls.swap-hands",
                    "true = abilities are cast with the Swap Item With Offhand key (F), in the layout below.",
                    "false = F never casts and always swaps hands; players use /power cast <slot> instead.");
            setComment(cfg, "controls.layout", CONTROLS_LAYOUT_COMMENT);
            cfg.set("config-version", 15);
        }
        // 1.18.0: every player can pick their own key for each ability with /power keybinds (controls.custom-keybinds),
        // and a double-tap of Shift, Shift + Jump and Shift + Sprint can cast too
        if (version < 16) {
            if (!cfg.contains("controls.custom-keybinds", true)) cfg.set("controls.custom-keybinds", true);
            setComment(cfg, "controls.swap-hands",
                    "true = keys cast abilities (the layout below, or each player's own keys).",
                    "false = no key casts and F always swaps hands; players use /power cast <slot> instead.");
            setComment(cfg, "controls.double-tap-ticks",
                    "How fast double/triple taps must be, in ticks (6 = 0.3 seconds). Also used for a double-tap of Shift.");
            setComment(cfg, "controls.layout", CONTROLS_LAYOUT_COMMENT);
            setComment(cfg, "controls.custom-keybinds", CUSTOM_KEYBINDS_COMMENT);
            cfg.set("config-version", 16);
        }
        // 1.19.0: /power trust. A player's abilities never hurt the players they trust (trust.enabled, trust.max-trusted)
        if (version < 17) {
            if (!cfg.contains("trust.enabled", true)) cfg.set("trust.enabled", true);
            if (!cfg.contains("trust.max-trusted", true)) cfg.set("trust.max-trusted", 0);
            setComment(cfg, "trust.enabled",
                    "true = players can trust other players with /power trust <name> (or /power -> Trusted Players).",
                    "Their abilities then never hurt the players they trust: no damage, effects, pulls or knockback,",
                    "and their pets are safe too. It works one way: the other player has to trust them back.",
                    "false = abilities hurt everyone again (the lists are kept for when you turn it back on).");
            setComment(cfg, "trust.max-trusted", "The most players one player can trust. 0 = no limit.");
            cfg.set("config-version", 17);
        }
        // 1.20.0: nothing one-shots and weaker powers hit harder. One cast never takes more than damage.max-per-cast
        // from a player, Common to Mythic hit harder (Common 3 instead of 2, Voidborn stays 4.5), Void and StrikeDown
        // have Strength I instead of III and II, and far fewer effects by default plus vfx.auto-reduce against lag.
        // Like every update, only numbers the owner never changed move to the new ones.
        if (version < 18) {
            rebalance120(cfg);
            replaceListIfOld(cfg, "powers.void.passive.effects",
                    List.of("SPEED 2", "STRENGTH 3", "FIRE_RESISTANCE 1"), passiveList(Power.VOID));
            replaceListIfOld(cfg, "powers.strikedown.passive.effects",
                    List.of("SPEED 2", "FIRE_RESISTANCE 1", "STRENGTH 2"), passiveList(Power.STRIKEDOWN));
            replaceOldDefault(cfg, "vfx.intensity", 2.0, 1.0);
            replaceOldDefault(cfg, "vfx.custom-particles-per-tick", 100, 40);
            replaceOldDefault(cfg, "vfx.custom-particle-spacing", 2, 3);
            replaceOldDefault(cfg, "vfx.max-sparks-per-tick", 150, 50);
            replaceOldDefault(cfg, "vfx.void-extra-sparks-per-tick", 100, 25);
            replaceOldDefault(cfg, "vfx.max-live-effects", 2000, 800);
            replaceOldDefault(cfg, "vfx.aura-orbs", 6, 3);
            if (!cfg.contains("damage.max-per-cast", true)) cfg.set("damage.max-per-cast", 7.0);
            if (!cfg.contains("vfx.auto-reduce", true)) cfg.set("vfx.auto-reduce", true);
            setComment(cfg, "damage.max-per-cast",
                    "The most one ability cast can take from one player, in hearts (a player has 10). Every hit of the cast counts",
                    "together (pulses, bolts, the final blast...), so no ability can kill a player from full health, but two can.",
                    "Mobs aren't limited. 0 = no limit.");
            setComment(cfg, "vfx.auto-reduce",
                    "true = when the server can't keep up, effects are cut down by themselves until it recovers: while a tick takes",
                    "40 ms or more on average every limit above is halved, from 50 ms (the server is behind) it is quartered and the",
                    "light that always floats around players pauses. Only how things look changes, never what abilities do.");
            setComment(cfg, "vfx.intensity",
                    "How much of every visual effect there is: 1.0 = normal (default), 2.0 = double.",
                    "From 1.8 up every power also gets extra layers (twin beams, double implosions, a halo on every cast).",
                    "Each power multiplies this by its own vfx-intensity (Eclipse 3.0, StrikeDown 6.0, Void 10.0).",
                    "The total is capped at 10, except Void, which goes up to 20. Above 2.0 the effects grow more slowly",
                    "(Void's 10 makes about 4.5x the sparks of a normal power). Lower it if a big fight makes players lag.");
            setComment(cfg, "vfx.aura-orbs",
                    "How many orbs circle each player (1-12). Void gets twice as many. Every orb is an entity that follows its",
                    "player and is sent to everyone nearby, so fewer orbs = less lag where many players stand together.");
            cfg.set("config-version", 18);
        }
        // Reverse Card (craftable reroll) - added for servers that already have a config.yml
        cfg.addDefault("reroll-card.enabled", true);
        cfg.addDefault("reroll-card.craftable", true);
        cfg.addDefault("reroll-card.material", "PAPER");
        cfg.addDefault("reroll-card.custom-model-data", 0);
        // Void's own roll intro and its extra share of sparks (1.11.0)
        cfg.addDefault("roll.void-intro", true);
        cfg.addDefault("vfx.void-extra-sparks-per-tick", 25);
        // the most small effects on screen at once (1.12.0)
        cfg.addDefault("vfx.max-live-effects", 800);
        // which keys cast abilities (1.17.1): shift = F swaps hands like normal, Shift + F taps cast
        cfg.addDefault("controls.layout", "shift");
        // every player picks their own keys with /power keybinds (1.18.0)
        cfg.addDefault("controls.custom-keybinds", true);
        // /power trust (1.19.0)
        cfg.addDefault("trust.enabled", true);
        cfg.addDefault("trust.max-trusted", 0);
        // no one-shots, and effects that back off when the server lags (1.20.0)
        cfg.addDefault("damage.max-per-cast", 7.0);
        cfg.addDefault("vfx.auto-reduce", true);
        for (Power p : Power.values()) {
            String b = "powers." + p.id();
            cfg.addDefault(b + ".enabled", true);
            cfg.addDefault(b + ".roll-weight", -1.0);
            // the VOIDBORN powers get double the effects of every other power or more (on top of vfx.intensity),
            // and Void gets ten times the effects of a normal power
            cfg.addDefault(b + ".vfx-intensity", defaultVfx(p));
            cfg.addDefault(b + ".unlock-kills", p.abilityCount() >= 5 ? List.of(0, 5, 10, 15, 25) : (Object) "default");
            // the passive: on/off and its permanent potion effects, like "SPEED 2"
            cfg.addDefault(b + ".passive.enabled", true);
            List<String> effects = new ArrayList<>();
            for (Passive.Buff buff : p.passive().buffs()) effects.add(Passive.format(buff));
            cfg.addDefault(b + ".passive.effects", effects);
            for (int slot = 1; slot <= p.abilityCount(); slot++) {
                AbilitySpec a = p.ability(slot);
                String ab = b + ".abilities." + slot;
                cfg.addDefault(ab + ".enabled", true);
                cfg.addDefault(ab + ".name", a.name());
                // in hearts: exactly what one hit does
                cfg.addDefault(ab + ".damage", PowerManager.defaultDamage(p, slot));
                // abilities that end in a big final blast: exactly what that blast does, in hearts
                if (a.type().hasFinale()) cfg.addDefault(ab + ".finale-damage", PowerManager.defaultFinale(p, slot));
                // in seconds, counted from the cast
                cfg.addDefault(ab + ".cooldown", PowerManager.defaultCooldown(p, slot));
                cfg.addDefault(ab + ".radius", a.radius());
                cfg.addDefault(ab + ".range", a.range());
                cfg.addDefault(ab + ".duration", a.duration());
                // what it does to whoever it hits: NONE, SLOW, ROOT, BLIND, BURN...
                cfg.addDefault(ab + ".effect", a.status().name());
            }
        }
        cfg.options().copyDefaults(true);
        saveConfig();
        Fx.configure(!"vanilla".equalsIgnoreCase(cfg.getString("vfx.style", "custom")),
                cfg.getInt("vfx.custom-particles-per-tick", 40),
                cfg.getInt("vfx.custom-particle-spacing", 3));
        Power.useShiftLayout(!"classic".equalsIgnoreCase(cfg.getString("controls.layout", "shift").trim()));
        if (powers != null) powers.reloadSettings();
    }

    /** The comment above controls.layout (the same text as in the plugin's own config.yml). */
    private static final String[] CONTROLS_LAYOUT_COMMENT = {
            "The keys every player starts with. Players can change their own with /power keybinds.",
            "shift (default): F swaps hands like normal. Hold Shift and tap F once for ability 1,",
            "twice for ability 2, three times for the ultimate (Voidborn powers: 1 to 5 taps).",
            "classic: F alone casts too and can't swap hands. F = ability 1, Shift+F = ability 2,",
            "Shift+F F = ultimate (Voidborn: F, Shift+F, Shift+F F F, Shift+F F, and F F)."};

    /** The comment above controls.custom-keybinds (the same text as in the plugin's own config.yml). */
    private static final String[] CUSTOM_KEYBINDS_COMMENT = {
            "true = every player can pick their own key for each ability with /power keybinds (or /power -> Controls):",
            "\"Press a key\" saves whatever they press, or they pick from the list: Shift + F taps, F taps, Shift + 1-9,",
            "Shift + Q, Shift + left click, a double-tap of Shift, Shift + Jump, Shift + Sprint, or no key.",
            "Any other key (like R) works once they put a Minecraft control on it (Options -> Controls -> Key Binds).",
            "Their keys are saved and stay when they log out.",
            "false = everybody uses the layout above; /power keybinds only shows the keys."};

    /** Every ability that got a new type (and a new name) in 1.6.0, as powers.<this>. */
    private static final String[] CHANGED_IN_1_6 = {
            "strikedown.abilities.2", "strikedown.abilities.3", "strikedown.abilities.4",
            "eclipse.abilities.1", "eclipse.abilities.2", "eclipse.abilities.5",
            "light.abilities.2",
            "dark.abilities.1", "dark.abilities.2", "dark.abilities.3",
            "shadow.abilities.1",
            "inferno.abilities.2",
            "verdant.abilities.1", "verdant.abilities.2",
            "tidal.abilities.1",
            "terra.abilities.1", "terra.abilities.2", "terra.abilities.3",
            "gale.abilities.2",
            "gravity.abilities.1", "gravity.abilities.2",
            "soul.abilities.2", "soul.abilities.3",
            "crystal.abilities.2",
            "venom.abilities.1", "venom.abilities.2", "venom.abilities.3",
            "nebula.abilities.2",
            "phoenix.abilities.2",
            "abyss.abilities.2",
            "quantum.abilities.2", "quantum.abilities.3",
            "nightmare.abilities.1",
            "prism.abilities.2", "prism.abilities.3"
    };

    /** Visual-effect intensity each power starts with: Void by far the most, then StrikeDown, Eclipse, everyone else. */
    private static double defaultVfx(Power p) {
        return switch (p) {
            case VOID -> 10.0;
            case STRIKEDOWN -> 6.0;
            case ECLIPSE -> 3.0;
            default -> 1.0;
        };
    }

    /**
     * Up to 1.12 an ability's damage was a base number in HP that every hit multiplied by damage.multiplier (1.5),
     * by its power's rarity (damage.rarity-multipliers) and by the power's damage-multiplier, and then cut down to
     * damage.protection.max-per-hit times the rarity. Cooldowns were multiplied by cooldowns.multiplier and the power's
     * cooldown-multiplier. Now an ability's damage is the hearts one hit really does, its cooldown is the real number
     * of seconds, and each power has its own max-damage-per-hit. This works the real numbers out once from the old
     * settings (the server's own changes included), so every ability hits players and recharges exactly as before.
     */
    private static void convertDamage(FileConfiguration cfg) {
        double global = Math.max(0, cfg.getDouble("damage.multiplier", 1.5));
        double perHit = cfg.getDouble("damage.protection.max-per-hit", 8.0);
        boolean protect = cfg.getBoolean("damage.protection.enabled", true);
        double cdGlobal = Math.max(0, cfg.getDouble("cooldowns.multiplier", 1.0));
        for (Power p : Power.values()) {
            // a power that isn't in config.yml yet (added in this update, like Fate and Gorgon) simply starts at its defaults
            if (!cfg.contains("powers." + p.id(), true)) continue;
            String b = "powers." + p.id() + ".";
            double rarity = Math.max(0, cfg.getDouble("damage.rarity-multipliers." + p.rarity().name(),
                    PowerManager.rarityScale(p.rarity())));
            double own = Math.max(0, cfg.getDouble(b + "damage-multiplier", p == Power.VOID ? 1.25 : 1.0));
            double cdMul = cdGlobal * Math.max(0, cfg.getDouble(b + "cooldown-multiplier", 1.0));
            // the most one hit of this power could do to a player, in HP (0 = no limit)
            double cap = perHit > 0 ? perHit * rarity * Math.max(1.0, own) : 0;
            cfg.set(b + "max-damage-per-hit", PowerManager.hearts(cap / 2.0));
            for (int slot = 1; slot <= p.abilityCount(); slot++) {
                String ab = b + "abilities." + slot + ".";
                double hp = Math.max(0, cfg.getDouble(ab + "damage", p.ability(slot).damage())) * global * rarity * own;
                // players never took more than the max per hit anyway, so that is what the ability does now
                if (protect && cap > 0) hp = Math.min(hp, cap);
                cfg.set(ab + "damage", PowerManager.hearts(hp / 2.0));
                if (cdMul != 1.0) {
                    double cd = Math.max(0, cfg.getDouble(ab + "cooldown", p.ability(slot).cooldown())) * cdMul;
                    cfg.set(ab + "cooldown", Math.round(cd * 10) / 10.0);
                }
            }
            cfg.set(b + "damage-multiplier", null);
            cfg.set(b + "cooldown-multiplier", null);
        }
        cfg.set("damage.multiplier", null);
        cfg.set("damage.rarity-multipliers", null);
        cfg.set("damage.protection.max-per-hit", null);
        cfg.set("cooldowns", null);
        // the rest of the protection is in hearts now too
        for (String key : new String[]{"min-per-hit", "burst-cap", "leave-health"}) {
            String path = "damage.protection." + key;
            if (cfg.contains(path, true)) cfg.set(path, Math.round(cfg.getDouble(path) / 2.0 * 100) / 100.0);
        }
        setComment(cfg, "damage",
                "Every ability's damage is set in its power's folder (powers.<name>.abilities.<slot>.damage), in hearts:",
                "exactly what one hit does, nothing is multiplied on top. Cooldowns there are the real seconds.");
        setComment(cfg, "damage.protection",
                "Abilities hurt (players will need to heal), but nobody gets instantly deleted:",
                "you always get a chance to run, heal or fight back. Everything here is in hearts.",
                "(How much one hit of a power can do is that power's own max-damage-per-hit.)");
        setComment(cfg, "damage.protection.burst-cap",
                "After taking this many hearts of ability damage within burst-window-seconds,",
                "any more ability damage in that window is reduced by burst-reduction (0.5 = 50% less).");
        setComment(cfg, "damage.protection.min-per-hit",
                "The burst cap never makes a hit smaller than this many hearts, so abilities",
                "always take a real chunk of health instead of 0.1 hearts. 0 = off.");
        setComment(cfg, "damage.protection.leave-health",
                "The hearts a player is left with instead of dying to one hit.");
        // the explanation of the powers section at the bottom of config.yml
        try {
            if (cfg.getDefaults() instanceof FileConfiguration defaults && !defaults.options().getFooter().isEmpty()) {
                cfg.options().setFooter(defaults.options().getFooter());
            }
        } catch (RuntimeException ignored) {
            // comments are only a bonus
        }
    }

    /**
     * Up to 1.14 a hit could still end up bigger or smaller than its number: each power's max-damage-per-hit cut big hits
     * down on players, the protection (burst cap, no one-shots) shrank hits in a fight, blocking with a shield halved the
     * part armor took off, and the big final blasts of some abilities secretly did 1.5x to 6x the ability's damage.
     * Now every hit does exactly its number: those final blasts get their own finale-damage (worked out here from the
     * old settings, so they hit players exactly as hard as before), max-damage-per-hit is gone, and the protection is
     * off (unless the owner had changed it; it can be turned back on in /power config).
     */
    private static void exactDamage(FileConfiguration cfg) {
        boolean protect = cfg.getBoolean("damage.protection.enabled", true);
        for (Power p : Power.values()) {
            // a power that isn't in config.yml yet simply starts at its defaults
            if (!cfg.contains("powers." + p.id(), true)) continue;
            String b = "powers." + p.id() + ".";
            // the most one hit of this power could do to a player, in hearts (0 = no limit)
            double cap = protect ? Math.max(0, cfg.getDouble(b + "max-damage-per-hit", PowerManager.oldMaxHit(p))) : 0;
            for (int slot = 1; slot <= p.abilityCount(); slot++) {
                Archetype type = p.ability(slot).type();
                String ab = b + "abilities." + slot + ".";
                if (!type.hasFinale() || cfg.contains(ab + "finale-damage", true)) continue;
                double finale = Math.max(0, cfg.getDouble(ab + "damage", PowerManager.legacyDamage(p, slot))) * type.oldFinaleMultiplier();
                if (cap > 0) finale = Math.min(finale, cap);
                cfg.set(ab + "finale-damage", PowerManager.hearts(finale));
            }
            cfg.set(b + "max-damage-per-hit", null);
        }
        replaceOldDefault(cfg, "damage.protection.enabled", true, false);
        setComment(cfg, "damage",
                "Every ability's damage is set in its power's folder (powers.<name>.abilities.<slot>.damage), in hearts:",
                "exactly what one hit does, to players and mobs alike. Abilities that end in a big final blast also have",
                "finale-damage: exactly what that blast does. Cooldowns there are the real seconds.");
        setComment(cfg, "damage.protection",
                "Optional protection against fast kills. It is OFF by default, because it makes some hits smaller than",
                "their damage number. Everything here is in hearts.");
        setComment(cfg, "damage.protection.enabled",
                "false = every hit does exactly its damage (default).",
                "true  = after burst-cap hearts in burst-window-seconds further hits are reduced, and a player above",
                "        no-one-shot-above-percent health can't die to one hit.");
        // the explanation of the powers section at the bottom of config.yml
        try {
            if (cfg.getDefaults() instanceof FileConfiguration defaults && !defaults.options().getFooter().isEmpty()) {
                cfg.options().setFooter(defaults.options().getFooter());
            }
        } catch (RuntimeException ignored) {
            // comments are only a bonus
        }
    }

    /**
     * 1.17.0: every ability's damage, final blast and cooldown that is still at its 1.16 default moves to the new balance
     * (PowerManager.defaultDamage, defaultFinale and defaultCooldown). Numbers the owner changed are kept.
     */
    private static void rebalance(FileConfiguration cfg) {
        for (Power p : Power.values()) {
            // a power that isn't in config.yml yet simply starts with the new numbers
            if (!cfg.contains("powers." + p.id(), true)) continue;
            for (int slot = 1; slot <= p.abilityCount(); slot++) {
                String ab = "powers." + p.id() + ".abilities." + slot + ".";
                replaceIfOld(cfg, ab + "damage", PowerManager.legacyDamage(p, slot), PowerManager.defaultDamage(p, slot));
                Archetype type = p.ability(slot).type();
                if (type.hasFinale()) {
                    double finale = PowerManager.defaultFinale(p, slot);
                    replaceIfOld(cfg, ab + "finale-damage", PowerManager.legacyFinale(p, slot), finale);
                    // a server that had the protection off when 1.15 worked out the final blasts got them without the old cap
                    replaceIfOld(cfg, ab + "finale-damage",
                            PowerManager.hearts(PowerManager.legacyDamage(p, slot) * type.oldFinaleMultiplier()), finale);
                }
                replaceIfOld(cfg, ab + "cooldown", PowerManager.legacyCooldown(p, slot), PowerManager.defaultCooldown(p, slot));
            }
        }
    }

    /**
     * 1.20.0: the weaker rarities hit harder (Common 3 hearts instead of 2 ... Mythic 4.2 instead of 4). Every damage and
     * final blast still at its 1.17 default moves to the new one; Voidborn's numbers stay as they were.
     */
    private static void rebalance120(FileConfiguration cfg) {
        for (Power p : Power.values()) {
            // a power that isn't in config.yml yet simply starts with the new numbers
            if (!cfg.contains("powers." + p.id(), true)) continue;
            for (int slot = 1; slot <= p.abilityCount(); slot++) {
                String ab = "powers." + p.id() + ".abilities." + slot + ".";
                replaceIfOld(cfg, ab + "damage", PowerManager.damage117(p, slot), PowerManager.defaultDamage(p, slot));
                if (p.ability(slot).type().hasFinale()) {
                    replaceIfOld(cfg, ab + "finale-damage", PowerManager.finale117(p, slot), PowerManager.defaultFinale(p, slot));
                }
            }
        }
    }

    /** A power's passive effects the way config.yml lists them, like "SPEED 2". */
    private static List<String> passiveList(Power p) {
        List<String> out = new ArrayList<>();
        for (Passive.Buff buff : p.passive().buffs()) out.add(Passive.format(buff));
        return out;
    }

    /** Sets a list to its new default if it still holds the old one exactly (any letter case). */
    private static void replaceListIfOld(FileConfiguration cfg, String path, List<String> oldValue, List<String> newValue) {
        if (!cfg.isList(path)) return;
        List<String> have = new ArrayList<>();
        for (String s : cfg.getStringList(path)) have.add(s.trim().toUpperCase(java.util.Locale.ROOT));
        List<String> old = new ArrayList<>();
        for (String s : oldValue) old.add(s.toUpperCase(java.util.Locale.ROOT));
        if (have.equals(old)) cfg.set(path, newValue);
    }

    /** Sets a number to its new default if it still holds the old one (whole or decimal, like 7 or 7.0). */
    private static void replaceIfOld(FileConfiguration cfg, String path, double oldValue, double newValue) {
        if (!cfg.contains(path, true)) return;
        if (cfg.get(path) instanceof Number n && Math.abs(n.doubleValue() - oldValue) < 1e-6) cfg.set(path, newValue);
    }

    /** Replaces the comment above a setting in config.yml (only if the setting is in the file). */
    private static void setComment(FileConfiguration cfg, String path, String... lines) {
        if (!cfg.contains(path, true)) return;
        try {
            cfg.setComments(path, List.of(lines));
        } catch (RuntimeException ignored) {
            // comments are only a bonus
        }
    }

    /** Changes a setting to its new default, but only if it still has the old default (the owner never touched it). */
    private static void replaceOldDefault(FileConfiguration cfg, String path, double oldValue, double newValue) {
        if (cfg.contains(path, true) && cfg.getDouble(path) == oldValue) cfg.set(path, newValue);
    }

    /** The same for whole numbers (durations and counts), so they stay whole numbers in config.yml. */
    private static void replaceOldDefault(FileConfiguration cfg, String path, int oldValue, int newValue) {
        if (cfg.contains(path, true) && cfg.getDouble(path) == oldValue) cfg.set(path, newValue);
    }

    /** The same for on/off settings. */
    private static void replaceOldDefault(FileConfiguration cfg, String path, boolean oldValue, boolean newValue) {
        if (cfg.contains(path, true) && cfg.isBoolean(path) && cfg.getBoolean(path) == oldValue) cfg.set(path, newValue);
    }

    public Displays displays() { return displays; }
    public Combat combat() { return combat; }
    public PowerManager powers() { return powers; }
    public AbilityEngine engine() { return engine; }
    public RollManager rolls() { return rolls; }
    public PowersGui gui() { return gui; }
}
