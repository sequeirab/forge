# Worldwake stage: plan

Third stage, after M11 and Zendikar + M11. Same process as `ai-lab/archetypes/ZEN-M11/`. Approved 2026-12-23, built and
tested 2026-12-24: results in `README.md`.

## Decisions

- **Card pool**: Worldwake (WWK), Zendikar (ZEN) and Magic 2011 (M11): 600 different non-basic cards.
- **Worldwake share**: at least a third of each deck's non-land cards. Half (the Zendikar rule) would force weak filler
  into the mono-color Beginner decks: Worldwake has 145 cards, 7-10 usable commons per color.
- **Size**: 10 decks per level, 60 in total. Level rules (colors, rares, mythics) unchanged.
- **Strength**: win about 55-60% against the Zendikar decks of the same level (same AI on both sides).
- **Ladder**: every step 60-75%, starting from the Zendikar AI settings.

## Roster

Each color has two Beginner archetypes; each of the ten color pairs is used once from Amateur on.

| Archetype | Beginner | Amateur and up | Status |
|---|---|---|---|
| Elf Swarm | G | G-W | new, replaces Goblin Rush (Worldwake has very few Goblins) |
| Kicker | U | G-U | new, replaces Control |
| Allies | R | R-W | reworked, was G-W |
| Kor Equipment | W | W-B | upgraded |
| Skies | W | W-U | upgraded |
| Evasion Tempo | U | U-B | upgraded |
| Vampire Horde | B | B-R | upgraded |
| Grave Robbers | B | B-G | upgraded |
| Spellslinger Burn | R | U-R | upgraded |
| Landfall Ramp | G | R-G | upgraded |

## Can Forge's AI play Worldwake?

40 short games: it pays for extra kicks when it has the mana, and activates and attacks with creature lands (Raging
Ravine, Stirring Wildwood) and Zendikon-enchanted lands. Stoneforge Mystic's put-into-play ability was used twice in
23 casts. Its AI never casts 13 Worldwake cards (Abyssal Persecutor, Calcite Snapper, Marshal's Anthem...): not used.

## Measurements

1. Stage check: each level's decks vs the Zendikar decks of the same level, target 55-60%.
2. Deck ladder: each level's decks vs the level below, same AI on both sides, every step above 50%.
3. AI + deck ladder: each level with its own AI vs the level below, every step 60-75%.
