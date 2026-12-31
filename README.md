# MaceCraft

MaceCraft is an offline Android app that teaches Minecraft Java Edition 1.21+ mace PvP, from finding your first Heavy Core to the Ely Stun Slam Dive Bomb.

- Kotlin + Jetpack Compose, one activity, offline-first (only the JackpotMC ping and the optional daily question notification need network/alarm).
- 20 lessons in 4 chapters: Basics, Skills, Advanced, PvP Mind Games. Lesson 1 is How to Get a Mace.
- Drills: Timing Trainer (6 difficulty tiers, sound cues, haptics), Counter Trainer, Scenario Trainer, Combo Trainer, Finish the Combo, Smash Lab damage calculator, Loadout Builder, Fight Log, Practice Timer.
- Quiz bank (58 questions with explanations), glossary, combo library, daily challenge, daily question notification at 19:00, achievements, streaks, Minecraft-tier ranks: Wood, Stone, Iron, Diamond, Netherite, Wemmbu.
- Wemmbu is earned by a real mace fight on JackpotMC MaceSMP (play.jackpotmc.com) after the XP requirement.
- Home-screen widget for rank and streak, shareable rank card image.
- Pixel-styled original art drawn in the app; no Mojang assets. Java Edition only.

Build: GitHub Actions builds a signed debug APK on every push to main and publishes it to the `latest` release. Pally here.
