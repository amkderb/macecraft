package com.ace.maceacademy

object CounterData {
    data class Cue(val cue: String, val options: List<String>, val correct: Int, val why: String)

    val all: List<Cue> = listOf(
        Cue("They raise a shield in front of you.",
            listOf("Axe the shield (5s stun)", "Smash the shield", "Back off", "Drink a potion"), 0,
            "An axe hit on a raised shield disables it for 5 seconds, then the smash lands clean."),
        Cue("They throw a wind charge at their feet and rise above you.",
            listOf("Step off the line and shield late", "Stand still and wait", "Jump into them", "Sprint at them"), 0,
            "A falling smash only hits within 3 blocks. Moving sideways makes it miss completely."),
        Cue("They dive at you from elytra.",
            listOf("Move sideways out of their 3 block reach", "Raise your shield and hold still", "Look up and wait", "Place a boat"), 0,
            "A dive is a single line. One sidestep and they miss, eat the fall and enter the mace cooldown."),
        Cue("You just got hit by a smash and they have Wind Burst.",
            listOf("Get out of reach before they fall again", "Heal in place", "Raise your shield and stand", "Trade swings"), 0,
            "Wind Burst needs another landed smash to chain. Break the range so the follow-up misses."),
        Cue("They axe your raised shield.",
            listOf("Your shield is locked 5s: back off and reset", "Keep holding the shield", "Stand still and smash", "Axe their shield back"), 0,
            "The crushing blow disables all your shields for 5 seconds."),
        Cue("They are falling at you and you have a wind charge.",
            listOf("Throw it at your feet to launch out of the angle", "Throw it at them and stand still", "Save it for later", "Eat food"), 0,
            "A wind charge at your feet cancels the angle and moves you out of the landing zone."),
        Cue("They miss a smash and land right next to you.",
            listOf("Punish: they are in a 1.667s cooldown", "Run away", "Raise your shield", "Wait for their next swing"), 0,
            "A missed smash leaves them on the ground inside the slowest swing cooldown in the game."),
        Cue("They are holding high ground and you have no wind charges or rockets.",
            listOf("Disengage to cover or water and reset", "Stay in the open", "Jump at them", "Stand still"), 0,
            "Without a launcher you cannot contest the sky. Reset, then re-engage with resources."),
        Cue("You have Slow Falling while falling at a target with a mace.",
            listOf("Smash cannot trigger: land safe and wait it out", "Smash anyway", "Throw a pearl", "Sprint"), 0,
            "Slow Falling prevents smash attacks from activating, so there is no smash save either."),
        Cue("They hold a shield and you have no axe.",
            listOf("Wind charge to break their angle, or hit from behind", "Smash the shield", "Wait for them to drop it", "Use a bow"), 0,
            "Wind charge knockback breaks their shield angle; a shield only covers the front."),
        Cue("They are sprinting straight at you with a mace on flat ground.",
            listOf("They cannot crit while sprinting: trade or step back", "They get a free crit", "Their smash has double damage", "Run away"), 0,
            "Sprinting cancels the critical hit. A sprinting mace hit is far weaker than a falling crit smash."),
        Cue("You missed your dive and are falling at the ground.",
            listOf("Water bucket, cobweb or wind charge to save the fall", "Open inventory", "Keep the mace out", "Sprint"), 0,
            "Water, cobwebs and boats cancel fall damage; a wind charge resets the fall and relaunches you.")
    )
}

data class FinishQ(
    val comboName: String,
    val shown: List<String>,
    val options: List<String>,
    val correct: Int,
    val answer: String,
    val note: String
)

fun buildFinishQuestions(): List<FinishQ> {
    val allSteps = CombosData.all.flatMap { it.steps }.distinct()
    return CombosData.all.shuffled().take(8).map { c ->
        val shown = c.steps.dropLast(1)
        val answer = c.steps.last()
        val distractors = allSteps.filter { it != answer && it !in shown }.shuffled().take(3)
        val options = (listOf<String>(answer) + distractors).shuffled()
        FinishQ(c.name, shown, options, options.indexOf(answer), answer, c.note)
    }
}
