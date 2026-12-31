# Scars of Mirrodin + Rise of the Eldrazi + Worldwake + Zendikar + M11 NPC decks

The fifth stage: decks built from every card printed in Scars of Mirrodin (SOM), Rise of the Eldrazi (ROE), Worldwake,
Zendikar or Magic 2011, at least half of each deck's non-land cards from Scars of Mirrodin. Same six levels, rules and AI
settings as the Rise of the Eldrazi stage (`ai-lab/archetypes/ROE/README.md`). The plan and the decisions behind it, also why
there is no Infect deck, are in `PLAN.md`; each archetype's plan and signature cards are at the top of its template in this
folder.

Build: `python3 ai-lab/build_archetype_decks.py SOM` (checks the level rules and the Scars of Mirrodin share, writes
`ai-lab/npc-decks/SOM-archetypes/`). Results: `ai-lab/results-som/`.

## Roster

| Archetype | Beginner | Amateur to Champion | Plan | Signatures |
|---|---|---|---|---|
| Steel Legion | W | R-W | Cheap artifact creatures attack early, Tempered Steel makes them all bigger | Tempered Steel |
| Attrition | W | W-B | Remove every threat, then win with creatures that do two jobs and fliers | Sunblast Angel / Carnifex Demon / Grave Titan |
| Beasts | G | G-W | Mana creatures into huge bodies, white removal holds the ground | Engulfing Slagwurm / Avenger of Zendikar |
| Stampede | R | R-G | Big attackers that are hard to block, burn clears the way | Hoard-Smelter Dragon / Precursor Golem / Inferno Titan |
| Contagion | U | U-B | -1/-1 counters shrink the enemy team, Mind Control takes the best creature | Contagion Engine / Carnifex Demon / Wurmcoil Engine |
| Big Machines | G | G-U | Mana Myr pay for huge artifact creatures | Precursor Golem / Steel Hellkite / Wurmcoil Engine |
| Skies | U | W-U | Fliers behind cheap removal, Dragons and Angels finish | Argent Sphinx / Steel Hellkite / Linvala, Keeper of Silence |
| Vampire Horde | B | B-R | Tribal aggro with the best cheap removal | Drana, Kalastria Bloodchief / Nirkana Revenant |
| Grave Robbers | B | B-G | Attrition midrange, the best creatures come back | Carnifex Demon / Steel Hellkite / Vengevine |
| Spellslinger Burn | R | U-R | Burn removes the blockers, a few hard hitters finish | Kuldotha Phoenix / Precursor Golem / Inferno Titan |

## Ladder: each level's AI and decks against the level below

Target: each step 60-75%. Every deck of a level plays every deck of the level below, seats swapped.

| Step | AI of the higher level | Higher level wins | Games | Files in `results-som/ai/` |
|---|---|---|---|---|
| Amateur over Beginner (`LadderBeginner15`) | `LadderAmateur` | **67.8% ±5%** | 400 | `steps-1-3/2-Amateur_*` |
| Intermediate over Amateur | `LadderIntermediate20` | **64% ±5%** | 400 | `steps-1-3/3-Intermediate_*` |
| Advanced over Intermediate | `LadderAdvanced60` | **63.5% ±5%** | 400 | `steps-1-3/4-Advanced_*` |
| Expert over Advanced | `LadderExpert100`, 24 life | **64.2% ±5%** | 400 | `final/5-Expert_*` |
| Champion over Expert | `LadderExpert100`, 20 life, 8-card opening hand | **63.5% ±5%** | 400 | `final/6-Champion_*` and part of `old-expert/6-Champion_*` |

Every step is inside the band. With the first version of four Expert decks (Steel Legion, Big Machines, Vampire Horde,
Spellslinger Burn) Expert won 59.2% (`old-expert/5-Expert_*`), so those four were replaced and the whole Expert step was played
again. Champion's 400 games are 256 new ones plus the 144 from `old-expert/` against the six Expert decks that did not
change; the games there against the four replaced decks do not count.

## Ratings (stock AI on both sides)

| | Beginner | Amateur | Intermediate | Advanced | Expert | Champion |
|---|---|---|---|---|---|---|
| vs the Rise of the Eldrazi decks of the same level (target 50-58%) | 50% ±5% | 54.8% ±5% | 48.2% ±5% | 49.2% ±5% | 49.2% ±5% | 47.8% ±5% |
| vs this stage's level below (target above 50%) | - | 58.5% ±5% | 58.5% ±5% | 59.8% ±5% | 55.3% ±3.5% | 56% ±5% |

400 games per cell, 800 for Expert against Advanced (50.5% and 60% in two runs, `r5/ladder_5-Expert*.csv`). Files: `r5/`; `r3/`
for all of Beginner and Advanced, Amateur against Beginner and Champion against Rise of the Eldrazi; `r2/` for Intermediate
against Amateur. `r1/`, the rest of `r2/` and `r3/` are earlier versions of the decks, `r4/` the side-by-side tests of the
Expert decks, `spike/` the throwaway decks from the plan.

So the decks get stronger at every level, but **this stage is about as strong as Rise of the Eldrazi, not stronger**. Three
rounds of changes did not move Champion (49.2, 50 and 47.8%).

## Tuning notes

- Worked well: Precursor Golem, Grave Titan, Mind Control, Consuming Vapors, Engulfing Slagwurm, Etched Champion, Baneslayer
  Angel, Linvala.
- Did badly: Contagion Clasp outside Contagion (Vampires, Burn, Attrition), Student of Warfare in Steel Legion, Arc Trail,
  Arrogant Bloodlord, Koth, Steel Overseer, Alpha Tyrranax.
- Side-by-side tests of 120-240 games per deck promised more than the full step showed. With their own AI, the four replaced
  Expert decks went from 52% to 58% against the Advanced decks (160 games each). The six unchanged ones also went from 64%
  to 68%, so part of the gain from 59.2% to 64.2% is luck.
- The four new Expert decks are harder for Champion: it wins 56% against them and 69% against the other six.
- Strongest with their own AI, against the level below: Big Machines at Amateur and Intermediate (75-80%), Contagion and Stampede at Expert (82-85%), Beasts at Champion (80%). Weakest:
  Attrition from Advanced to Expert (48%).
