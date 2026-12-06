package com.mythicpowers.power;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.potion.PotionEffectType;

import static com.mythicpowers.power.AbilitySpec.ab;
import static com.mythicpowers.power.Archetype.*;
import static com.mythicpowers.power.Rarity.*;
import static com.mythicpowers.power.Status.*;

/**
 * All 40 powers. Most have 2 abilities + 1 ultimate + 1 passive. The three VOIDBORN powers
 * (Void, Eclipse, StrikeDown) have 4 abilities + 1 ultimate + 1 passive.
 * ab(name, description, archetype, cooldownSec, damageHP, radius, range, duration/count, status)
 */
public enum Power {

    // ======================== THE ORIGINAL EIGHT ========================

    VOID("Void", VOIDBORN, Material.ECHO_SHARD, "◈", "erased from existence",
            "The hungry nothing that was here before the stars. The first and mightiest of the Voidborn, and the strongest power there is: five abilities that hit harder than any other, ten times the effects of a normal power, and an ultimate that tears a black hole open over the battlefield.",
            Theme.of(0x7A2CFF, 0x14002B, 0xD6A8FF, Material.BLACK_CONCRETE, Material.PURPLE_STAINED_GLASS, "◈⟡✧◇⊘◬",
                    Sound.BLOCK_END_PORTAL_FRAME_FILL, Sound.BLOCK_RESPAWN_ANCHOR_DEPLETE),
            // 1.20: Strength I (was III, which made a sword crit close to a one-shot) and Resistance I instead
            Passive.effects("Voidwalker", "The void walks with you: permanent Speed II, Strength I, Resistance I and Fire Resistance, and you never take fall damage.",
                    Passive.Special.NO_FALL,
                    new Passive.Buff(PotionEffectType.SPEED, 1),
                    new Passive.Buff(PotionEffectType.STRENGTH, 0),
                    new Passive.Buff(PotionEffectType.RESISTANCE, 0),
                    new Passive.Buff(PotionEffectType.FIRE_RESISTANCE, 0)),
            ab("Rift Lance", "Tear a triple lance of pure nothingness through space, piercing every foe in its path and leaving a wound in reality behind.", BEAM, 4, 9, 2.0, 40, 0, SLOW),
            ab("Null Gate", "Step through a rift in reality. A black hole swallows the spot you leave and another one detonates where you arrive.", BLINK, 5, 9, 5.5, 28, 0, BLIND),
            ab("Oblivion Swarm", "Release eight hunting fragments of the void that seek out enemies and burst into tiny black holes.", ORB, 7, 5, 4, 40, 8, DARKNESS),
            ab("Unmaking", "Brand up to eight enemies. A moment later the void tears them out of existence and silences their powers.", MARK, 10, 12, 0, 32, 30, SILENCE),
            ab("Event Horizon", "Rise above the battlefield and open a black hole in the sky, circled by three smaller ones. It drags everything in, void lightning tears the ground apart, then it collapses in a cataclysmic explosion.", OBLIVION, 70, 2.5, 15, 0, 140, SLOW)),

    STRIKEDOWN("StrikeDown", VOIDBORN, Material.MACE, "⚡", "struck down from the heavens",
            "Void's abyss and Eclipse's fire, bound together by the storm. Second only to Void itself: five abilities, a black hole and a black sun in one ultimate, and meteors that fall on every enemy within 100 blocks.",
            Theme.of(0xFFD21F, 0x7A2CFF, 0xFF8A1F, Material.GOLD_BLOCK, Material.YELLOW_STAINED_GLASS, "⚡◈◉ϟ✦",
                    Sound.ITEM_TRIDENT_THUNDER, Sound.ENTITY_LIGHTNING_BOLT_THUNDER),
            // 1.20: Strength I (was II)
            Passive.effects("Stormborn", "Permanent Speed II, Fire Resistance and Strength I, and like Void you never take fall damage.",
                    Passive.Special.NO_FALL,
                    new Passive.Buff(PotionEffectType.SPEED, 1),
                    new Passive.Buff(PotionEffectType.FIRE_RESISTANCE, 0),
                    new Passive.Buff(PotionEffectType.STRENGTH, 0)),
            ab("Smite", "Call a bolt down on the enemy in your sights. It leaps between up to six foes, striking each one down.", CHAIN, 4.5, 7, 9, 32, 6, SLOW),
            ab("Skybreaker", "Leap up into the storm and come crashing down where you look like a thunderbolt, blasting every enemy around you into the air.", LEAP, 6, 7, 5.5, 26, 0, KNOCKUP),
            ab("Mace of Heaven", "Hurl a mace of living lightning. It smashes through every enemy on its way out, flies back to your hand and smashes them again, silencing their powers.", BOOMERANG, 7, 6.5, 2.8, 26, 0, SILENCE),
            ab("Thunderhead", "Call a storm cloud down where you look. For 5 seconds it hurls lightning at the two closest enemies every half second.", TOTEM, 12, 3.2, 10, 26, 100, SLOW),
            ab("Wrath of Heaven", "Rise into the storm as Void's black hole and Eclipse's black sun circle each other in the sky. Lightning strikes down everything around you, meteors fall on every enemy within 100 blocks, then the two collide in one colossal blast.", JUDGEMENT, 80, 3.5, 13, 100, 120, SLOW)),

    NULL("Null", LEGENDARY, Material.STRUCTURE_VOID, "∅", "nullified",
            "Not darkness, not light: the absence of everything. Null deletes power and leaves only silence behind.",
            Theme.of(0xF2F2F2, 0x2A2A2A, 0x3DFFD8, Material.WHITE_CONCRETE, Material.LIGHT_GRAY_STAINED_GLASS, "∅⌀Ø⊘",
                    Sound.BLOCK_BEACON_DEACTIVATE, Sound.BLOCK_CONDUIT_DEACTIVATE),
            Passive.effect("Unwritten", "Permanent Resistance I.", PotionEffectType.RESISTANCE, 0),
            ab("Zero Point", "Brand up to five enemies in front of you. A moment later their existence is set to zero, silencing their powers.", MARK, 13, 7, 0, 20, 30, SILENCE),
            ab("Static Erasure", "Release a crescent of static that erases everything it passes through.", WAVE, 9, 5, 3, 16, 1, WEAKNESS),
            ab("Absolute Null", "Collapse an area into a null field. Enemies inside are trapped, silenced and slowly deleted.", PRISON, 75, 1.8, 6, 22, 80, SILENCE)),

    LIGHT("Light", EPIC, Material.GLOWSTONE_DUST, "✦", "purified",
            "Blinding radiance given form. Light strikes from afar and passes judgement on all beneath it.",
            Theme.of(0xFFF3B0, 0xFFC93C, 0xFFFFFF, Material.PEARLESCENT_FROGLIGHT, Material.YELLOW_STAINED_GLASS, "✦✧☀✶",
                    Sound.BLOCK_BEACON_ACTIVATE, Sound.BLOCK_AMETHYST_BLOCK_CHIME),
            Passive.effect("Radiance", "Permanent night vision.", PotionEffectType.NIGHT_VISION, 0),
            ab("Sunlance", "Fire a searing lance of light that reveals everything it pierces.", BEAM, 7, 5, 1.2, 28, 0, GLOW),
            ab("Aegis of Light", "Raise a wall of holy light in front of you for 5 seconds. Enemies who touch it are blinded and thrown back, and arrows bounce off it.", WALL, 13, 5, 4.5, 4, 100, BLIND),
            ab("Judgement", "Call down a storm of radiant spears from the heavens upon the target area.", RAIN, 75, 3, 7, 28, 70, GLOW)),

    DARK("Dark", EPIC, Material.WITHER_ROSE, "☽", "consumed",
            "The crimson dark that hunts. Dark withers its prey and smothers the light around them.",
            Theme.of(0xC41E3A, 0x1A0008, 0x5C0A1E, Material.POLISHED_BLACKSTONE, Material.RED_STAINED_GLASS, "☽✠✟☾",
                    Sound.ENTITY_WITHER_SHOOT, Sound.ENTITY_WITHER_BREAK_BLOCK),
            Passive.effect("Night Hunter", "Permanent Haste I.", PotionEffectType.HASTE, 0),
            ab("Blood Crescent", "Hurl a blood-red crescent that cuts through every enemy on its way out, then curves back to your hand and cuts them again, smothering them in darkness.", BOOMERANG, 9, 4.5, 2.2, 20, 0, DARKNESS),
            ab("Shackles of Night", "Chain the enemy you look at to yourself for 3 seconds. The chain withers them, and if they try to run it drags them back.", TETHER, 14, 1.6, 3, 20, 60, WITHER),
            ab("Blood Moon", "Raise a blood moon over the battlefield. For 6 seconds it strikes the three closest enemies beneath it with crimson lightning every half second.", TOTEM, 80, 3.2, 10, 22, 120, WITHER)),

    SHADOW("Shadow", RARE, Material.PHANTOM_MEMBRANE, "◐", "swallowed by shadow",
            "Swift and unseen. Shadow strikes from angles no one is watching.",
            Theme.of(0x6E6E8C, 0x0E0E14, 0xB9B9D6, Material.GRAY_CONCRETE, Material.TINTED_GLASS, "◐◑◒◓",
                    Sound.ENTITY_ILLUSIONER_MIRROR_MOVE, Sound.ENTITY_PLAYER_ATTACK_SWEEP),
            Passive.effect("Shadowstep", "Permanent Speed I.", PotionEffectType.SPEED, 0),
            ab("Shade Double", "Melt into the shadows and turn invisible. A shadow double of you runs on ahead and bursts when an enemy reaches it or after 2 seconds, blinding everyone nearby.", DECOY, 9, 5.5, 3.5, 10, 40, BLIND),
            ab("Silhouette Strike", "Vanish and reappear where you are looking, tearing into nearby enemies.", BLINK, 10, 5, 3, 15, 0, WEAKNESS),
            ab("Thousand Shades", "Summon orbiting shadow blades that shred everything around you.", AURA, 60, 2, 4.5, 0, 120, BLIND)),

    ECLIPSE("Eclipse", VOIDBORN, Material.SUNFLOWER, "◉", "eclipsed",
            "When the moon devours the sun. A Voidborn power born where the light dies: five abilities, the corona's fire in every blow, and an ultimate that hangs a burning black sun over the battlefield.",
            Theme.of(0xFF8A1F, 0x0B0B0B, 0xFFE3A3, Material.BLACK_CONCRETE, Material.ORANGE_STAINED_GLASS, "◉☉◯●",
                    Sound.BLOCK_BEACON_POWER_SELECT, Sound.ENTITY_GENERIC_EXPLODE),
            Passive.effect("Corona", "The corona burns in your blows: permanent Strength I.", PotionEffectType.STRENGTH, 0),
            ab("Coronal Ray", "Pour a ray of corona fire out of your hands for 1.5 seconds. It follows your aim, pierces every foe in its path and sets them ablaze.", RAY, 7, 1.6, 1.8, 36, 30, BURN),
            ab("Moonshadow", "Vanish into the moon's shadow and leave a burning double of yourself behind. It walks on without you and explodes when an enemy gets close or after 2 seconds, blinding everyone around it.", DECOY, 8, 7, 4.5, 12, 40, BLIND),
            ab("Corona Ring", "Unleash the burning corona in a ring around you, setting every nearby enemy ablaze.", NOVA, 9, 7, 6.5, 0, 0, BURN),
            ab("Totality", "Hang a miniature eclipse where you look. It drags enemies in, blinds them and scorches them with every pulse before it collapses.", SINGULARITY, 13, 2, 5.5, 24, 60, BLIND),
            ab("Black Sun", "Rise into the sky and become the eclipse. A burning black sun sweeps the ground with corona flares, its pulses throw everyone back, then it explodes like a dying star.", CORONA, 90, 2, 12, 0, 140, BURN)),

    ASTRAL("Astral", LEGENDARY, Material.NETHER_STAR, "✶", "scattered across the stars",
            "Power drawn from the constellations. Astral bends starlight into bolts, chains and meteors.",
            Theme.of(0x7FDBFF, 0x3D2C8D, 0xFFFFFF, Material.AMETHYST_BLOCK, Material.LIGHT_BLUE_STAINED_GLASS, "✶✷✸✹",
                    Sound.ENTITY_ILLUSIONER_PREPARE_MIRROR, Sound.ENTITY_FIREWORK_ROCKET_TWINKLE),
            Passive.special("Starborne", "You drift down like starlight and never take fall damage.", Passive.Special.NO_FALL),
            ab("Starfall Bolt", "Launch a seeking star that explodes into stardust.", ORB, 8, 6, 3.5, 30, 1, GLOW),
            ab("Constellation", "Link enemies with starlight; the bolt leaps between up to five foes.", CHAIN, 12, 5, 7, 24, 5, SLOW),
            ab("Meteor Storm", "Tear meteors out of the sky and slam them into the target area.", RAIN, 80, 3.5, 7, 28, 70, KNOCKUP)),

    CHAOS("Chaos", MYTHIC, Material.END_CRYSTAL, "✺", "torn apart by chaos",
            "Pure, unpredictable entropy. Chaos never looks the same twice and curses everything it touches.",
            new Theme(0xFF1F5A, 0x00F0FF, 0xFFD000, Material.MAGENTA_GLAZED_TERRACOTTA, Material.MAGENTA_STAINED_GLASS, "✺✹☄✷",
                    Sound.ENTITY_EVOKER_CAST_SPELL, Sound.ENTITY_FIREWORK_ROCKET_BLAST, Theme.Mode.CHAOTIC),
            Passive.effect("Entropy", "Permanent Haste II.", PotionEffectType.HASTE, 1),
            ab("Entropy Bolt", "A crackling bolt of chaos that jumps between four enemies, scrambling their senses.", CHAIN, 9, 5, 7, 22, 4, NAUSEA),
            ab("Paradox Wave", "Release a wave of broken physics that flings enemies into the air.", WAVE, 11, 6, 3.5, 18, 1, LEVITATE),
            ab("Pandemonium", "Reality shatters. Chaotic strikes rain across a huge area, each carrying a random curse.", CATACLYSM, 90, 4, 10, 0, 90, RANDOM)),

    // ======================== TWENTY MORE ========================

    INFERNO("Inferno", COMMON, Material.BLAZE_POWDER, "♨", "incinerated",
            "Living wildfire. Inferno sets the world ablaze and leaves nothing but ash.",
            Theme.of(0xFF5A00, 0xFFB000, 0x8B0000, Material.MAGMA_BLOCK, Material.ORANGE_STAINED_GLASS, "♨✹✦",
                    Sound.ITEM_FIRECHARGE_USE, Sound.ENTITY_BLAZE_SHOOT),
            Passive.effect("Heatproof", "Permanent fire resistance.", PotionEffectType.FIRE_RESISTANCE, 0),
            ab("Flame Lance", "Fire a lance of white-hot flame that ignites everything it pierces.", BEAM, 7, 5, 1.2, 24, 0, BURN),
            ab("Flamethrower", "Breathe a roaring stream of fire for 2.5 seconds. It follows your aim and burns everything in front of you.", RAY, 12, 1.1, 1.4, 10, 50, BURN),
            ab("Hellstorm", "Rain molten meteors upon the target area.", RAIN, 75, 3, 7, 26, 70, BURN)),

    FROST("Frost", COMMON, Material.BLUE_ICE, "❄", "shattered",
            "The bite of eternal winter. Frost slows, freezes and shatters.",
            Theme.of(0xA8E6FF, 0xFFFFFF, 0x3FA9F5, Material.BLUE_ICE, Material.LIGHT_BLUE_STAINED_GLASS, "❄❅❆✻",
                    Sound.ENTITY_PLAYER_HURT_FREEZE, Sound.BLOCK_GLASS_BREAK),
            Passive.effect("Permafrost Skin", "Permanent Resistance I.", PotionEffectType.RESISTANCE, 0),
            ab("Glacial Shard", "Hurl a spinning shard of ice that shatters into a freezing burst.", ORB, 8, 6, 3, 28, 1, FREEZE),
            ab("Frost Nova", "Blast freezing air outward, frostbiting all nearby enemies.", NOVA, 12, 5, 5, 0, 0, FREEZE),
            ab("Absolute Zero", "Freeze an entire area solid. Enemies inside are locked in place and slowly shattered.", PRISON, 70, 1.6, 6, 20, 80, FREEZE)),

    TEMPEST("Tempest", RARE, Material.LIGHTNING_ROD, "ϟ", "struck down",
            "The fury of the storm. Tempest moves like lightning and strikes like thunder.",
            Theme.of(0x9BE7FF, 0x2D5BFF, 0xFFFFFF, Material.LIGHT_BLUE_CONCRETE, Material.CYAN_STAINED_GLASS, "ϟ⚡✧",
                    Sound.ITEM_TRIDENT_THUNDER, Sound.ENTITY_LIGHTNING_BOLT_IMPACT),
            Passive.effect("Charged", "Permanent Speed I.", PotionEffectType.SPEED, 0),
            ab("Arc Lightning", "A bolt of lightning that arcs between up to four enemies.", CHAIN, 9, 5, 7, 24, 4, SLOW),
            ab("Thunder Step", "Become lightning and dash forward, launching enemies you pass.", DASH, 8, 5, 2.4, 10, 0, KNOCKUP),
            ab("Storm Lord", "Rise into the sky and call a relentless lightning storm down on the area.", CATACLYSM, 85, 3.5, 9, 0, 80, SLOW)),

    BLOOD("Blood", RARE, Material.REDSTONE, "✚", "drained dry",
            "Every heartbeat is a weapon. Blood steals life from its enemies to fuel its own.",
            Theme.of(0xD0002A, 0x4A000E, 0xFF5C7A, Material.REDSTONE_BLOCK, Material.RED_STAINED_GLASS, "✚♱☩✟",
                    Sound.ENTITY_WARDEN_HEARTBEAT, Sound.ENTITY_PLAYER_HURT_SWEET_BERRY_BUSH),
            Passive.special("Bloodlust", "Killing an enemy heals you for 2❤.", Passive.Special.HEAL_ON_KILL),
            ab("Hemorrhage", "Slash a crescent of blood forward, stealing life from everyone it cuts.", WAVE, 9, 5, 3, 15, 1, LIFESTEAL),
            ab("Crimson Brand", "Brand enemies in front of you; their blood bursts out and flows back to you.", MARK, 13, 6, 0, 18, 30, LIFESTEAL),
            ab("Sanguine Maelstrom", "Create a whirlpool of blood that drags enemies in and drains them.", SINGULARITY, 75, 1.6, 6.5, 22, 90, LIFESTEAL)),

    VERDANT("Verdant", COMMON, Material.OAK_SAPLING, "❦", "overgrown",
            "The patient wrath of the forest. Verdant binds, poisons and buries its enemies.",
            Theme.of(0x3DDC5A, 0x0F6B2A, 0xC6FF7A, Material.MOSS_BLOCK, Material.LIME_STAINED_GLASS, "❦❧✿❀",
                    Sound.BLOCK_GRASS_BREAK, Sound.BLOCK_CHORUS_FLOWER_GROW),
            Passive.special("Photosynthesis", "Regeneration I while standing in sunlight.", Passive.Special.PHOTOSYNTHESIS),
            ab("Strangling Vine", "A thorned vine latches onto the enemy you look at for 3 seconds, poisoning them and dragging them back if they run. Then it snaps and lashes everyone around them.", TETHER, 11, 1.5, 2.5, 16, 60, POISON),
            ab("Bramble Snare", "Plant a snare of brambles where you look. It hides for 15 seconds, and when an enemy steps close it snaps shut, rooting them and dragging everyone nearby into the middle.", TRAP, 12, 5, 3, 20, 300, ROOT),
            ab("Wrath of the Grove", "Five lines of ancient roots erupt from the ground in a wide fan.", ERUPTION, 60, 7, 2.2, 18, 5, KNOCKUP)),

    TIDAL("Tidal", COMMON, Material.HEART_OF_THE_SEA, "≋", "drowned",
            "The unstoppable weight of the ocean. Tidal crashes over enemies and drags them under.",
            Theme.of(0x1E90FF, 0x00CED1, 0xE0FFFF, Material.SEA_LANTERN, Material.LIGHT_BLUE_STAINED_GLASS, "≋∿≈",
                    Sound.ENTITY_GENERIC_SPLASH, Sound.ENTITY_PLAYER_SPLASH_HIGH_SPEED),
            Passive.effect("Child of the Sea", "Permanent Conduit Power.", PotionEffectType.CONDUIT_POWER, 0),
            ab("Surge", "Dissolve into a rushing surge of water and crash back together where you look, slowing everyone around you.", BLINK, 9, 5, 3.5, 16, 0, SLOW),
            ab("Maelstrom", "Open a swirling whirlpool that pulls enemies in.", SINGULARITY, 17, 1.3, 4.5, 20, 50, SLOW),
            ab("Tsunami", "Send three crushing walls of water rolling over your enemies.", WAVE, 60, 5, 6, 24, 3, KNOCKUP)),

    TERRA("Terra", COMMON, Material.DRIPSTONE_BLOCK, "▲", "crushed",
            "The strength of the mountains. Terra shakes the earth and buries its foes in stone.",
            Theme.of(0xC2A27A, 0x5C4033, 0xE8D5B0, Material.DRIPSTONE_BLOCK, Material.COBBLED_DEEPSLATE, "▲◆■",
                    Sound.ENTITY_IRON_GOLEM_ATTACK, Sound.ENTITY_ZOMBIE_ATTACK_IRON_DOOR),
            Passive.effect("Bedrock Body", "Permanent Resistance I.", PotionEffectType.RESISTANCE, 0),
            ab("Earthen Wall", "Raise a wall of stone light in front of you for 5 seconds. Enemies who touch it are slowed and thrown back, and arrows bounce off it.", WALL, 14, 4, 4, 4, 100, SLOW),
            ab("Earthshaker", "Leap high into the air and slam into the ground where you look, launching everyone around you skyward.", LEAP, 12, 6, 5, 14, 0, KNOCKUP),
            ab("Monolith", "Raise a towering monolith where you look. For 6 seconds it hurls stone at the three closest enemies every half second.", TOTEM, 65, 3, 9, 20, 120, SLOW)),

    GALE("Gale", COMMON, Material.FEATHER, "༄", "blown away",
            "The untamed sky. Gale is the fastest power alive and scatters enemies like leaves.",
            Theme.of(0xE8FFF7, 0x8FE3C8, 0xFFFFFF, Material.WHITE_STAINED_GLASS, Material.GLASS, "༄≈∿",
                    Sound.ENTITY_PHANTOM_FLAP, Sound.ENTITY_ENDER_DRAGON_FLAP),
            Passive.effect("Tailwind", "Permanent Speed II.", PotionEffectType.SPEED, 1),
            ab("Cyclone Dash", "Ride a cyclone forward, flinging enemies into the air.", DASH, 6, 4, 2.5, 10, 0, KNOCKUP),
            ab("Wind Blade", "Throw a spinning blade of wind. It slices every enemy on its way out, then whirls back to you and slices them again, flinging them into the air.", BOOMERANG, 8, 4, 2.2, 16, 0, KNOCKUP),
            ab("Eye of the Storm", "Wrap yourself in a raging cyclone of wind blades.", AURA, 60, 2, 5, 0, 120, LEVITATE)),

    CHRONO("Chrono", MYTHIC, Material.CLOCK, "⌛", "erased from the timeline",
            "Master of the second hand. Chrono freezes time, rewinds mistakes and strikes before you can blink.",
            Theme.of(0xFFC857, 0x2EC4B6, 0xFFF4D6, Material.GOLD_BLOCK, Material.YELLOW_STAINED_GLASS, "⌛ⅫⅢⅥⅨ",
                    Sound.BLOCK_BELL_RESONATE, Sound.BLOCK_NOTE_BLOCK_BELL),
            Passive.effect("Quickened", "Permanent Haste II.", PotionEffectType.HASTE, 1),
            ab("Second Hand", "Fire a needle of frozen time that pierces and slows everything in its path.", BEAM, 7, 5, 1.2, 26, 0, SLOW),
            ab("Rewind", "Snap back to where you were 3 seconds ago, restoring the health you had then and damaging enemies you leave behind.", REWIND, 18, 5, 3.5, 0, 60, SLOW),
            ab("Stopped World", "Stop time in a large area. Enemies inside are frozen in place and torn apart by the stillness.", PRISON, 85, 1.6, 8, 20, 80, ROOT)),

    // 1.14.0: two more Mythic powers. Like Chaos and Chrono they are forces out of myth, and no Mythic power
    // shares an ability type with another.
    FATE("Fate", MYTHIC, Material.LOOM, "∞", "cut from the thread of fate",
            "The thread of every life, spun, measured and cut. Fate binds its enemies and decides when their thread runs out.",
            Theme.of(0x7B8CFF, 0x1A1446, 0xFFE3A3, Material.LAPIS_BLOCK, Material.BLUE_STAINED_GLASS, "ΚΛΑ∞",
                    Sound.BLOCK_TRIPWIRE_ATTACH, Sound.BLOCK_AMETHYST_BLOCK_CHIME),
            Passive.effects("Thread of Life", "Your thread runs long: permanent Speed I and Haste I.", Passive.Special.NONE,
                    new Passive.Buff(PotionEffectType.SPEED, 0),
                    new Passive.Buff(PotionEffectType.HASTE, 0)),
            ab("Thread of Fate", "Bind the enemy you look at with a golden thread of fate for 3 seconds. It cuts and weakens them every half second, drags them back if they try to run, then snaps and lashes everyone around them.", TETHER, 11, 1.7, 3, 22, 60, WEAKNESS),
            ab("Severed Thread", "Read the threads of up to five enemies in front of you. A moment later their threads are cut and their life unravels, withering them.", MARK, 13, 7, 0, 22, 30, WITHER),
            ab("Spindle of Necessity", "Set the great spindle of fate turning where you look. It winds every enemy nearby into its threads, cuts them with every turn and silences their powers, then snaps in a final blast.", SINGULARITY, 85, 2, 8, 24, 100, SILENCE)),

    GORGON("Gorgon", MYTHIC, Material.ZOMBIE_HEAD, "⚕", "turned to stone",
            "Medusa's curse made flesh. One look turns enemies to stone, and her serpents never let their prey escape.",
            Theme.of(0x3CCB8F, 0x2E3238, 0xF5D76E, Material.MOSSY_STONE_BRICKS, Material.GREEN_STAINED_GLASS, "⚕∿§",
                    Sound.ENTITY_CAT_HISS, Sound.BLOCK_STONE_BREAK),
            Passive.effects("Stoneblood", "Stone runs in your veins: permanent Resistance I, and you are immune to poison.",
                    Passive.Special.POISON_IMMUNE,
                    new Passive.Buff(PotionEffectType.RESISTANCE, 0)),
            ab("Petrifying Gaze", "Lock eyes with your enemies for 2 seconds. Your gaze follows your aim and slowly turns everything it touches to stone, slowing it.", RAY, 9, 1, 1.6, 24, 40, SLOW),
            ab("Serpent Swarm", "Loose three serpents from your hair. They hunt down enemies and burst in a spray of venom, poisoning everyone nearby.", ORB, 10, 3, 2.5, 28, 3, POISON),
            ab("Garden of Statues", "Raise the Gorgon's head where you look. For 5 seconds its stare turns the three closest enemies to stone every half second, rooting them in place.", TOTEM, 85, 2.8, 11, 24, 100, ROOT)),

    GRAVITY("Gravity", EPIC, Material.ANVIL, "⊗", "crushed under their own weight",
            "The one force nothing escapes. Gravity pulls, crushes and devours.",
            Theme.of(0xA45CFF, 0x1C1C3C, 0xE0C3FF, Material.CRYING_OBSIDIAN, Material.PURPLE_STAINED_GLASS, "⊗⊕⊙",
                    Sound.BLOCK_RESPAWN_ANCHOR_CHARGE, Sound.BLOCK_ANVIL_LAND),
            Passive.special("Featherfall", "You never take fall damage.", Passive.Special.NO_FALL),
            ab("Graviton Slam", "Leap into the air and come down with your weight multiplied, crushing the ground where you look and dragging everyone around into the crater.", LEAP, 11, 6, 5.5, 16, 0, PULL),
            ab("Gravity Well", "Plant a well of gravity where you look. It waits for 15 seconds, and when an enemy steps close it collapses, crushing and slowing everyone nearby and pulling them into the middle.", TRAP, 13, 7, 4, 22, 300, SLOW),
            ab("Singularity", "Create a black hole that devours everything around it before exploding.", SINGULARITY, 80, 1.8, 7.5, 22, 100, SLOW)),

    SOUL("Soul", RARE, Material.SOUL_LANTERN, "☠", "reaped",
            "The ferryman's lantern. Soul hunts with wisps and tears the spirit from the body.",
            Theme.of(0x5CE1E6, 0x10313A, 0xBFFCFF, Material.SOUL_LANTERN, Material.CYAN_STAINED_GLASS, "☠✝⚚",
                    Sound.PARTICLE_SOUL_ESCAPE, Sound.ENTITY_VEX_CHARGE),
            Passive.effect("Spirit Sight", "Permanent night vision.", PotionEffectType.NIGHT_VISION, 0),
            ab("Wisp", "Release a hunting wisp that seeks out enemies and bursts.", ORB, 8, 6, 3, 30, 1, WEAKNESS),
            ab("Soul Siphon", "Hook the soul of the enemy you look at for 3 seconds. Their life flows back into you every half second, and the link drags them back if they run.", TETHER, 12, 1.6, 3, 18, 60, LIFESTEAL),
            ab("Soul Lantern", "Hang the ferryman's lantern where you look. For 6 seconds it reaps the three closest enemies with spectral bolts every half second.", TOTEM, 65, 2.6, 9, 20, 120, WITHER)),

    CRYSTAL("Crystal", RARE, Material.AMETHYST_CLUSTER, "❖", "crystallized",
            "Beauty sharp enough to kill. Crystal grows spikes, cages and razor shards.",
            Theme.of(0xE58CFF, 0x7B3FD1, 0xFFE6FF, Material.AMETHYST_BLOCK, Material.PINK_STAINED_GLASS, "❖◆◇",
                    Sound.BLOCK_AMETHYST_CLUSTER_PLACE, Sound.BLOCK_AMETHYST_CLUSTER_BREAK),
            Passive.effect("Hardened", "Permanent Resistance I.", PotionEffectType.RESISTANCE, 0),
            ab("Prism Spike", "Crystal spikes burst from the ground in a line.", ERUPTION, 11, 6, 1.8, 15, 1, SLOW),
            ab("Crystal Rampart", "Grow a wall of living crystal in front of you for 6 seconds. Enemies who touch it are cut, weakened and thrown back, and arrows bounce off it.", WALL, 13, 4.5, 4, 4, 120, WEAKNESS),
            ab("Crystal Cage", "Encase an area in living crystal, trapping and grinding down enemies inside.", PRISON, 70, 1.7, 6, 20, 80, ROOT)),

    VENOM("Venom", COMMON, Material.SPIDER_EYE, "☣", "dissolved",
            "Corrosive and relentless. Venom eats through armor, flesh and bone alike.",
            Theme.of(0x9CFF2E, 0x1F5A2E, 0xE6FF66, Material.SLIME_BLOCK, Material.LIME_STAINED_GLASS, "☣☠✣",
                    Sound.ENTITY_SLIME_SQUISH, Sound.ENTITY_PUFFER_FISH_STING),
            Passive.special("Antitoxin", "You are immune to poison.", Passive.Special.POISON_IMMUNE),
            ab("Contagion", "Infect the enemy in your sights with a plague that leaps from body to body, poisoning up to four enemies.", CHAIN, 8, 4.5, 6, 20, 4, POISON),
            ab("Molt", "Shed your skin and turn invisible. The toxic husk you leave behind bursts when an enemy comes close or after 2.5 seconds, poisoning everyone around it.", DECOY, 13, 6, 4, 0, 50, POISON),
            ab("Plague Storm", "Rise above a toxic sigil and let the plague rain down. Bolts of acid strike everything around where you stood, then the storm bursts.", CATACLYSM, 75, 3, 8, 0, 70, POISON)),

    ARCANE("Arcane", EPIC, Material.ENCHANTED_BOOK, "ᚨ", "unwritten",
            "The raw language of magic. Arcane writes runes into reality and detonates them.",
            Theme.of(0x8F5CFF, 0x00BFFF, 0xFF8CFF, Material.LAPIS_BLOCK, Material.BLUE_STAINED_GLASS, "ᚠᚢᚦᚨᚱᚲᚷᚹ",
                    Sound.ENTITY_ILLUSIONER_CAST_SPELL, Sound.BLOCK_ENCHANTMENT_TABLE_USE),
            Passive.special("Spellweaver", "All your cooldowns are 15% shorter.", Passive.Special.COOLDOWN_REDUCTION),
            ab("Arcane Missiles", "Fire three homing arcane missiles in quick succession.", ORB, 8, 3, 2.5, 28, 3, GLOW),
            ab("Runic Seal", "Seal enemies with a rune that detonates and silences them.", MARK, 13, 7, 0, 20, 30, SILENCE),
            ab("Grand Ritual", "Inscribe a vast ritual circle that bombards everything inside it.", CATACLYSM, 85, 3.5, 9, 0, 80, WEAKNESS)),

    NEBULA("Nebula", EPIC, Material.DRAGON_BREATH, "✹", "scattered into stardust",
            "The birthplace of stars. Nebula drifts in clouds of cosmic dust and ends in a supernova.",
            Theme.of(0xFF6EC7, 0x7B2FF7, 0x00E5FF, Material.MAGENTA_STAINED_GLASS, Material.PURPLE_STAINED_GLASS, "✹✧✦",
                    Sound.ENTITY_EVOKER_PREPARE_SUMMON, Sound.ENTITY_FIREWORK_ROCKET_TWINKLE),
            Passive.special("Weightless", "Weightless as cosmic dust: you never take fall damage.", Passive.Special.NO_FALL),
            ab("Cosmic Dust", "Sweep a glittering cloud of cosmic dust forward, blinding enemies.", WAVE, 9, 5, 3.5, 16, 1, BLIND),
            ab("Comet Trail", "Become a comet and streak forward, leaving a trail of starlight that reveals everyone you pass.", DASH, 9, 5, 2.5, 11, 0, GLOW),
            ab("Supernova", "Become a dying star and explode with catastrophic force.", NOVA, 70, 10, 10, 0, 0, BURN)),

    PHOENIX("Phoenix", LEGENDARY, Material.FIRE_CHARGE, "❂", "reduced to ashes",
            "The firebird that cannot die. Phoenix dives from the sky and rises again from its own ashes.",
            Theme.of(0xFF7B00, 0xFFD000, 0xFF2E00, Material.SHROOMLIGHT, Material.ORANGE_STAINED_GLASS, "❂✹✦",
                    Sound.ENTITY_ENDER_DRAGON_FLAP, Sound.ITEM_FIRECHARGE_USE),
            Passive.special("Rebirth", "Once every 5 minutes, survive a killing blow and rise from the ashes.", Passive.Special.REBIRTH),
            ab("Firewing Dash", "Dash forward on wings of flame, burning everything you pass.", DASH, 7, 5, 2.5, 10, 0, BURN),
            ab("Firebird Dive", "Spread your wings, soar into the sky and dive onto the spot you are looking at in a blast of fire.", LEAP, 11, 6, 4, 18, 0, BURN),
            ab("Sunfire Ascension", "Soar above a burning sigil and rain phoenix fire across the area.", CATACLYSM, 85, 3.5, 9, 0, 80, BURN)),

    ABYSS("Abyss", LEGENDARY, Material.NAUTILUS_SHELL, "◎", "dragged into the abyss",
            "What waits at the bottom of the ocean. Abyss drags its prey into the crushing dark.",
            Theme.of(0x0AFFE0, 0x001219, 0x00657A, Material.SCULK, Material.CYAN_STAINED_GLASS, "◎⚓≋",
                    Sound.BLOCK_SCULK_SHRIEKER_SHRIEK, Sound.ENTITY_WARDEN_ATTACK_IMPACT),
            Passive.effect("Deep Dweller", "Permanent Dolphin's Grace.", PotionEffectType.DOLPHINS_GRACE, 0),
            ab("Abyssal Tendril", "Lash out with a tendril from the deep that drags enemies toward you.", BEAM, 8, 5, 1.3, 22, 0, PULL),
            ab("Depth Mine", "Sink a pressurised mine where you look. It lurks for 15 seconds, and when an enemy comes close it implodes in crushing darkness, dragging everyone nearby into it.", TRAP, 11, 7, 4, 26, 300, DARKNESS),
            ab("Leviathan's Maw", "Open the jaws of the abyss, swallowing everything nearby.", SINGULARITY, 75, 1.7, 7, 22, 90, DARKNESS)),

    QUANTUM("Quantum", LEGENDARY, Material.ENDER_EYE, "Ψ", "decohered",
            "Everywhere and nowhere at once. Quantum phases through space and entangles its targets.",
            Theme.of(0x00FFA3, 0x0066FF, 0xE6FFF6, Material.LIGHT_BLUE_STAINED_GLASS, Material.LIME_STAINED_GLASS, "Ψψ⟨⟩",
                    Sound.BLOCK_CONDUIT_ACTIVATE, Sound.BLOCK_CONDUIT_ATTACK_TARGET),
            Passive.effect("Superposition", "Permanent Speed I.", PotionEffectType.SPEED, 0),
            ab("Phase Shift", "Phase through space to where you are looking, damaging enemies at the exit point.", BLINK, 8, 5, 3, 18, 0, SLOW),
            ab("Quantum Link", "Entangle yourself with the enemy you look at for 3 seconds. Every half second the link roots and damages them, and it drags them back if they try to run.", TETHER, 11, 1.6, 3, 22, 60, ROOT),
            ab("Particle Beam", "Fire an accelerated beam of particles for 5 seconds. It follows your aim and hits everything in its path with a random curse.", RAY, 75, 1.8, 2, 32, 100, RANDOM)),

    NIGHTMARE("Nightmare", EPIC, Material.WITHER_SKELETON_SKULL, "⚉", "lost in a nightmare",
            "The thing under the bed. Nightmare feeds on fear and traps enemies in endless dreams.",
            Theme.of(0xFF0055, 0x12001A, 0x9B1BA8, Material.CRYING_OBSIDIAN, Material.MAGENTA_STAINED_GLASS, "⚉☾✟",
                    Sound.ENTITY_ENDERMAN_SCREAM, Sound.ENTITY_PHANTOM_BITE),
            Passive.effect("Sleepless", "Permanent night vision.", PotionEffectType.NIGHT_VISION, 0),
            ab("Phantasm", "Vanish into the dark and leave a phantom of yourself behind. It drifts on and bursts into terror when an enemy gets close or after 2.5 seconds, filling everyone nearby with nausea.", DECOY, 12, 6, 4, 8, 50, NAUSEA),
            ab("Night Terror", "Vanish and appear where you look, plunging nearby enemies into darkness.", BLINK, 10, 5, 3, 15, 0, DARKNESS),
            ab("Endless Dream", "Trap an area in a nightmare that enemies cannot wake from.", PRISON, 75, 1.7, 6, 20, 80, DARKNESS)),

    PRISM("Prism", RARE, Material.PRISMARINE_CRYSTALS, "△", "refracted into light",
            "Light split into every colour. Prism dazzles, refracts and never shows the same colour twice.",
            new Theme(0xFF4DFF, 0x4DFFFF, 0xFFFF4D, Material.GLASS, Material.WHITE_STAINED_GLASS, "△▽◇",
                    Sound.BLOCK_NOTE_BLOCK_CHIME, Sound.BLOCK_GLASS_BREAK, Theme.Mode.SPECTRUM),
            Passive.effect("Lightfooted", "Permanent Speed I.", PotionEffectType.SPEED, 0),
            ab("Refraction Beam", "Fire a rainbow beam that blinds everything it passes through.", BEAM, 7, 5, 1.2, 26, 0, BLIND),
            ab("Prism Disc", "Throw a spinning disc of split light. It cuts through every enemy on its way out and again on its way back, leaving them glowing.", BOOMERANG, 10, 4, 2, 18, 0, GLOW),
            ab("Spectrum Ray", "Channel a ray of every colour for 5 seconds. It follows your aim and blinds everything it passes through.", RAY, 60, 1.5, 1.8, 28, 100, BLIND)),

    // ======================== 1.16.0: NINE MORE ========================
    // Four Mythic powers (forces out of myth, like Chaos, Chrono, Fate and Gorgon), three Legendary and two Epic. Like
    // every power, none of them shares an ability type with another power of its rarity (Cone and Tornado are new).

    ANANSI("Anansi", MYTHIC, Material.COBWEB, "❋", "caught in a web",
            "The spider who bought every story in the world from the sky god. Anansi wins every fight with a trick: hidden snares, a double that walks on its own, and a web no one can get through.",
            Theme.of(0xF3E3B0, 0x3B2416, 0xFFC93C, Material.COBWEB, Material.WHITE_STAINED_GLASS, "❋✳✱⁂",
                    Sound.ENTITY_SPIDER_AMBIENT, Sound.BLOCK_TRIPWIRE_CLICK_OFF),
            Passive.effects("Web Walker", "Permanent Speed I, and you never take fall damage: a strand of silk always catches you.",
                    Passive.Special.NO_FALL,
                    new Passive.Buff(PotionEffectType.SPEED, 0)),
            ab("Silk Snare", "Spin a snare of silk where you look. It lies hidden for 15 seconds, and when an enemy steps close it snaps shut, rooting everyone nearby and dragging them into the middle.", TRAP, 12, 7, 3.5, 22, 300, ROOT),
            ab("Tale Double", "Vanish and leave a double spun from one of your stories. It walks on ahead and bursts when an enemy reaches it or after 2.5 seconds, leaving everyone around it dizzy.", DECOY, 11, 6, 4, 10, 50, NAUSEA),
            ab("Web of Tales", "Stretch a great web across the battlefield in front of you for 8 seconds. Enemies who touch it are cut, rooted and thrown back, and arrows bounce off it.", WALL, 75, 5, 7, 5, 160, ROOT)),

    THOR("Thor", MYTHIC, Material.HEAVY_CORE, "ᚦ", "hammered into the ground",
            "The thunderer of Asgard. His hammer flies out and always comes back, his leaps split the earth, and his storms rain hammers from the sky.",
            Theme.of(0x7EC8FF, 0x1D2A4D, 0xFFF07A, Material.IRON_BLOCK, Material.LIGHT_BLUE_STAINED_GLASS, "ᚦᚢᚱᛏ",
                    Sound.ITEM_TRIDENT_THUNDER, Sound.ENTITY_LIGHTNING_BOLT_IMPACT),
            Passive.effects("Thunderblood", "Thunder runs in your blood: permanent Strength I and Speed I.", Passive.Special.NONE,
                    new Passive.Buff(PotionEffectType.STRENGTH, 0),
                    new Passive.Buff(PotionEffectType.SPEED, 0)),
            ab("Mjölnir", "Hurl Mjölnir where you look. It smashes through every enemy on its way out, then flies back to your hand and smashes them again, throwing them into the air.", BOOMERANG, 8, 4.5, 2.5, 26, 0, KNOCKUP),
            ab("Thunderfall", "Leap high into the storm and come down where you look with the force of a thunderclap, blinding everyone around you.", LEAP, 11, 6, 5.5, 20, 0, BLIND),
            ab("Hammerfall", "Call a storm of lightning-forged hammers down on the area you look at. For 4 seconds they slam into the ground, and every hammer hits everything near where it lands.", RAIN, 80, 3.5, 7, 30, 80, SLOW)),

    HYDRA("Hydra", MYTHIC, Material.DRAGON_HEAD, "☊", "devoured",
            "The serpent of the swamp with a hundred heads. Cut one off and two grow back: the Hydra spits venom, strikes out of the ground and roars with every head at once.",
            Theme.of(0x1FB8A0, 0x2A0F3D, 0xA8FF60, Material.DARK_PRISMARINE, Material.CYAN_STAINED_GLASS, "☊☋∿≀",
                    Sound.ENTITY_RAVAGER_ROAR, Sound.ENTITY_EVOKER_FANGS_ATTACK),
            Passive.effect("Regrowth", "Cut off one head and two grow back: permanent Regeneration I.", PotionEffectType.REGENERATION, 0),
            ab("Venom Breath", "Every head spits venom at once: a wide cone of poison bursts out in front of you and hits everyone inside it.", CONE, 9, 5, 4, 9, 0, POISON),
            ab("Snapping Heads", "Serpent heads burst out of the ground in three lines in front of you, biting everything in their path and withering it.", ERUPTION, 11, 6, 1.8, 16, 3, WITHER),
            ab("Hundred Heads", "Rear up as every head roars at once: a shockwave tears out around you, hurling everyone away and poisoning them.", NOVA, 80, 10, 10, 0, 0, POISON)),

    QUETZALCOATL("Quetzalcoatl", MYTHIC, Material.EMERALD, "✵", "swept into the sky",
            "The feathered serpent who brings the wind and the morning star. Quetzalcoatl rides the gale, rushes through the air and burns with the light of the sun.",
            Theme.of(0x2FD9A6, 0x0B4A5A, 0xFFD45E, Material.EMERALD_BLOCK, Material.LIME_STAINED_GLASS, "✵✶⟡◈",
                    Sound.ENTITY_PARROT_FLY, Sound.ENTITY_PHANTOM_SWOOP),
            Passive.effects("Feathered", "Permanent Speed II, and like a feather you never take fall damage.",
                    Passive.Special.NO_FALL,
                    new Passive.Buff(PotionEffectType.SPEED, 1)),
            ab("Feathered Gale", "Loose a whirlwind of feathers that races forward along the ground for 3 seconds. It drags in everyone near it and batters them every half second, throwing them into the air.", TORNADO, 10, 1.5, 3, 18, 60, KNOCKUP),
            ab("Serpent Rush", "Become the feathered serpent and rush forward on the wind, striking everyone you pass and blinding them with a storm of feathers.", DASH, 8, 5, 2.5, 12, 0, BLIND),
            ab("Plumes of the Sun", "Wrap yourself in a crown of burning sun-plumes for 6 seconds. They whirl around you and scorch everyone close every half second, setting them alight.", AURA, 80, 2, 5.5, 0, 120, BURN)),

    ANUBIS("Anubis", LEGENDARY, Material.CHISELED_SANDSTONE, "☥", "weighed and found wanting",
            "The jackal who guards the dead and weighs every heart against a feather. Anubis walks between life and death, and the guilty never leave his halls.",
            Theme.of(0xE3B341, 0x14122E, 0x4FE0D2, Material.GOLD_BLOCK, Material.YELLOW_STAINED_GLASS, "☥◬△⚱",
                    Sound.ENTITY_HUSK_AMBIENT, Sound.ENTITY_EVOKER_PREPARE_ATTACK),
            Passive.special("Devourer of Hearts", "Killing an enemy heals you for 2❤.", Passive.Special.HEAL_ON_KILL),
            ab("Ka Double", "Leave your ka, your spirit double, behind and slip away unseen. It walks on and bursts when an enemy reaches it or after 2.5 seconds, blinding everyone around it.", DECOY, 11, 6, 4, 10, 50, BLIND),
            ab("Weighing of the Heart", "Your heart is weighed and found true: snap back to where you were 3 seconds ago with the health you had then, and the spot you leave lashes everyone near it.", REWIND, 16, 5, 3.5, 0, 60, WEAKNESS),
            ab("Sands of the Duat", "Seven rivers of underworld sand burst out of the ground in a wide fan in front of you, withering everything they pass through.", ERUPTION, 75, 7, 2.5, 22, 7, WITHER)),

    SUSANOO("Susanoo", LEGENDARY, Material.DIAMOND_SWORD, "⚔", "cut down by the storm",
            "The wild god of storms and the sea, who slew the eight-headed serpent with a single sword. Susanoo cuts with the wind and calls thunder down from his shrine.",
            Theme.of(0xA9B8FF, 0x1A1F3D, 0xE6F3FF, Material.CALCITE, Material.BLUE_STAINED_GLASS, "嵐雷風刀",
                    Sound.ENTITY_PLAYER_ATTACK_SWEEP, Sound.ITEM_TRIDENT_HIT),
            Passive.effect("Storm-Born", "Permanent Strength I.", PotionEffectType.STRENGTH, 0),
            ab("Storm Cleaver", "Swing the storm sword in a wide arc: a cone of cutting wind slashes everyone in front of you and leaves them weakened.", CONE, 8, 5, 4, 8, 0, WEAKNESS),
            ab("Storm Cyclone", "Raise a cyclone that rolls forward along the ground for 4 seconds. It drags enemies in and batters them every half second, slowing them.", TORNADO, 12, 1.5, 3.5, 18, 80, SLOW),
            ab("Thunder Shrine", "Raise a storm shrine where you look. For 6 seconds it calls lightning down on the three closest enemies every half second.", TOTEM, 75, 3, 11, 26, 120, SLOW)),

    OUROBOROS("Ouroboros", LEGENDARY, Material.ENDER_PEARL, "⊚", "swallowed by the endless serpent",
            "The serpent that swallows its own tail, with no beginning and no end. Ouroboros coils around the battlefield, feeds on its enemies and roars with the voice of the world.",
            Theme.of(0xD9A441, 0x1E3B26, 0x7CFFB0, Material.RAW_GOLD_BLOCK, Material.GREEN_STAINED_GLASS, "⊚∞◎○",
                    Sound.ENTITY_EVOKER_PREPARE_SUMMON, Sound.ENTITY_SHULKER_BULLET_HIT),
            Passive.effect("Endless Coil", "Permanent Resistance I.", PotionEffectType.RESISTANCE, 0),
            ab("Eternal Coil", "Coil around yourself for 4 seconds. The serpent's scales circle you and bite everyone close every half second, and you heal for part of the damage.", AURA, 12, 1.25, 4, 0, 80, LIFESTEAL),
            ab("Coiled Bulwark", "Raise a coiled wall of serpent scales in front of you for 6 seconds. Enemies who touch it are bitten, slowed and thrown back, and arrows bounce off it.", WALL, 13, 4.5, 4.5, 4, 120, SLOW),
            ab("World Serpent's Roar", "The world serpent rises and roars: a colossal shockwave tears out around you, hurling everyone away and weakening them.", NOVA, 75, 10, 11, 0, 0, WEAKNESS)),

    BANSHEE("Banshee", EPIC, Material.SKELETON_SKULL, "⚰", "wailed into the grave",
            "The pale woman who wails before a death. When the Banshee screams the living fall silent, the air turns cold, and someone does not see the morning.",
            Theme.of(0xCDEBFF, 0x1B2433, 0xFFFFFF, Material.BONE_BLOCK, Material.LIGHT_GRAY_STAINED_GLASS, "☾✝⚰†",
                    Sound.ENTITY_GHAST_SCREAM, Sound.ENTITY_GHAST_HURT),
            Passive.effect("Death Omen", "Permanent Night Vision.", PotionEffectType.NIGHT_VISION, 0),
            ab("Death Wail", "Let out a wail of death in front of you. Everyone caught in the cone is hit and their life starts to wither away.", CONE, 9, 5, 3.5, 9, 0, WITHER),
            ab("Mourning Veil", "Wrap yourself in a veil of grieving spirits for 4 seconds. They circle you and strike everyone close every half second, plunging them into darkness.", AURA, 13, 1.25, 4, 0, 80, DARKNESS),
            ab("Lament", "Your lament leaps from soul to soul: a bolt of grief strikes the enemy in your sights and jumps between up to six enemies, slowing every one of them.", CHAIN, 65, 6, 9, 28, 6, SLOW)),

    KITSUNE("Kitsune", EPIC, Material.SOUL_TORCH, "❁", "bewitched",
            "The fox spirit with nine tails, older than the shrines that honour it. Kitsune burns with foxfire, whirls its tails into the wind and sets the shrine fires ablaze.",
            Theme.of(0xFF8C42, 0x5A1010, 0xFFF0D1, Material.ORANGE_CONCRETE, Material.ORANGE_STAINED_GLASS, "❁狐火✿",
                    Sound.ENTITY_FOX_SCREECH, Sound.ENTITY_FOX_BITE),
            Passive.effects("Nine Tails", "Permanent Speed I and Luck I.", Passive.Special.NONE,
                    new Passive.Buff(PotionEffectType.SPEED, 0),
                    new Passive.Buff(PotionEffectType.LUCK, 0)),
            ab("Foxfire Ray", "Pour a stream of foxfire out of your hands for 2 seconds. It follows your aim and dazzles everything it touches.", RAY, 9, 1.2, 1.6, 26, 40, BLIND),
            ab("Nine-Tail Whirl", "Sweep your nine tails into a whirlwind that spins forward for 3 seconds, dragging enemies in, battering them every half second and leaving them dizzy.", TORNADO, 11, 1.5, 3, 14, 60, NAUSEA),
            ab("Shrine Fires", "Five lines of sacred shrine fire erupt from the ground in a wide fan in front of you, setting everything they touch alight.", ERUPTION, 65, 7, 2.5, 20, 5, BURN));

    private final String displayName;
    private final Rarity rarity;
    private final Material icon;
    private final String glyph;
    private final String verb;
    private final String lore;
    private final Theme theme;
    private final Passive passive;
    private final AbilitySpec[] abilities;

    Power(String displayName, Rarity rarity, Material icon, String glyph, String verb, String lore,
          Theme theme, Passive passive, AbilitySpec... abilities) {
        this.displayName = displayName;
        this.rarity = rarity;
        this.icon = icon;
        this.glyph = glyph;
        this.verb = verb;
        this.lore = lore;
        this.theme = theme;
        this.passive = passive;
        this.abilities = abilities.clone();
    }

    public String displayName() { return displayName; }
    public Rarity rarity() { return rarity; }
    public Material icon() { return icon; }
    public String glyph() { return glyph; }
    public String verb() { return verb; }
    public String lore() { return lore; }
    public Theme theme() { return theme; }
    public Passive passive() { return passive; }

    /** The ability as written in the code. Use PowerManager.spec(...) for the version with config changes. */
    public AbilitySpec ability(int slot) {
        return abilities[Math.max(1, Math.min(abilities.length, slot)) - 1];
    }

    /** 3 for most powers, 5 for the VOIDBORN powers. The last one is always the ultimate. */
    public int abilityCount() {
        return abilities.length;
    }

    public boolean isUltimate(int slot) {
        return slot == abilities.length;
    }

    /**
     * The keys everybody starts with (each player can pick their own in /power -> Controls, see PowerManager.combos).
     * controls.layout: shift (the default since 1.17.1). F on its own swaps items between your hands like normal. Hold
     * Shift and tap F once, twice or three times for abilities 1 to 3. Voidborn powers: triple-tap F (without Shift) for
     * ability 4 and double-tap F for the ultimate; a single tap still swaps hands, the second tap swaps them back.
     */
    private static final Combo[] SHIFT_3 = {Combo.SHIFT_F, Combo.SHIFT_F2, Combo.SHIFT_F3};
    private static final Combo[] SHIFT_5 = {Combo.SHIFT_F, Combo.SHIFT_F2, Combo.SHIFT_F3, Combo.F3, Combo.F2};
    /** controls.layout: classic. F alone casts too, so it never swaps hands: F, Shift+F, Shift+F F. */
    private static final Combo[] CLASSIC_3 = {Combo.F, Combo.SHIFT_F, Combo.SHIFT_F2};
    /** Classic Voidborn powers: F, Shift+F, Shift+F F F, Shift+F F, and F F for the ultimate. */
    private static final Combo[] CLASSIC_5 = {Combo.F, Combo.SHIFT_F, Combo.SHIFT_F3, Combo.SHIFT_F2, Combo.F2};

    /** True = the shift controls, false = the classic ones. Set from controls.layout whenever config.yml is loaded. */
    private static volatile boolean shiftLayout = true;

    public static void useShiftLayout(boolean shift) {
        shiftLayout = shift;
    }

    /** True if the server's keys are the shift controls (F on its own swaps hands like normal). */
    public static boolean shiftLayout() {
        return shiftLayout;
    }

    /** The keys a player starts with for a power with this many abilities (3 or 5), from controls.layout. */
    public static Combo[] defaultCombos(int abilityCount) {
        if (abilityCount >= 5) return (shiftLayout ? SHIFT_5 : CLASSIC_5).clone();
        return (shiftLayout ? SHIFT_3 : CLASSIC_3).clone();
    }

    public boolean hasArchetype(Archetype type) {
        for (AbilitySpec a : abilities) if (a.type() == type) return true;
        return false;
    }

    public String id() { return name().toLowerCase(); }

    public Component title() {
        return Component.text(glyph + " " + displayName, theme.text())
                .decoration(TextDecoration.BOLD, true)
                .decoration(TextDecoration.ITALIC, false);
    }

    public static Power fromId(String id) {
        if (id == null) return null;
        for (Power p : values()) {
            if (p.name().equalsIgnoreCase(id) || p.displayName.equalsIgnoreCase(id)) return p;
        }
        return null;
    }
}
