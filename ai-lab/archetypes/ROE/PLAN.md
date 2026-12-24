# Rise of the Eldrazi stage: plan

Fourth stage, after M11, Zendikar and Worldwake. Same process as `ai-lab/archetypes/WWK/`. Status: proposed 2026-12-24,
waiting for approval of the roster. Nothing is built yet.

## Decisions (proposed)

- **Card pool**: Rise of the Eldrazi (ROE), Worldwake, Zendikar and Magic 2011: 825 different non-basic cards.
- **Rise of the Eldrazi share**: at least half of each deck's non-land cards, the Zendikar rule. Worldwake's third was for a
  small set; ROE has 228 non-basic cards, about 17 playable commons per color.
- **Size**: 10 decks per level, 60 in total. Level rules (colors, rares, mythics) unchanged.
- **Strength**: win about 55-60% against the Worldwake decks of the same level (same AI on both sides).
- **Ladder**: every step 60-75%, starting from the Worldwake AI settings (Champion at 20 life with an 8-card hand).

## Roster

Each color has two Beginner archetypes; each of the ten color pairs is used once from Amateur on.

| Archetype | Beginner | Amateur and up | Plan | Signature ideas (Beginner / middle levels / top) | Status |
|---|---|---|---|---|---|
| Eldrazi Ramp | R | R-G | Eldrazi Spawn tokens pay for giant Eldrazi early | Spawnsire of Ulamog / It That Betrays / Ulamog and Kozilek | new, replaces Landfall Ramp |
| Level Up | W | R-W | Cheap creatures that turn spare mana into size; burn clears the way | Student of Warfare / Lord of Shatterskull Pass / Transcendent Master | new, replaces Allies |
| Umbra Auras | G | G-W | One creature grows huge, and its Umbras save it from removal | Kazandu Tuskcaller / Kor Spiritdancer / Eldrazi Conscription | new, replaces Elf Swarm |
| Lifegain | W | W-B | Every creature gains life, Ajani's Pridemate grows, drains finish | Serra Ascendant / Serra Ascendant / Felidar Sovereign | back from M11, replaces Kor Equipment |
| Big Mana | G | G-U | Spare mana makes every card better: kicker, Invokers, Mind Control | Wolfbriar Elemental / Sphinx of Jwar Isle / Sphinx of Magosi | was Kicker, upgraded |
| Skies | U | W-U | Fliers that level up, Angels finish | Coralhelm Commander / Deathless Angel / Linvala, Keeper of Silence | upgraded |
| Evasion Tempo | U | U-B | Unblockable and flying attackers behind cheap removal | Sphinx of Magosi / Thada Adel / Jace, the Mind Sculptor | upgraded |
| Vampire Horde | B | B-R | Tribal aggro | Drana, Kalastria Bloodchief / Drana / Nirkana Revenant | upgraded |
| Grave Robbers | B | B-G | Attrition midrange, the best creatures come back | Consuming Vapors / Pestilence Demon / Vengevine | upgraded |
| Spellslinger Burn | R | U-R | Burn that casts itself twice (rebound), Kiln Fiend hits hard | Conquering Manticore / Conquering Manticore / Inferno Titan | upgraded |

ROE has no Allies and little Kor or Equipment support, so those two leave.

## Can Forge's AI play Rise of the Eldrazi?

Throwaway decks (untuned, stock AI on both sides, 40 games each, about +-15%) against the Worldwake decks of the same level:

| Amateur test deck | Wins | | Beginner test deck | Wins |
|---|---|---|---|---|
| Eldrazi Ramp R-G | 70% | | Lifegain W | 88% |
| Lifegain W-B (with a mythic the final deck can't have) | 68% | | Level Up W | 72% |
| Big Mana G-U | 65% | | Big Mana G | 68% |
| Umbra Auras G-W | 60% | | Eldrazi Ramp G | 68% |
| Vampire Horde B-R | 60% | | Skies U (36 games) | 61% |
| Spellslinger Burn U-R | 60% | | Umbra Auras G | 58% |
| Grave Robbers B-G | 55% | | Eldrazi Ramp R | 52% |
| Level Up R-W | 52% | | Goblins R | 48% |
| Skies W-U | 45% | | | |

Rejected: Level Up W-U 48% and W-B 38%, a rebound deck U-R with Distortion Strike 42%, Spawn tokens B-G 40%, Goblins R-W
38%, Defender walls R-G 28%. Evasion Tempo has not been tested with the new cards yet.

Game logs (8 matches each) show the AI levels creatures up, sacrifices Spawn tokens for mana, casts and attacks with
Ulamog's Crusher, Hand of Emrakul and Artisan of Kozilek, and that Umbras do save their creature. Not tested: Eldrazi that
cost 10 or more (Spawnsire, It That Betrays, Kozilek, Ulamog).

Its AI never casts 19 ROE cards (Gideon Jura, See Beyond, Recurring Insight, Induce Despair...): not used.

## Risks

- Beginner Lifegain is far too strong as drafted and has to be toned down.
- Blue fliers with several blockers play very long games, which slows testing.
- Expensive Eldrazi may sit in the AI's hand; if so, the signatures become Ulamog's Crusher-sized threats.

## Measurements

1. Stage check: each level's decks vs the Worldwake decks of the same level, target 55-60%.
2. Deck ladder: each level's decks vs the level below, same AI on both sides, every step above 50%.
3. AI + deck ladder: each level with its own AI vs the level below, every step 60-75%.
