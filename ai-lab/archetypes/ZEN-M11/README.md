# Zendikar + M11 NPC decks

The second stage: decks built from every card printed in Zendikar (ZEN) or Magic 2011 (M11), at least half of
each deck's non-land cards from Zendikar. Same six levels and rules as the M11 stage
(`ai-lab/archetypes/M11/README.md`), with two AI settings adjusted (see the ladder below); the plan and the decisions behind it are in `PLAN.md`.

Build: `python3 ai-lab/build_archetype_decks.py ZEN-M11` (checks the level rules and the Zendikar share, writes
`ai-lab/npc-decks/ZEN-M11-archetypes/`). Results: `ai-lab/results-zen/`.

## Roster

| Archetype | Beginner | Amateur to Champion | Plan | Signatures |
|---|---|---|---|---|
| Allies | G | G-W | Go wide | Turntimber Ranger / Kabira Evangel / Garruk Wildspeaker |
| Control | U | G-U | Counter, bounce and steal (Mana Leak, Into the Roil, Mind Control) while green ramp (Harrow, Cultivate, Llanowar Elves) reaches big fliers and finishers: Sphinx of Jwar Isle, Obstinate Baloth, Frost Titan | Sphinx of Lost Truths / Sphinx of Jwar Isle / Frost Titan |
| Goblin Rush | R | R-W | Fast aggro | Goblin Guide / Goblin Chieftain / Warren Instigator |
| Grave Robbers | B | B-G | Attrition midrange | Royal Assassin / Bloodghast / Grave Titan |
| Kor Equipment | W | W-B | Equipment aggro | Armament Master / Baneslayer Angel |
| Landfall Ramp | G | R-G | Lands as a resource | Oracle of Mul Daya / Terra Stomper / Rampaging Baloths |
| Skies | W | W-U | Evasive aggro | Emeria Angel / Sphinx of Jwar Isle / Baneslayer Angel |
| Spellslinger Burn | R | U-R | Burn the opponent's creatures early, then the opponent | Hellkite Charger / Ancient Hellkite / Chandra Nalaar |
| Evasion Tempo | U | U-B | Evasive pressure | Merfolk Sovereign / Jace Beleren |
| Vampire Horde | B | B-R | Tribal aggro | Malakir Bloodwitch / Captivating Vampire / Kalitas, Bloodchief of Ghet |

Mill was retried with Hedron Crab and still lost (15-40% at every level), so Evasion Tempo took its place.

## Ladder: each level's AI and decks against the level below

Target: each step 60-75%. Every deck of a level plays every deck of the level below, seats swapped.

| Level | AI profile | Extra | Decks |
|---|---|---|---|
| Beginner | `LadderBeginner15` | | 1-Beginner |
| Amateur | `LadderAmateur` | | 2-Amateur |
| Intermediate | `LadderIntermediate20`: lookahead on attacks and blocks + mana smoothing on 20% of shuffles | | 3-Intermediate |
| Advanced | `LadderAdvanced60` | | 4-Advanced |
| Expert | `LadderExpert100` | starts at 24 life | 5-Expert |
| Champion | `LadderExpert100` | 24 life and an 8-card opening hand | 6-Champion |

| Step | Higher level wins | Games | File |
|---|---|---|---|
| Amateur over Beginner | **71.5% ±4%** | 400 | `ai_2-Amateur.csv` |
| Intermediate over Amateur | **63% ±5%** | 400 | `ai_3-Intermediate20.csv` |
| Advanced over Intermediate | **62.5% ±5%** | 400 | `ai_4-Advanced_vs_Intermediate20.csv` |
| Expert over Advanced | **63.5% ±5%** | 400 | `ai_5-Expert_life24.csv` |
| Champion over Expert | **70.5% ±6%** | 200 | `ai_6-Champion.csv` |

All five steps are inside the band. Two levels differ from M11 (`ai-lab/README.md` has the M11 table and what each profile does):
- Intermediate gets a light version of the mana smoothing. At 25% of shuffles, Intermediate over Amateur was 65.5% and
  Advanced over Intermediate 58%; at 15% they were 60% and 65%. 20% sits between the two.
- Expert starts at 24 life: at 20 life it beat Advanced only 55%. The Champion keeps the same 24 life plus its
  extra card.

The runs before 2026-12-23 used `Default` for Amateur. `LadderAmateur` only adds cards that no Zendikar deck contains,
so it plays these decks the same way.

## Ratings (stock AI on both sides)

| | Beginner | Amateur | Intermediate | Advanced | Expert | Champion |
|---|---|---|---|---|---|---|
| vs the M11 decks of the same level (target 55-60%) | 61% ±5% | 65% ±5% | 59% ±5% | 56% ±5% | 60% ±5% | 62% ±5% |
| vs this stage's level below (target above 50%) | - | 57% ±5% | 60% ±5% | 55% ±5% | 58% ±5% | 54% ±3.5% |

400 games per cell (every deck against every deck, seats swapped); Champion over Expert 800 games.
Files: `stage_*.csv`, `ladder_*.csv`.

## Tuning notes

- Double-pip costs in both colors starve two-color mana: Kor Equipment (WW and BB/BBB) won 28-30% at the top
  until it became mostly white with a single-B splash; Grave Robbers lost its double-green cards at the top.
- Forge's AI plays cheap Equipment (Adventuring Gear) far better than expensive equip costs; Kor Equipment
  keeps Armament Master and Adventuring Gear and drops Trusty Machete and Grappling Hook above Amateur.
- Control works when it keeps its proven M11 core (Mana Leak, Mind Control, ramp, Sphinxes, Obstinate Baloth)
  and takes Zendikar's proactive cards (Into the Roil, Sphinx of Jwar Isle, Harrow, Turntimber Basilisk);
  Zendikar's defensive filler (Gomazoa, Kraken Hatchling, Spell Pierce) made it lose 32-42%.
- Unlike M11, the Zendikar Expert decks keep their full removal: with the removal handicap the Expert level
  beat Advanced only 55% with its AI (`ai_5-Expert_handicap.csv`).
- No card that Forge marks `AI:RemoveDeck:All`: its AI never casts them, so they are dead cards. Kor Outfitter,
  Vampire Lacerator, Viscera Seer and Chandra Ablaze left the Zendikar decks for that reason. The ladder AIs have
  since learned to play eight such cards (see `ai-lab/README.md`), but these decks were tuned without them and
  stay as they are. `build_archetype_decks.py` refuses any flagged card the ladder AIs cannot play.
- The first Expert and Champion lists were too close: deck-only, Expert beat Advanced 51% and Champion beat
  Expert 49%. Rebuilt with more rares, mythics and fetch/dual lands, Expert beats Advanced 58% and Champion
  beats Expert 54%.
- Spellslinger Burn tops out at about 42-47% against the Expert decks with every list tried (Goblin Guide aggro,
  Obsidian Fireheart, blue-red with Frost Titan and Mind Control, the Expert list itself; 120-200 games each):
  burn cannot answer Titans and Baloths, and it wins only about a quarter of its games against Control. The
  Champion list keeps the Goblin Guide version, which tested best.

