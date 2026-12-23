# Zendikar + M11 stage: plan

Same process as the M11 stage (`ai-lab/archetypes/M11/README.md`), with a combined card pool.

## Status (2026-12-23)

Done: the roster is built and tuned, results are in `README.md` in this folder. What changed from this plan:
- Mill was tested again and still lost (15-40% at every level), so Evasion Tempo took its place.
- Kor Equipment became mostly white with a single-B splash (double-pip costs in both colors starved its mana).
- The AIs are not exactly the M11 ones: Intermediate gets light mana smoothing, Expert and Champion start at 24 life.

## Decisions so far (2026-12-21)

- **Card pool**: every card printed in Zendikar (ZEN) or Magic 2011 (M11): about 460 different cards.
- **Zendikar share**: at least half of each deck's non-land cards come from Zendikar, so the stage feels new.
- **Roster**: a mix of M11 archetypes that Zendikar upgrades well and new Zendikar themes, 10 archetypes.
- **Strength**: each level's decks beat the M11 decks of the same level about 55-60% (the player also
  has more cards by then), with the same six ladder AIs and the same 60-75% step target.
- **Size**: 10 decks per level, 60 in total.
- **Level rules** (unchanged from M11): Beginner mono-color with exactly 1 rare and up to 4 uncommon
  copies; Amateur two colors, up to 2 rare copies; Intermediate up to 4 rares and 1 mythic; Advanced up to
  6 rares and 1 mythic; Expert up to 9 rares and 2 mythics; Champion no limit. Dual lands don't count.

## What Zendikar adds

- 234 cards: about 39 per color (18 common, 10 uncommon, 11 rare/mythic), 15 colorless, 20 lands.
  Only Cancel, Day of Judgment, Demolish and the basics are in both sets.
- Mechanics with depth: Landfall (26 cards), Kicker (25), Allies (19), Traps (14), Kor (12) and
  Equipment (8), Vampires (9), Quests/Expeditions.
- Lands for every color pair: Zendikar's uncommon refuges cover the allied pairs (like M11's rare
  checklands) and its rare fetchlands cover the enemy pairs (Arid Mesa, Marsh Flats, Verdant Catacombs,
  Scalding Tarn, Misty Rainforest), useful from Advanced on and for Landfall.
- Forge has all card scripts (a few, like Kor Outfitter and Vampire Lacerator, are flagged as ones its AI won't cast), Zendikar draft rankings and the five
  Zendikar intro packs (Kor Armory, Pumped Up, Rise of the Vampires, The Adventurers, Unstable Terrain).
  The intro packs contain a few M10 cards that are outside the pool (e.g. Dragon Whelp, Overrun): fine
  for a test gauntlet, not as NPC decks.

## Proposed roster

Each color keeps two Beginner archetypes and each of the ten color pairs is used once from Amateur on.

| # | Archetype | Beginner | Pair | Plan | Signature ideas (Beginner / Amateur / Intermediate+) | Status |
|---|---|---|---|---|---|---|
| 1 | Skies | W | W-U | evasive aggro: Kor Skyfisher, Kor Aeronaut, Welkin Tern + M11 fliers, Journey to Nowhere | Emeria Angel / Sphinx of Jwar Isle / Baneslayer Angel | kept, upgraded |
| 2 | Kor Equipment | W | W-B | Kor creatures carry cheap Equipment (Adventuring Gear, Trusty Machete), Kor Outfitter attaches for free, Armament Master pumps; black removal | Armament Master / Armament Master / Sorin Markov | new (absorbs Aura Voltron) |
| 3 | Control | U | G-U | counters (Spell Pierce, Mana Leak), bounce (Into the Roil), ramp into Sphinxes and Titans | Sphinx of Lost Truths / Sphinx of Jwar Isle / Frost Titan | kept, upgraded |
| 4 | Mill | U | U-B | Hedron Crab + land drops, Jace's Erasure, Tome Scour, Archive Trap behind walls | Traumatize / Archive Trap / Jace Beleren | revived (was dropped in M11); fallback: Evasion Tempo |
| 5 | Vampire Horde | B | B-R | Zendikar's Vampires (Vampire Nighthawk, Bloodghast, Gatekeeper of Malakir, Vampire Lacerator) + M11's | Malakir Bloodwitch / Captivating Vampire / Kalitas, Bloodchief of Ghet | kept, big upgrade |
| 6 | Grave Robbers | B | B-G | attrition: deathtouch (Giant Scorpion, Turntimber Basilisk), Gravedigger, Grim Discovery, Bloodghast | Royal Assassin / Bloodghast / Grave Titan | kept, upgraded |
| 7 | Goblin Rush | R | R-W | Goblin Guide, Goblin Bushwhacker, Goblin Shortcutter + Goblin Chieftain, burn to finish | Goblin Guide / Goblin Chieftain / Warren Instigator | kept, upgraded |
| 8 | Spellslinger Burn | R | U-R | Burst Lightning, Punishing Fire, Spire Barrage + M11 burn and damage-reward creatures | Hellkite Charger / Ancient Hellkite / Chandra Ablaze | kept, upgraded |
| 9 | Landfall Ramp | G | R-G | extra land drops and fetches (Harrow, Khalni Heart Expedition, Oracle of Mul Daya) fuel Landfall creatures | Oracle of Mul Daya / Terra Stomper / Rampaging Baloths | new (replaces Ramp Stompy) |
| 10 | Allies | G | G-W | Allies grow each other as they enter: Turntimber Ranger, Kazandu Blademaster, Oran-Rief Survivalist, Joraga Bard | Turntimber Ranger / Kabira Evangel / (no mythic needed) | new |

Dropped from the M11 roster: Lifegain (Zendikar adds little), Evasion Tempo (U-B goes to Mill),
Aura Voltron (Kor Equipment covers the "one big threat" plan), Ramp Stompy (becomes Landfall Ramp).

Risks: Mill failed in M11 (15-22%); Hedron Crab mills 3 per land drop, which may be enough, but it is
tested first and replaced by Evasion Tempo if it still loses. Traps and Quests are kept out of the core
lists until a test shows Forge's AI uses them well.

## Measurements

1. Gauntlet for tuning the first levels: the 5 M11 + 5 Zendikar intro packs (10 decks, stock AI).
2. Stage check: each level's ZEN+M11 decks vs the M11 decks of the same level, target 55-60%.
3. Deck ladder: each level's decks beat the level below (stock AI on both sides), every step above 50%.
4. AI + deck ladder: each level with its own AI vs the level below, every step 60-75%.

## Tooling changes

- `build_archetype_decks.py`: several sets per stage (printing from Zendikar when a card is in both),
  a Zendikar-share check (at least 50% of non-land cards), output to `ai-lab/npc-decks/ZEN-M11/`.
- Commit the gauntlet decks (`ai-lab/gauntlets/`) so the ratings can be reproduced.
