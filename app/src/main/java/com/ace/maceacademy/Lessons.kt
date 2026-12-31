package com.ace.maceacademy

private fun p(text: String) = Block.P(text)
private fun h(text: String) = Block.H(text)
private fun b(title: String, vararg items: String) = Block.B(title, items.toList())
private fun key(text: String) = Block.Key(text)
private fun t(headers: List<String>, vararg rows: List<String>) = Block.T(headers, rows.toList())
private fun demo(kind: String) = Block.Demo(kind)
private fun ls(id: Int, chapter: Int, title: String, tagline: String, xp: Int, blocks: List<Block>, check: Check) = Lesson(id, chapter, title, tagline, xp, blocks, check)

object Lessons {
    val all: List<Lesson> = listOf(
        ls(1, 0, "How to Get a Mace", "Trial Chambers, Breezes, Ominous Vaults, Heavy Core. The full acquisition path.", 60, listOf(
            p("The mace is a Java 1.21 weapon crafted from a Heavy Core and a Breeze Rod. Both come from Trial Chambers, so lesson one is the whole run from finding the chamber to holding the finished mace."),
            demo("acquisition"),
            h("The route, in order"),
            b("Steps",
                "Find a Trial Chamber: an underground copper and tuff dungeon. A Trial Explorer Map from a Journeyman Cartographer villager marks the nearest one.",
                "Kill Breezes for Breeze Rods: Breezes spawn from trial spawners in the chamber. Each drops 1-2 Breeze Rods (2-4 with Looting I). One rod is the handle; spare rods make wind charges and repairs.",
                "Get an Ominous Bottle: dropped by pillager raid captains (banner carriers in patrols and outposts) or found in Trial Chamber vaults.",
                "Drink it, then walk near a trial spawner: Bad Omen becomes Trial Omen and nearby trial spawners turn into Ominous Trial Spawners. They glow blue, spawn geared mobs and drop potions and projectiles on you.",
                "Clear an Ominous Trial Spawner: each cleared one has about a 30% chance to eject an Ominous Trial Key.",
                "Open an Ominous Vault with the key: the Heavy Core is a 7.5% roll per opening. Vaults are per-player, so in a group everyone can roll the same vault with their own key.",
                "Craft the mace: place the Heavy Core directly above the Breeze Rod in the crafting grid (the recipe is shapeless and fits a 2x2 grid). One mace.")
            , h("What to expect"),
            t(listOf("Item", "Source", "Odds"),
                listOf("Breeze Rod", "Breeze kill", "1-2 per Breeze"),
                listOf("Ominous Trial Key", "Cleared Ominous Trial Spawner", "about 30%"),
                listOf("Heavy Core", "Ominous Vault", "7.5%"),
                listOf("Wind Burst I book", "Ominous Vault", "rare, only source")),
            key("Heavy Cores and Wind Burst books only come from Ominous Vaults. Normal vaults never drop a Heavy Core.")
        ), Check("Where can a Heavy Core drop?", listOf("Normal vaults in Trial Chambers", "Ominous Vaults in Trial Chambers, 7.5% per opening", "Breeze kills", "Crafting a Heavy Core from iron blocks"), 1, "Heavy Cores are only in Ominous Vaults, at a 7.5% chance per opening. Breezes drop the Breeze Rod, not the core.")),

        ls(2, 0, "Meet the Mace", "The stats that decide every fight: damage, speed, reach, durability.", 40, listOf(
            p("Strip away the smash attack and the mace is still a heavy weapon: 6 damage (3 hearts) on a normal hit, 3 block reach, and the slowest swing in Java at 0.6 attack speed, one full swing every 1.667 seconds."),
            demo("mace"),
            t(listOf("Stat", "Mace value"), listOf("Normal attack damage", "6 HP (3 hearts)"), listOf("Attack speed", "0.6 = 1.667 s between full swings"), listOf("Reach", "3 blocks"), listOf("Durability", "500"), listOf("Enchantability", "15"), listOf("Rarity", "Epic")),
            p("A normal hit is 6 HP, a crit normal hit is 9 HP, so swinging it on the ground loses to a wooden sword's damage per second (3.6 DPS against 6.4). The mace is not a sword. Its value is the smash attack: extra damage per block fallen."),
            p("Small bonus: a mace instantly destroys boats and minecarts it hits without using durability. Everything else costs 1 durability per hit, smash or not."),
            key("Do not trade hits on the ground with a mace. Every point of mace damage comes from height.")
        ), Check("What is the mace's attack speed in Java Edition?", listOf("1.6 (one swing every 0.6 s)", "0.6 (one swing every 1.667 s)", "2.0 (one swing every 0.5 s)", "4.0 (one swing every 0.25 s)"), 1, "0.6 attack speed means 1 / 0.6 = 1.667 seconds per full swing, the slowest in the game.")),

        ls(3, 0, "The Smash Attack", "Fall more than 1.5 blocks and the hit becomes a smash. Here is the exact damage math.", 50, listOf(
            p("Hit an entity while falling more than 1.5 blocks and the mace performs a smash attack. You must not be standing on the ground, and in Java you must not be in elytra flight or under the Slow Falling effect."),
            demo("smash"),
            h("The formula"),
            b("Smash bonus by blocks fallen", "Blocks 1-3: +4 damage per block", "Blocks 4-8: +2 damage per block", "Blocks 9 and beyond: +1 damage per block", "Base 6 damage is always added. 2 blocks fallen = 14 damage. 8 blocks = 28. 100 blocks = 120."),
            t(listOf("Fall", "Smash damage", "Crit smash"), listOf("2 blocks", "14", "21"), listOf("3 blocks", "18", "27"), listOf("5 blocks", "22", "33"), listOf("8 blocks", "28", "42"), listOf("10 blocks", "30", "45"), listOf("20 blocks", "40", "60"), listOf("100 blocks", "120", "180")),
            p("A smash triggers regardless of your attack cooldown progress: even if the swing is not recharged, the full smash bonus applies. Wait for the cooldown only for the base damage and the crit."),
            p("Every entity within 2.5 blocks of the hit is knocked back, like a wind charge hit. It does not push you. The knockback is stronger after a fall of more than 5 blocks."),
            key("Smash bonus is uncapped. The only limits are height, your health on a miss, and 3 block reach.")
        ), Check("How much damage is an unenchanted smash from exactly 8 blocks fallen?", listOf("22", "24", "28", "34"), 2, "6 base + (3 x 4) + (5 x 2) = 6 + 12 + 10 = 28.")),

        ls(4, 0, "Fall Damage and the Smash Save", "Holding a mace does not stop fall damage. Landing the smash does.", 50, listOf(
            p("This is the biggest mace myth: the mace does not make you immune to fall damage just for holding it. Jump off a cliff holding a mace, hit nothing, and you take full fall damage."),
            p("What saves you is a landed smash attack. When a smash connects, it resets your fall height to where the hit happened and cancels all fall damage built up before it. If you keep falling after the smash, you start building fall height again."),
            demo("fall"),
            b("The rules", "Land a smash: no fall damage from everything above the hit.", "Miss completely: full fall damage. Fall damage is 1 HP per block after the first 3 free blocks.", "Hit while falling: the smash resets your vertical momentum and your fall height.", "Slow Falling active: smash attacks cannot activate, so there is no save.", "Damage taken mid-fall does not reset your fall height."),
            h("The Wind Burst twist"),
            p("With Wind Burst, the smash still cancels the fall you already took, but the burst throws you back up. If you then fall back down past the point where you smashed, fall damage counts from the top of the burst. Wind Burst does not grant fall immunity: land another smash, or plan your landing."),
            key("Never jump without a target in reach. The mace saves you only when the hit lands.")
        ), Check("You jump off a 40 block tower holding a mace and hit nothing on the way down. What happens?", listOf("No damage, holding a mace negates fall damage", "You take fall damage from the full fall", "You take damage only below 30 blocks", "You bounce"), 1, "Holding a mace does not grant fall immunity. Only a landed smash cancels the fall damage.")),

        ls(5, 0, "Cooldown, Reach and Crits", "When to swing, where to swing, and how to make it a critical.", 50, listOf(
            p("The mace has a 1.667 second cooldown. Attack damage scales with how full the cooldown bar is when you hit. A crit needs the cooldown at 84.8% or more, about 1.41 seconds after the last swing."),
            p("A smash attack is special: its falling bonus triggers even at low cooldown. But the base 6 damage and the x1.5 crit still obey the cooldown bar."),
            b("Critical hit rules in Java", "You must be falling (fall distance above zero, not on the ground).", "Cooldown must be 84.8% or higher.", "You must NOT be sprinting. Sprinting replaces the crit with a sprint knockback attack.", "Not climbing, not in water, not blind, not riding."),
            key("Let go of sprint before you hit. A sprinting smash is not a critical smash."),
            p("Reach is 3 blocks for a player attack. The smash knockback hits everything within 2.5 blocks of the target. The ideal hit is at the bottom of your fall, inside 3 blocks, with the cooldown bar at least 84.8% full and sprint released.")
        ), Check("Which of these cancels your critical hit?", listOf("Falling", "A full cooldown bar", "Holding sprint on impact", "Being in the air"), 2, "Sprinting on impact forces a sprint knockback attack instead of a critical hit.")),

        ls(6, 0, "The Full Kit", "Everything a mace fighter carries, and what each item is for.", 45, listOf(
            p("A mace alone is a one-trick fight. A real mace kit covers launch, attack, shield break and landing."),
            b("Core kit", "Mace: the win condition. Keep it in slot 1.", "Wind Charges: 1 Breeze Rod crafts 4. Launch yourself, reset a fall, or blast someone off a ledge.", "Elytra + Firework Rockets: the longest launch in the game. Dive to build fall distance, cut the elytra before impact.", "Riptide Trident: in rain or water, a second launcher that also damages on collision.", "Axe: a hit on a raised shield disables it for 5 seconds. That is the shield stun.", "Shield: blocks melee attacks from the front. Raise it facing the attacker.", "Ender Pearls, Cobweb, Water Bucket, Boat: rotation and landing safeties."),
            p("Armor matters too: full netherite with Protection IV is the target that Breach and Density are measured against. Carry food and golden apples if your server allows them."),
            key("One Breeze Rod = 4 Wind Charges. A stack of 16 charges is 4 rods.")
        ), Check("How many Wind Charges does one Breeze Rod craft in Java?", listOf("1", "2", "4", "8"), 2, "One Breeze Rod crafts 4 Wind Charges.")),

        ls(7, 1, "Density", "Raw damage. +0.5 per level for every block you fall.", 45, listOf(
            p("Density goes up to level V and adds 0.5 damage per level for every block fallen on a smash attack. At Density V that is +2.5 damage per block, on top of the normal 4/2/1 bonus. It only boosts smash attacks."),
            demo("density"),
            t(listOf("Fall", "No enchant", "Density V"), listOf("3 blocks", "18", "25.5"), listOf("8 blocks", "28", "48"), listOf("10 blocks", "30", "55"), listOf("20 blocks", "40", "90")),
            p("Density is incompatible with Breach, Smite and Bane of Arthropods. Against unarmored players, mobs, or any target where you plan a huge fall, Density is the highest raw damage in the game. Against full netherite, Breach usually wins the race to a kill."),
            p("Density can be rolled at an enchanting table and on books, so it is much easier to get than Wind Burst."),
            key("Density V on a 10 block crit smash: 55 x 1.5 = 82.5 damage before armor.")
        ), Check("What does Density do?", listOf("Reduces armor effectiveness", "Adds 0.5 damage per level for each block fallen on a smash", "Launches you up after a smash", "Increases attack speed"), 1, "Density adds 0.5 damage per level per block fallen, smash attacks only.")),

        ls(8, 1, "Breach", "Armor is a suggestion. 15 percentage points per level.", 45, listOf(
            p("Breach has four levels and reduces the effectiveness of the target's armor by 15 percentage points per level. Breach IV takes 60 percentage points off the armor's damage reduction. It works on normal hits and smash hits, and is incompatible with Density, Smite and Bane of Arthropods."),
            p("Against full netherite over Protection IV, to kill a full health player with a critical smash: about 30 blocks fallen with an unenchanted mace, about 19 blocks with Breach IV, and about 10 blocks with Density V. Breach also gives a mace the highest damage per hit against diamond and netherite targets on the ground."),
            p("Breach does nothing against unarmored targets. If your opponents run full Prot IV netherite, Breach turns a 3 block fall into real damage instead of a scratch."),
            key("Breach IV + Strength II crit smash kills a Prot IV netherite player from about 13 blocks.")
        ), Check("Which enchant beats full netherite armor?", listOf("Density", "Breach", "Sharpness", "Knockback"), 1, "Breach reduces armor effectiveness by 15 percentage points per level; Breach IV takes 60 points off.")),

        ls(9, 1, "Wind Burst", "The chain enchantment. Smash, launch, smash again.", 50, listOf(
            p("Wind Burst is a mace-only enchantment found only as Wind Burst I books in Ominous Vaults. Combine two books in an anvil for level II, then III. It cannot be rolled at an enchanting table."),
            p("On a successful smash attack it throws you upward: 8 blocks per level (8, 16, 24) and knocks nearby entities back. It can be combined with Density or Breach. The catch is that the burst does not negate fall damage: your smash cancels the fall you already took, then the burst sends you up and falling back down builds fall damage from the burst's top."),
            demo("burst"),
            b("Using it", "Smash a target, ride the burst up, fall back down and smash again before touching the ground.", "The chain turns one launch into several full smashes as long as targets keep existing in range.", "If you miss the follow-up, you take the fall from the top of the burst. Do not chain over a long drop with no target.", "Wind Burst is compatible with Density and Breach."),
            key("Wind Burst launches you 8 blocks per level. It does not make you immune to the fall back down.")
        ), Check("Where do Wind Burst enchanted books come from?", listOf("Enchanting table", "Fishing", "Ominous Vaults only", "Villager trades"), 2, "Wind Burst is only found in Ominous Vaults as level I books; combine them in an anvil for higher levels.")),

        ls(10, 1, "Enchanting, Repairs & Durability", "Keeping your mace alive and knowing what it can and cannot hold.", 40, listOf(
            p("The mace has 500 durability in Java and loses 1 per hit, smash or normal. A hit on a boat or minecart destroys it for free. It has 15 enchantability."),
            b("Enchantments the mace can take", "Density V, Breach IV: smash damage and armor shred. Mutually exclusive with each other, and with Smite and Bane.", "Wind Burst III: anvil-only, from Ominous Vaults.", "Smite V, Bane of Arthropods V, Fire Aspect II: situation filler.", "Unbreaking III, Mending, Curse of Vanishing: durability and upkeep.", "Sharpness, Knockback, Looting and Sweeping Edge do NOT work on the mace."),
            h("Repairing"),
            b("Repair routes", "Anvil + Breeze Rod: each rod restores 25% of the mace's durability and keeps all enchantments.", "Anvil + second mace: adds the two durabilities together plus 5%.", "Mending: repairs the mace as you collect XP orbs."),
            key("Breeze Rods are both the repair item and the Wind Charge material. A Wind Burst mace eats rods.")
        ), Check("What does one Breeze Rod restore when repairing a mace in an anvil?", listOf("10% durability", "25% durability", "50% durability", "Nothing"), 1, "Each Breeze Rod restores 25% of the mace's durability in an anvil and keeps the enchantments.")),

        ls(11, 1, "Wind Charges in Depth", "The launcher, the reset and the blast that sets up every smash.", 50, listOf(
            p("Wind Charges are crafted 4 at a time from one Breeze Rod. Throwing one has a 0.5 second cooldown (10 ticks). A player-thrown wind charge bursts in a 2.4 block sphere, knocks entities back, deals 1 damage on a direct hit, and does not hurt the thrower."),
            demo("windcharge"),
            b("Uses in a mace fight", "Self-launch: look at your feet and throw straight down. In Java 1.21+ the burst launches you about 6 blocks up. Hold the mace, fall and smash.", "Fall reset: the burst negates fall damage only down to the Y level where the burst happened. Falling below that starts hurting again.", "Knockback: blast a player off high ground, out of a shield pocket, or into a corner.", "Counters: a wind charge at your own feet cancels a dive and moves you out of the attacker's 3 block reach.", "Wind charges are deflectable by melee hits and projectiles, and Blast Protection reduces the knockback you take."),
            key("Aim straight down at your feet for the full ~6 block self-launch.")
        ), Check("What happens when you throw a wind charge straight down at your feet in Java 1.21+?", listOf("Nothing", "It launches you about 6 blocks upward", "It launches you about 2 blocks upward", "It damages you for 4 HP"), 1, "In Java 1.21+, a wind charge aimed straight down launches the player about 6 blocks up.")),

        ls(12, 1, "Elytra and Fireworks", "The highest launch in the game, and the Java rule everyone forgets.", 50, listOf(
            p("Elytra plus firework rockets gives you the most altitude and the longest dive in Java. Diving with elytra builds fall distance for smash calculations. But in Java Edition, being in elytra flight prevents a smash attack from activating. You must leave gliding before the hit: toggle elytra off or swap it out just before impact."),
            demo("elytra"),
            b("The dive bomb flow", "Fire a rocket to climb above the target (15-25 blocks is plenty).", "Dive at them; the descent counts as blocks fallen.", "Cut elytra flight a moment before reach: in Java the smash cannot trigger while gliding.", "Swing as late as possible inside 3 blocks, not sprinting, with a full cooldown.", "A landed smash cancels the whole fall. A miss is a full fall damage landing."),
            p("Firework flight duration 1 is the cheapest boost; 3 lasts longest. If you are diving and might miss, keep a water bucket or cobweb ready, or a wind charge to reset."),
            key("Java rule: elytra flight blocks smash attacks. Exit the glide before impact.")
        ), Check("In Java Edition, what must you do before a smash lands from an elytra dive?", listOf("Nothing, gliding smashes work", "Leave elytra flight before the hit", "Throw a wind charge first", "Be sprinting"), 1, "Being in elytra flight prevents smash attacks from activating in Java; descending glide counts as fall distance, but you have to exit it before hitting.")),

        ls(13, 1, "Riptide, Cobwebs, Water, Boats and Pearls", "Every other way up, and every way to land alive.", 45, listOf(
            b("Launchers and damage", "Riptide Trident: throw it while standing in water or while exposed to rain. It launches you with the trident. Throwing it straight up gets the most height. Colliding with a player or mob deals trident damage, can crit if you are falling, and bypasses shields.", "Elytra + Fireworks: biggest altitude, needs the glide-off rule from lesson 12.", "Wind Charges: cheapest, repeatable, 0.5 s cooldown, aim straight down for about 6 blocks."),
            b("Landing safely", "Water: any water block you touch before the ground negates fall damage, even one block deep.", "Cobweb: negates fall damage, slows you, and falling into it still counts as falling for critical hits.", "Boat: riding or landing in a boat negates fall damage for everyone inside.", "Powder snow: also negates fall damage.", "Ender Pearl: teleports you, costs 5 HP on landing, and is a rotation tool. It does not save you from fall damage."),
            demo("mobility"),
            key("Water bucket + wind charge turns any missed dive into a reset instead of a death.")
        ), Check("Which of these cancels fall damage in Java?", listOf("Landing in water", "Landing on stone with a shield raised", "Throwing an ender pearl onto the ground from high up", "Sprinting into the ground"), 0, "Water, cobwebs, powder snow and boats negate fall damage. Shields do nothing against fall damage.")),

        ls(14, 2, "Critical Smash Mastery", "Stack the crit multiplier on top of the smash bonus.", 55, listOf(
            p("A critical hit in Java multiplies the whole melee hit by 1.5, including the mace's base damage and its smash bonus (and Density). Most real smash attacks are crits because you are falling when you hit. The two things that cancel it are a low cooldown bar and sprinting."),
            t(listOf("Hit", "Normal", "Crit"), listOf("8 block smash", "28", "42"), listOf("10 block smash, Density V", "55", "82.5")),
            b("Checklist before every smash", "Cooldown bar at 84.8% or more (about 1.41 s since your last swing).", "Not sprinting on impact.", "Falling, not on the ground, not in elytra, not under Slow Falling.", "Falling more than 1.5 blocks so the smash activates.", "Target inside 3 blocks at the moment of the hit."),
            key("Cooldown at 84.8% is about 1.41 seconds after your previous swing. Count it out.")
        ), Check("An 8 block smash crits. How much damage is that before armor?", listOf("28", "35", "42", "56"), 2, "8 block smash is 28; crit multiplies by 1.5 = 42.")),

        ls(15, 2, "Shields and the Crushing Blow", "Why your smash did zero damage, and how the axe fixes it.", 55, listOf(
            p("A raised shield blocks melee attacks from the front, including mace hits and smash damage, once it has been raised for 5 ticks (0.25 seconds). It also blocks the effects attached to the hit. It does nothing against fall damage. One detail: the smash attack's area knockback still shoves players standing near the hit, shield or not."),
            p("The answer is the axe. Hitting a raised shield with an axe is a crushing blow: it disables all of the target's shields for 5 seconds and deals no damage itself. During that window their shield is down and your mace smash lands clean. A shield cannot be disabled during its first 0.25 seconds of raising, so it must already be up."),
            demo("shield"),
            b("Shield fight flow", "Pressure them until they raise the shield.", "Axe the shield: 5 seconds of no shield for them.", "Smash inside the 5 seconds. Wind charge to close, then smash.", "If they shield again after 5 seconds, axe again. Do not waste a mace swing into a raised shield.", "You can also hit from behind or the side; a shield only covers the front."),
            key("Axe hit on a raised shield = 5 second shield lock, no damage. Then smash.")
        ), Check("How long does an axe disable a shield in Java?", listOf("1 second", "3 seconds", "5 seconds", "10 seconds"), 2, "A crushing blow from an axe disables all the target's shields for 5 seconds.")),

        ls(16, 2, "Timing, Spacing and Punishing", "Hit at the bottom, miss their reach, punish the cooldown.", 50, listOf(
            p("Most smash damage is decided before the swing: where you are in the fall and where they are standing. Your reach is 3 blocks, and the smash knockback reaches 2.5 blocks around the target. Swing at the bottom of the fall, as late as you can while still inside 3 blocks."),
            b("Spacing rules", "Stay just outside 3 blocks while they are falling at you.", "Never stand directly under a player who just launched.", "After a missed smash they are on the ground, in a 1.667 s swing cooldown, and maybe hurt. That is your free hit.", "If you take a smash and live, get out of the 2.5 block knockback zone.", "Watch your own cooldown bar. A smash bonus applies even at low charge, but the base and crit do not."),
            key("Never stand under a falling mace. Step off the line while they fall, step back in after they land.")
        ), Check("A player misses their smash and lands next to you. What is their biggest weakness?", listOf("They are invincible for a second", "They are in a 1.667 s swing cooldown and just took the fall", "They cannot use wind charges", "They are invisible"), 1, "A missed smash leaves them on the ground inside the mace's 1.667 s cooldown; that is the punish window.")),

        ls(17, 3, "Reading the Opponent", "Mind games: bait the shield, count the charges, own the height.", 55, listOf(
            p("At the top level mace PvP is a resource game. Everyone has the same three ways up: wind charges, elytra rockets and riptide when it rains. Whoever knows what the other has left controls the height, and whoever controls the height controls the fight."),
            b("What to track", "Their wind charges: every throw is one item and a 0.5 s cooldown. A player who has been launching for a minute is running out.", "Their pearls and rockets: pearls rotate, rockets launch. If both are gone and it is not raining, they have to walk into your smash.", "Their axe: the moment they swing an axe at a raised shield, the shield is gone for 5 seconds.", "Their cooldown: a mace swing locks them for 1.667 s. If they just missed a swing, jump.", "Your own height: being above someone is worth more than a single hit."),
            b("Baits", "Fake a launch: throw a wind charge at your feet and land somewhere unexpected, so they raise their shield at the wrong moment.", "Hold your shield down until they commit to the axe swing, then step out of its range and punish the whiffed axe.", "Throw a wind charge to pop them into the air, then launch yourself so they are the one falling into you.", "When they are above you, step under cover or toward water."),
            key("Count their wind charges and rockets in your head. When they are empty, the sky is yours.")
        ), Check("Why should you hold your shield down instead of raising it early?", listOf("Raising a shield slows you", "An early raised shield gives them a free 5 second axe stun", "Shields block fall damage", "It hides your hotbar"), 1, "An axe on a raised shield disables it for 5 seconds. Raise it late, or bait the axe first.")),

        ls(18, 3, "Defending Against the Smash", "Dodge, shield, launch, pearl, or run.", 55, listOf(
            p("When someone launches above you and starts falling, you have about 1-2 seconds to make them miss. The smash only hurts if they hit you or you are inside their reach and knockback. Make the hit impossible and they are the one eating fall damage and a cooldown."),
            b("Answers to a falling attacker", "Move sideways: step off the line so they land where you used to be. Their reach is 3 blocks.", "Shield: face them and raise it before impact. It blocks the melee hit completely. Watch for the axe stun first.", "Wind charge yourself: throw one at your feet to launch up or cancel their angle.", "Ender pearl: teleport out of the landing zone, ideally to high ground.", "Run: if you are low, out of wind charges, or they have Wind Burst chaining, disengage and reset behind cover or water."),
            p("A shield has a 0.25 s raise delay, so raise it as soon as you see the launch. If you are the one falling and miss, place water or a cobweb, or use a wind charge before you reach the ground."),
            key("Your best defence is not standing where they are falling.")
        ), Check("What is the most reliable answer to a player falling at you with a mace?", listOf("Stand still and trade", "Step sideways out of their 3 block reach", "Jump straight up into them", "Raise your shield after they hit"), 1, "Moving off the line makes the smash miss completely. They get the fall damage and the cooldown.")),

        ls(19, 3, "Building Your Gameplan", "Three lines that win fights, and how to drill them.", 60, listOf(
            p("A mace fight is played in combos: a launch, a setup, a hit. Three lines cover most situations. Pick one before the fight and drill it until the order is automatic."),
            b("Line 1: Wind Charge Opener", "Throw a wind charge straight down at your feet.", "Hold the mace, fall onto the target, hit at the bottom with a full cooldown and no sprint.", "Works from anywhere with no cooldown wait longer than the 0.5 s charge cooldown. This is the bread and butter."),
            b("Line 2: Shield Break", "Pressure the shield.", "Axe the raised shield: 5 second lock.", "Wind charge in and smash. If they do not shield, skip the axe and smash directly."),
            b("Line 3: Wind Burst Chain", "Land an ordinary smash on a target.", "Ride the Wind Burst up.", "Fall and smash again before landing."),
            key("A combo is a memorised order. When you no longer think about the steps, you have time to read the opponent.")
        ), Check("In the Shield Break line, what comes immediately after the axe hits the raised shield?", listOf("Back off and reset", "Wind charge in and smash within the 5 second window", "Raise your own shield", "Switch to a bow"), 1, "The axe locks the shield for 5 seconds, so the smash comes right after, inside that window.")),

        ls(20, 3, "The Final Skill: Ely Stun Slam Dive Bomb", "Axe stun. Rocket up. Dive. Cut elytra. Smash. The finisher.", 100, listOf(
            p("This is the top of the mace ladder: a full-height elytra dive timed into a shield stun. Every piece in the course is used: axe stun, fireworks, elytra dive distance, the Java glide-off rule, critical timing and the smash save."),
            demo("elytra"),
            h("The sequence"),
            b("Step by step", "1. Stun: pressure their shield. The moment it is raised, axe it. That is a crushing blow: all their shields are disabled for 5 seconds.", "2. Launch: fire a firework rocket with elytra on and climb above them. 15-25 blocks is enough; more height is more damage but takes longer than the 5 second window.", "3. Dive: glide down toward them. Descending with elytra counts as blocks fallen for the smash calculation.", "4. Cut: in Java, elytra flight prevents smash attacks. Leave gliding before impact (toggle elytra off or swap it).", "5. Smash: swing at the bottom of the fall, inside 3 blocks, not sprinting, cooldown at 84.8% or more. Landed: no fall damage for you, and the full crit smash goes in.", "6. Follow-up: if Wind Burst is on the mace, ride the burst and smash again. If they survived and their shield is back, break off and reset with a wind charge."),
            b("Failure cases", "Shield back up: the stun lasts 5 seconds and a rocket climb plus dive eats 3-4 of them. Climb before you axe, or axe at the apex of your climb.", "Missed smash: you are falling at the ground with the elytra off. Water bucket, cobweb, or wind charge to reset.", "Slow Falling: it blocks the smash entirely.", "Elytra breaks mid-dive: cut and swing, or a wind charge to survive."),
            b("Drills", "Timing Trainer at Netherite and Wemmbu difficulty until you land 3 perfect reps in a row.", "Combo Trainer: Ely Stun Slam Dive Bomb three times with no wrong steps.", "Scenario Trainer and Counter Trainer until the answers are instant.", "Then take it to the server: MaceSMP, or the Mace Arena bots on hard."),
            key("Axe stun, climb, dive, CUT ELYTRA, crit smash. The cut is the part that makes it legal in Java.")
        ), Check("What is the Java-specific step that makes the Ely Stun Slam Dive Bomb land?", listOf("Sprinting into the target", "Leaving elytra flight before impact", "Throwing a wind charge at the target", "Holding Slow Falling"), 1, "In Java, being in elytra flight prevents smash attacks from activating, so you must stop gliding before the hit."))
    )

    fun byId(id: Int): Lesson = all.first { it.id == id }
    fun nextUnfinished(done: Set<Int>): Lesson = all.firstOrNull { it.id !in done } ?: all.last()
    fun countInChapter(chapter: Int): Int = all.count { it.chapter == chapter }
    fun doneInChapter(chapter: Int, done: Set<Int>): Int = all.count { it.chapter == chapter && it.id in done }
}
