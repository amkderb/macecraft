package com.ace.maceacademy

object CombosData {
    val all: List<Combo> = listOf(
        Combo(
            "wind_opener", "Wind Charge Opener",
            "The bread and butter: launch straight up, fall, smash.",
            listOf("Wind charge at your feet", "Hold the mace", "Fall on the target", "Crit smash at the bottom"),
            "Aim straight down for about 6 blocks up. Let go of sprint before the hit."
        ),
        Combo(
            "double_charge", "Double Charge",
            "Two charges for extra height and a longer fall.",
            listOf("Wind charge at your feet", "Second wind charge at the top", "Fall on the target", "Crit smash at the bottom"),
            "Wait out the 0.5 second charge cooldown between throws. Do not drift out of 3 block reach."
        ),
        Combo(
            "shield_break", "Shield Break",
            "Axe the raised shield, then smash inside the 5 second window.",
            listOf("Pressure the shield", "Axe the raised shield", "Wind charge in", "Crit smash inside 5 seconds"),
            "The axe does no damage. Its only job is the 5 second shield lock."
        ),
        Combo(
            "wind_burst_chain", "Wind Burst Chain",
            "Smash, ride the burst, smash again.",
            listOf("Wind charge up", "Crit smash the target", "Ride the Wind Burst up", "Fall and smash again"),
            "Wind Burst launches 8 blocks per level. It does not save you from the fall back down."
        ),
        Combo(
            "skyfall", "Skyfall",
            "Get popped up, bounce, then come down twice.",
            listOf("Wind charge up", "Wind Burst smash", "Ride the burst", "Second crit smash"),
            "Keep the target under you and let go of sprint while falling."
        ),
        Combo(
            "elytra_drop", "Elytra Drop",
            "Rocket up, dive, cut elytra, smash.",
            listOf("Firework rocket + elytra up", "Dive at the target", "Exit elytra flight", "Crit smash at the bottom"),
            "In Java, elytra flight blocks the smash. Cut the glide before impact."
        ),
        Combo(
            "riptide_opener", "Riptide Opener",
            "Launch with a riptide trident in rain or water.",
            listOf("Stand in water or rain", "Throw the riptide trident up", "Fall on the target", "Crit smash at the bottom"),
            "Riptide works in water or while exposed to rain. Colliding with a target also deals trident damage through shields."
        ),
        Combo(
            "cobweb_clutch", "Cobweb Clutch",
            "Missed the dive? Cobweb, reset, go again.",
            listOf("Place a cobweb under you", "Land safe in the web", "Wind charge out", "Crit smash the target"),
            "A cobweb cancels fall damage. It also keeps counting as falling for crits while you drop in."
        ),
        Combo(
            "water_clutch", "Water Clutch",
            "Bucket at the last second, then back into the fight.",
            listOf("Place water below before landing", "Land safe in the water", "Wind charge up", "Crit smash the target"),
            "Any water depth cancels fall damage. The bucket is your reset button."
        ),
        Combo(
            "pearl_rotate", "Pearl Rotate",
            "Hit, pearl out, come back from a new angle.",
            listOf("Wind charge opener smash", "Ender pearl to high ground", "Wind charge up again", "Second crit smash"),
            "A pearl costs 5 HP on landing. Use it to break their line of sight, not to escape forever."
        ),
        Combo(
            "shield_bait", "Shield Bait",
            "Make them raise the shield early, then punish it.",
            listOf("Feint a wind charge launch", "Let them raise the shield early", "Axe the raised shield", "Crit smash inside 5 seconds"),
            "Holding your own shield down keeps you from being stunned. Make them commit first."
        ),
        Combo(
            "ely_stun_slam", "Ely Stun Slam Dive Bomb",
            "The final skill: axe stun, elytra climb, dive, cut, smash.",
            listOf("Axe the raised shield (stun)", "Firework + elytra climb", "Dive at the target", "Exit elytra flight", "Crit smash at the bottom"),
            "The 5 second stun starts on the axe hit. Climb first or axe near your apex so the dive lands inside the window. The cut is what makes it legal in Java."
        )
    )
}

object ScenarioData {
    val all: List<Scenario> = listOf(
        Scenario("You see the opponent throw a wind charge at their feet and rise above you. You are on open ground with a shield and one wind charge. Best move?",
            listOf("Stand still and raise the shield facing them", "Get off the line: step sideways while raising the shield late, or launch yourself", "Jump straight up into their face", "Sprint at them"),
            1, "A smash hits a 3 block reach and shoves 2.5 blocks around the hit. Moving off the line makes it miss; shield late so their axe cannot stun it early."),
        Scenario("You are falling at a target with a full mace, but they raised a shield before you got there. You have a full cooldown. What should you have done first?",
            listOf("Axe the shield to lock it for 5 seconds, then smash", "Smash the shield anyway", "Use Wind Burst", "Throw a pearl"),
            0, "A mace smash into a raised shield is blocked. The axe's crushing blow disables all their shields for 5 seconds."),
        Scenario("You and your opponent are both at full health, full netherite with Protection IV. You can pick Density V or Breach IV. Which gets a kill from fewer blocks?",
            listOf("Density V, about 10 blocks with a crit", "Breach IV, about 19 blocks with a crit", "Density V, about 30 blocks with a crit", "Neither works on netherite"),
            0, "Against full Prot IV netherite, a crit smash kills from about 30 blocks unenchanted, 19 with Breach IV, and 10 with Density V."),
        Scenario("Your opponent lands a smash on you but you survive. They still have Wind Burst and start coming down again. What now?",
            listOf("Stand your ground and trade", "Move out of reach, put cover or water between you, and make the follow-up miss", "Raise shield and wait", "Run in a straight line away"),
            1, "Wind Burst needs a target to chain. Deny the hit: if they miss the follow-up, they take the fall back down from the burst."),
        Scenario("You are above a player with your elytra on, diving at them. In Java, what must you do before the hit?",
            listOf("Nothing, gliding smashes work", "Exit elytra flight before impact", "Throw a wind charge", "Sprint"),
            1, "Elytra flight prevents smash attacks from activating in Java. Descending glide counts for fall distance, but you must leave the glide to land the smash."),
        Scenario("The opponent keeps holding their shield down and only raising it when you jump. How do you beat it?",
            listOf("Bait the raise with a feint, then axe the shield during the raise and smash", "Smash the shield every time", "Wait for them to attack", "Use a bow"),
            0, "A feint makes them raise the shield early. The axe then disables it for 5 seconds. Note the shield cannot be disabled in its first 0.25 s of raising, so hit after it is up."),
        Scenario("You just missed a smash and landed on stone next to the opponent with 6 HP. What is your best recovery?",
            listOf("Place water or a cobweb before landing, or use a wind charge to reset", "Stand and trade with the mace", "Start sprinting at them", "Open the inventory"),
            0, "A missed smash leaves you in a 1.667 s cooldown and low. Water, a cobweb or a wind charge turns the lost dive into a reset."),
        Scenario("You are on the ground. The enemy is at the top of a tower and you have one wind charge left. What is the worst idea?",
            listOf("Stand directly under them", "Move out from under them before they fall", "Save the wind charge to dodge", "Keep a water bucket ready"),
            0, "Standing under a player who is about to dive gives them a free smash. Move off the line first."),
        Scenario("You have Breach IV on your mace. The opponent takes off their armor. What is now true?",
            listOf("Breach adds nothing against an unarmored target", "Breach still adds 60% damage", "Breach launches you up", "Breach becomes Density"),
            0, "Breach only reduces armor effectiveness. Against an unarmored target it does nothing; Density would add raw damage."),
        Scenario("You see a player with a Wind Burst mace smash a mob, go up 16 blocks, and start falling back down at you. What do you do?",
            listOf("Move out of the 3 block reach, keep distance, and let them land", "Raise shield and stand still", "Jump into them", "Stand under them and hit first"),
            0, "Wind Burst II gives 16 blocks. They are falling a long way and need a target. Deny the target; if they miss they take a big fall."),
        Scenario("It starts raining during a fight and the opponent pulls out a Riptide III trident. What changes?",
            listOf("The rain lets them launch with Riptide and even fly fast with elytra", "Riptide stops working in rain", "Riptide only works in water", "Nothing"),
            0, "Riptide works in water or while exposed to rain. In rain it is a second launcher and a fast elytra engine."),
        Scenario("You are at 4 HP, out of wind charges, no rockets, no pearl, and the opponent owns the sky. What is the right play?",
            listOf("Disengage: break line of sight, get under cover or to water, and reset", "Jump at them", "Stand still and shield", "Trade mace swings"),
            0, "If you cannot launch or escape, every second in the open is their free height. Run, reset, re-engage with resources."),
        Scenario("Your opponent is blocking with a shield. You wind charge them, they stumble off their block angle, then you jump. What was the point of the wind charge?",
            listOf("Knockback breaks their shield angle and positions them for your smash", "It disables the shield for 5 seconds", "It damages their armor", "It gives you a crit"),
            0, "Wind charges knock players back and pop them out of position. They do not disable shields; the axe does that."),
        Scenario("The Ely Stun Slam Dive Bomb: you axe the shield, then take 6 seconds to climb with fireworks. What went wrong?",
            listOf("The shield lock is only 5 seconds, so the shield is back before you dive", "The axe did damage", "Fireworks are banned", "Nothing, the stun lasts 10 seconds"),
            0, "The crushing blow disables shields for 5 seconds from the axe hit. Do the climb first or axe near the top of the climb so the dive lands inside the window.")
    )
}

object GlossaryData {
    val all: List<GlossaryTerm> = listOf(
        GlossaryTerm("Mace", "Java 1.21 melee weapon: 6 HP base, 0.6 attack speed, 3 block reach, 500 durability. Crafted from a Heavy Core and a Breeze Rod."),
        GlossaryTerm("Smash attack", "The mace's falling hit. Triggers after falling more than 1.5 blocks while not on the ground, not in elytra flight and not under Slow Falling."),
        GlossaryTerm("Smash bonus", "Extra damage from falling: +4 per block for blocks 1-3, +2 per block for blocks 4-8, +1 per block after that. Uncapped."),
        GlossaryTerm("Heavy Core", "Rare block found only in Ominous Vaults in Trial Chambers, at 7.5% per opening. One is needed to craft a mace."),
        GlossaryTerm("Breeze Rod", "Dropped by Breezes (1-2, 2-4 with Looting I). Used to craft a mace, craft 4 Wind Charges, and repair a mace for 25% in an anvil."),
        GlossaryTerm("Breeze", "Wind mob spawned by trial spawners in Trial Chambers. Drops Breeze Rods and attacks with wind charges."),
        GlossaryTerm("Trial Chamber", "Underground copper and tuff dungeon added in 1.21. Home of Breezes, trial spawners, vaults and Ominous Vaults."),
        GlossaryTerm("Trial Spawner", "Spawner in a Trial Chamber that summons waves of mobs. Drops trial keys and loot when cleared."),
        GlossaryTerm("Ominous Trial Spawner", "Trial spawner upgraded by Trial Omen. Spawns geared mobs and drops potions and projectiles. About 30% chance to eject an Ominous Trial Key."),
        GlossaryTerm("Ominous Bottle", "Bottle dropped by pillager raid captains or found in Trial Chamber vaults. Drinking gives Bad Omen."),
        GlossaryTerm("Bad Omen", "Effect from drinking an Ominous Bottle. Turns into Trial Omen when you get near a trial spawner."),
        GlossaryTerm("Trial Omen", "Effect that makes nearby trial spawners turn into Ominous Trial Spawners while it lasts."),
        GlossaryTerm("Trial Key", "Opens a normal vault in a Trial Chamber. Drops from trial spawners."),
        GlossaryTerm("Ominous Trial Key", "Opens an Ominous Vault. About 30% chance from a cleared Ominous Trial Spawner."),
        GlossaryTerm("Vault", "Reward block in a Trial Chamber opened with a key. Normal vaults never contain a Heavy Core."),
        GlossaryTerm("Ominous Vault", "The upgraded vault opened with an Ominous Trial Key. Only source of Heavy Cores (7.5%) and Wind Burst books."),
        GlossaryTerm("Wind Charge", "Throwable item crafted 4 at a time from one Breeze Rod. Bursts into knockback; aimed straight down it launches you about 6 blocks up."),
        GlossaryTerm("Wind Burst", "Mace-only enchantment (I-III) from Ominous Vaults. A smash launches you 8 blocks per level and enables chained smashes. Does not negate the fall back down."),
        GlossaryTerm("Density", "Mace enchantment (I-V): +0.5 smash damage per level per block fallen. Incompatible with Breach."),
        GlossaryTerm("Breach", "Mace enchantment (I-IV): reduces target armor effectiveness by 15 percentage points per level. Incompatible with Density."),
        GlossaryTerm("Crushing blow", "An axe hit on a raised shield. Deals no damage and disables all the target's shields for 5 seconds."),
        GlossaryTerm("Shield", "Defensive item that blocks melee attacks from the front after 5 ticks (0.25 s) raised. Does not block fall damage."),
        GlossaryTerm("Attack cooldown", "The 1.667 second swing timer of the mace (attack speed 0.6). Base damage scales with it; crits need it at 84.8% or more."),
        GlossaryTerm("Attack speed", "The mace's 0.6 attacks per second, the slowest in Java. One full swing every 1.667 seconds."),
        GlossaryTerm("Reach", "How far a melee hit lands: 3 blocks for a player. The mace smash uses the same 3 block reach."),
        GlossaryTerm("Critical hit", "1.5x damage hit: falling, cooldown at 84.8% or more, not sprinting, not climbing or in water or blind or riding."),
        GlossaryTerm("Fall distance", "Height fallen since leaving the ground or since the last reset. Drives smash damage and crits. Need more than 1.5 blocks for a smash."),
        GlossaryTerm("Fall damage", "1 HP per block fallen after the first 3 free blocks. A landed smash cancels accumulated fall damage."),
        GlossaryTerm("Slow Falling", "Effect that prevents smash attacks from activating, so it also removes your smash save."),
        GlossaryTerm("Elytra", "Gliding wings. Descending glide counts as blocks fallen, but in Java elytra flight prevents smash attacks from activating."),
        GlossaryTerm("Firework Rocket", "Boosts elytra flight. Duration 1-3. A launch tool for elytra dive bombs."),
        GlossaryTerm("Riptide", "Trident enchantment that launches you while in water or exposed to rain. Colliding with a mob deals damage that bypasses shields."),
        GlossaryTerm("Cobweb", "Negates fall damage, slows movement, and falling into it still counts as falling for critical hits."),
        GlossaryTerm("Water bucket", "Any water you touch before the ground negates fall damage, even one block deep. The classic clutch."),
        GlossaryTerm("Boat", "Riding or landing in a boat negates fall damage for everyone inside."),
        GlossaryTerm("Powder snow", "Deep snow that negates fall damage like water or a cobweb."),
        GlossaryTerm("Ender pearl", "Teleport item. Costs 5 HP on landing and is used to rotate or reposition."),
        GlossaryTerm("Armor points", "Armor's protection value. Netherite and diamond give 20 points; toughness reduces how much high damage bypasses armor."),
        GlossaryTerm("Armor toughness", "Netherite has 12 toughness, diamond 8. Higher toughness blunts big single hits more."),
        GlossaryTerm("Protection IV", "Armor enchantment that adds damage reduction on top of armor points. The standard target set for mace comparisons."),
        GlossaryTerm("Area knockback", "A smash shoves every entity within 2.5 blocks of the hit, even shielded players nearby. The attacker is not pushed."),
        GlossaryTerm("Durability", "The mace has 500 in Java and loses 1 per hit. Boats and minecarts are destroyed without using durability."),
        GlossaryTerm("Mending", "Repairs the mace with XP orbs."),
        GlossaryTerm("Unbreaking III", "Chance to skip durability loss on a hit."),
        GlossaryTerm("Anvil repair", "Mace + Breeze Rod restores 25% durability and keeps enchantments. Two maces combine to sum + 5% durability."),
        GlossaryTerm("Ominous Vault odds", "Heavy Core 7.5%; Wind Burst I book is a rare roll and the only source of the enchantment."),
        GlossaryTerm("Wemmbu", "The highest rank in MaceCraft. Earned by a real mace fight against another player on JackpotMC's MaceSMP, after the XP requirement."),
        GlossaryTerm("JackpotMC", "The Java server at play.jackpotmc.com. Its MaceSMP mode is where the Wemmbu fight happens."),
        GlossaryTerm("MaceSMP", "The mace-only mode on JackpotMC (play.jackpotmc.com). Ask another player for a real mace fight there."),
        GlossaryTerm("Ely Stun Slam Dive Bomb", "The final skill: axe the raised shield, climb with elytra and fireworks, dive, exit elytra flight, crit smash at the bottom.")
    )
}
