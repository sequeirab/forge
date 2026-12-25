# Rise of the Eldrazi + Worldwake + Zendikar + M11 NPC decks

The fourth stage: decks built from every card printed in Rise of the Eldrazi (ROE), Worldwake (WWK), Zendikar (ZEN) or
Magic 2011 (M11), at least half of each deck's non-land cards from Rise of the Eldrazi. Same six levels, rules and AI
settings as the Worldwake stage (`ai-lab/archetypes/WWK/README.md`). The plan and the decisions behind it are in `PLAN.md`;
each archetype's plan and signature cards are at the top of its template in this folder.

Build: `python3 ai-lab/build_archetype_decks.py ROE` (checks the level rules and the Rise of the Eldrazi share, writes
`ai-lab/npc-decks/ROE-archetypes/`). Results: `ai-lab/results-roe/`.

## Roster

| Archetype | Beginner | Amateur to Champion | Plan | Signatures |
|---|---|---|---|---|
| Eldrazi Ramp | R | R-G | Eldrazi Spawn tokens pay for giant Eldrazi early | Spawnsire of Ulamog / It That Betrays / Kozilek, Butcher of Truth |
| Level Up | W | R-W | Cheap creatures turn spare mana into size; burn clears the way | Student of Warfare / Lord of Shatterskull Pass / Transcendent Master |
| Umbra Auras | G | G-W | One creature grows huge, its Umbras save it from removal | Kazandu Tuskcaller / Kor Spiritdancer / Eldrazi Conscription |
| Lifegain | W | W-B | Every creature gains life, Ajani's Pridemate grows | Serra Ascendant / Felidar Sovereign |
| Big Mana | G | G-U | Spare mana makes every card better; Mind Control buys time | Wolfbriar Elemental / Sphinx of Jwar Isle / Sphinx of Magosi |
| Skies | U | W-U | Fliers that level up, Angels finish | Coralhelm Commander / Deathless Angel / Linvala, Keeper of Silence |
| Evasion Tempo | U | U-B | Unblockable and flying attackers behind cheap removal | Sphinx of Magosi / Thada Adel, Acquisitor / Jace, the Mind Sculptor |
| Vampire Horde | B | B-R | Tribal aggro | Drana, Kalastria Bloodchief / Nirkana Revenant |
| Grave Robbers | B | B-G | Attrition midrange, the best creatures come back | Consuming Vapors / Pestilence Demon / Vengevine |
| Spellslinger Burn | R | U-R | Burn that casts itself twice, a big finisher | Conquering Manticore / Inferno Titan |

## Ladder: each level's AI and decks against the level below

Target: each step 60-75%. Every deck of a level plays every deck of the level below, seats swapped.

| Step | AI of the higher level | Higher level wins | Games | File in `results-roe/ai/` |
|---|---|---|---|---|
| Amateur over Beginner (`LadderBeginner15`) | `LadderAmateur` | **69.5% ±5%** | 400 | `ai_2-Amateur_final_beginner_side.csv` |
| Intermediate over Amateur | `LadderIntermediate20` | **67% ±5%** | 400 | `ai_3-Intermediate.csv` |
| Advanced over Intermediate | `LadderAdvanced60` | **62.8% ±5%** | 400 | `ai_4-Advanced.csv` |
| Expert over Advanced | `LadderExpert100`, 24 life | **61.8% ±5%** | 400 | `ai_5-Expert.csv` |
| Champion over Expert | `LadderExpert100`, 20 life, 8-card opening hand | **68.3% ±5%** | 400 | `ai_6-Champion_a.csv`, `ai_6-Champion_b.csv` |

Every step is inside the band. The Amateur file lists the Beginner decks as the rated side (they win 30.5%). With the first
Beginner decks Amateur won 75.2% (`ai_2-Amateur.csv`), and a light touch-up changed nothing (75.5%, `ai_2-Amateur_r5.csv`).

## Ratings (stock AI on both sides)

| | Beginner | Amateur | Intermediate | Advanced | Expert | Champion |
|---|---|---|---|---|---|---|
| vs the Worldwake decks of the same level (target 55-60%) | 61.5% ±5% | 64.2% ±5% | 58.5% ±5% | 55% ±5% | 54.5% ±5% | 51.8% ±5% |
| vs this stage's level below (target above 50%) | - | 57.2% ±5% | 53.2% ±5% | 51.8% ±5% | 54.2% ±5% | 57.5% ±5% |

400 games per cell. Files: `r6/` for Beginner and Amateur, `r4/` for the rest. `r1/` to `r3/` are earlier versions of the decks,
`spike/` the throwaway decks from the plan. Amateur is somewhat above the 55-60% target and was left alone, because its ladder
steps on both sides are inside the band; Champion is below it.

## Tuning notes

- The biggest Eldrazi are hard for the AI: Ulamog was cast 13-21% of the times it was drawn and It That Betrays 13-25%.
  Kozilek was cast almost half the time and won games, so it replaced Ulamog as the top signature of Eldrazi Ramp.
- Two-color decks need at least 7 lands of the second color for its key cards (Domestication in Spellslinger Burn, Sea Gate
  Oracle).
- Worked well: Baneslayer Angel, Emeria Angel, Inferno Titan, Grave Titan, Consuming Vapors, Drana, Bear Umbra, Vengevine,
  Flame Slash.
- Did badly: Ulamog, Kabira Vindicator in Skies, Plated Geopede at the top levels.
- It That Betrays is still the Intermediate and Advanced signature of Eldrazi Ramp, so that deck seldom shows it.
- Beginner decks: Big Mana, Evasion Tempo, Level Up, Lifegain and Skies won only 17% against the Amateur decks. They were
  full of small creatures. With more removal and up to four strong uncommons (Serra Angel, Mind Control, Air Servant, Leatherback
  Baloth, Pelakka Wurm) they win 29.5%.
- Beating the Worldwake Beginner decks says little about how a Beginner deck does one level up: Lifegain won 63% of the
  first and 18% of the second.
- Strongest archetypes: Evasion Tempo (except at Amateur), Vampire Horde, Big Mana, Grave Robbers. Weakest: Umbra Auras (38-45% against the
  level below with stock AI at Intermediate, Advanced and Champion) and Level Up (38-43% from Intermediate to Expert).
