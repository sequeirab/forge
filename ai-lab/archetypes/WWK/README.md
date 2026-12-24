# Worldwake + Zendikar + M11 NPC decks

The third stage: decks built from every card printed in Worldwake (WWK), Zendikar (ZEN) or Magic 2011 (M11), at least a
third of each deck's non-land cards from Worldwake. Same six levels, rules and AI settings as the Zendikar stage
(`ai-lab/archetypes/ZEN-M11/README.md`), except that Champion starts at 20 life instead of 24. The plan and the decisions behind it are in `PLAN.md`; each archetype's plan and
signature cards are at the top of its template in this folder.

Build: `python3 ai-lab/build_archetype_decks.py WWK` (checks the level rules and the Worldwake share, writes
`ai-lab/npc-decks/WWK-archetypes/`). Results: `ai-lab/results-wwk/`.

## Roster

| Archetype | Beginner | Amateur to Champion | Plan | Signatures |
|---|---|---|---|---|
| Elf Swarm | G | G-W | Mana Elves flood the board, lords make them bigger | Joraga Warcaller / Elvish Archdruid / Avenger of Zendikar |
| Kicker | U | G-U | Spare mana makes every card better; counters and Mind Control buy time | Sphinx of Lost Truths / Wolfbriar Elemental |
| Allies | R | R-W | Go wide, every Ally helps the others | Kazuul Warlord / Kabira Evangel |
| Kor Equipment | W | W-B | Equipment aggro, fliers carry it | Stoneforge Mystic |
| Skies | W | W-U | Evasive aggro, Angels finish | Archon of Redemption / Admonition Angel |
| Evasion Tempo | U | U-B | Evasive pressure | Thada Adel, Acquisitor / Jace, the Mind Sculptor |
| Vampire Horde | B | B-R | Tribal aggro | Kalastria Highborn |
| Grave Robbers | B | B-G | Attrition midrange | Butcher of Malakir |
| Spellslinger Burn | R | U-R | Burn creatures early, then the opponent | Mordant Dragon / Comet Storm / Obsidian Fireheart |
| Landfall Ramp | G | R-G | Ramp into Baloths and Avenger of Zendikar | Terra Stomper / Avenger of Zendikar |

## Ladder: each level's AI and decks against the level below

Target: each step 60-75%. Every deck of a level plays every deck of the level below, seats swapped.

| Step | AI of the higher level | Higher level wins | Games | File in `results-wwk/ai/` |
|---|---|---|---|---|
| Amateur over Beginner (`LadderBeginner15`) | `LadderAmateur` | **69.5% ±5%** | 400 | `ai_2-Amateur.csv` |
| Intermediate over Amateur | `LadderIntermediate20` | **61% ±5%** | 400 | `ai_3-Intermediate.csv` |
| Advanced over Intermediate | `LadderAdvanced60` | **64% ±5%** | 400 | `ai_4-Advanced.csv` |
| Expert over Advanced | `LadderExpert100`, 24 life | **65% ±5%** | 400 | `ai_5-Expert.csv` |
| Champion over Expert | `LadderExpert100`, 20 life, 8-card opening hand | **67% ±5%** | 400 | `ai_6-Champion_life20a.csv`, `ai_6-Champion_life20b.csv` |

Every step is inside the band. With the Zendikar setting (24 life and the 8-card hand) Champion won 76.5% ±4% over 400 games
(`ai_6-Champion.csv`, `ai_6-Champion_again.csv`), just above it, so here it starts at 20 life. Expert keeps its 24 life.

## Ratings (stock AI on both sides)

| | Beginner | Amateur | Intermediate | Advanced | Expert | Champion |
|---|---|---|---|---|---|---|
| vs the Zendikar decks of the same level (target 55-60%) | 55% ±5% | 61.5% ±5% | 57% ±5% | 61% ±5% | 56% ±5% | 59% ±5% |
| vs this stage's level below (target above 50%) | - | 57% ±5% | 57% ±5% | 57% ±5% | 56.5% ±5% | 54% ±3.5% |

400 games per cell; Champion over Expert 800 games (52.2% and 56.0% in two runs of the same decks).
Files: Beginner to Advanced `f1/stage_*`, `f2/ladder_*`; Expert `g1/`; Champion `g2/`. `stage_*.csv` at the top and `r1/` to
`r3/`, `f1/ladder_*` are earlier versions of the decks.

## Tuning notes

- Never cast by the AI even though Forge does not flag it: Talus Paladin (drawn 209 times, cast 0). Rarely cast when drawn:
  Searing Blaze (20-26%), Kalitas (about 30%), Admonition Angel (25-45%), Butcher of Malakir (25-40%), Mind Control in the
  red-blue deck (13%, too few Islands).
- Worked well: Malakir Bloodwitch, Grave Titan, Baneslayer Angel, Mind Control in decks with real blue, Pilgrim's Eye,
  Cultivate, Urge to Feed, Elvish Archdruid.
- Did badly: Everflowing Chalice, Harrow, Explore, Comet Storm, Mordant Dragon, Caustic Crawler, Disfigure, Baloth Woodcrasher,
  Into the Roil in the red deck, Smother in the white-black deck (too few Swamps).
- The first Advanced, Expert and Champion lists were no stronger than the level below (50.7 / 50.7 / 53%). Grave Robbers,
  Kor Equipment, Landfall Ramp and Spellslinger Burn were the weak ones at the top.
- The Champion Spellslinger Burn replaces Comet Storm with Obsidian Fireheart as its signature, the only archetype to change
  signature at that level.
- Allies and Vampire Horde are the strongest archetypes at most levels; Kor Equipment and Landfall Ramp are the weakest at the
  top, at about 50%.
