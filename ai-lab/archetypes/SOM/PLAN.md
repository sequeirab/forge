# Scars of Mirrodin stage: plan

Fifth stage, after M11, Zendikar, Worldwake and Rise of the Eldrazi. Same process as `ai-lab/archetypes/ROE/`.
Status: roster approved 2026-12-30 (Grave Robbers stays, no Infect); finished 2026-12-31, results in
`README.md`. The decks came out about as strong as the Rise of the Eldrazi ones (48-55% against them), at the low end of the
50-58% goal or just below it.

## Decisions (approved)

- **Card pool**: Scars of Mirrodin (SOM), Rise of the Eldrazi, Worldwake, Zendikar and Magic 2011: 1,054 different
  non-basic cards, 229 of them from SOM (no reprints).
- **Scars share**: at least half of each deck's non-land cards, as in the Zendikar and Rise of the Eldrazi stages. Seven
  test decks were played both ways: half won 50% on average, a third won 55%, a difference within chance.
- **Size**: 10 decks per level, 60 in total. Level rules (colors, rares, mythics) unchanged.
- **Strength**: win about 50-58% against the Rise of the Eldrazi decks of the same level (same AI on both sides). The goal
  was 55-60% before; it is lower because the Scars commons and uncommons are weaker than the Rise of the Eldrazi ones.
- **Ladder**: every step 60-75%, starting from the Rise of the Eldrazi AI settings (Champion at 20 life, 8-card hand).

## Roster

Each color has two Beginner archetypes; each of the ten color pairs is used once from Amateur on.

| Archetype | Beginner | Amateur and up | Plan | Signature ideas (Beginner / middle levels / top) | Status |
|---|---|---|---|---|---|
| Steel Legion | W | R-W | Cheap artifact creatures attack early, Tempered Steel makes them all bigger | Tempered Steel / Tempered Steel / four Tempered Steel | new, replaces Level Up |
| Attrition | W | W-B | Remove every threat, then win with fliers and creatures that come back | Sunblast Angel / Carnifex Demon / Grave Titan | new, replaces Lifegain |
| Beasts | G | G-W | Mana creatures into big green bodies, white removal holds the ground | Engulfing Slagwurm / Engulfing Slagwurm / Avenger of Zendikar | new, replaces Umbra Auras |
| Stampede | R | R-G | Big attackers that are hard to block, burn clears the way | Hoard-Smelter Dragon / Precursor Golem / Inferno Titan | new, replaces Eldrazi Ramp |
| Contagion | U | U-B | -1/-1 counters shrink the enemy team, Mind Control takes the best creature | Contagion Engine / Carnifex Demon / Wurmcoil Engine | new, replaces Evasion Tempo |
| Big Machines | G | G-U | Mana Myr pay for huge artifact creatures | Precursor Golem / Steel Hellkite / Wurmcoil Engine | was Big Mana, upgraded |
| Skies | U | W-U | Fliers behind cheap removal | Argent Sphinx / Steel Hellkite / Linvala, Keeper of Silence | upgraded |
| Vampire Horde | B | B-R | Tribal aggro with the best cheap removal | Drana, Kalastria Bloodchief / Drana / Nirkana Revenant | upgraded |
| Grave Robbers | B | B-G | Attrition midrange, the best creatures come back | Carnifex Demon / Steel Hellkite / Vengevine | upgraded |
| Spellslinger Burn | R | U-R | Burn removes the blockers, a few hard hitters finish | Kuldotha Phoenix / Precursor Golem / Inferno Titan | upgraded |

SOM has almost no Auras, lifegain, level-up creatures or Eldrazi, so those archetypes leave.

### Left out: Infect

Infect (win with ten poison counters) is the best-known Scars theme, but it is not in the proposed roster:

- Black-green Infect won 38-45% in four Amateur tests and 32% at Champion.
- The look-ahead AI, used from Intermediate up, ignores poison: its position score (`GameStateEvaluator`,
  `RolloutAttackPlanner`) counts life totals only. Two control decks gained about 30 points each when it played them;
  Infect gained nothing (table below).

To include it later, Infect would replace Grave Robbers as the black-green deck, and the ladder AIs would need an opt-in poison
setting (stock AI unchanged). Decision: wait for the next two sets, Mirrodin Besieged and New Phyrexia, which
add more Infect cards.

## Can Forge's AI play Scars of Mirrodin?

Throwaway decks (untuned, stock AI on both sides, 40 games each, about +-15%) against the Rise of the Eldrazi decks of the
same level. Lists with at least half Scars cards, unless noted; several numbers are different versions or repeats, in the
order played:

| Amateur test deck | Wins | | Beginner test deck | Wins |
|---|---|---|---|---|
| Vampire Horde B-R | 60% | | Attrition W | 60% |
| Grave Robbers B-G | 58% | | Stampede G | 58% |
| Attrition W-B | 38%, 58% (a third: 65%) | | Vampire Horde B | 48% |
| Contagion U-B | 35%, 62% (a third: 80%) | | Steel Legion W | 45% |
| Beasts G-W | 55% (a third: 42%) | | Skies U | 42% |
| Stampede R-G | 42%, 35%, 32% (same list), 52% | | Contagion B | 38% |
| Big Machines G-U | 22%, 50% (a third: 68%) | | Big Machines G | 38% |
| Skies W-U | 25%, 50%, 28% (same list), 50% (a third: 48%) | | Stampede R | 15%, 38% |
| Steel Legion R-W | 45% | | Burn R | 30% |
| Spellslinger Burn U-R | 25%, 42% (a third: 60%) | | | |

| Champion test deck | Wins |
|---|---|
| Steel Legion W | 58% |
| Steel Legion R-W | 52% |
| Contagion U-B, Big Machines G-U | 40% each |
| Infect B-G | 32% |

Rejected at Amateur: Equipment R-W 32%, 35% (a third: 22%), Scrap Heap B-R 28%, Firepower R-W 25%, Steel Legion W-U 25% and
W-B 18%, Elves G-W 20%. Rejected at Beginner: Equipment W 50% (no strong two-color version), Infect B 42% and G 20%, Elves
G 30%, Scrap Heap R 22%, Myr Machines U 18%. Not tested: Beginner Contagion U, Beasts G and Grave Robbers B.

Look-ahead AI (`LadderAdvanced60`) playing the test deck against the Amateur decks with the Amateur AI:

| Amateur deck | Stock AI on both sides (80 games) | Look-ahead AI |
|---|---|---|
| Skies W-U | 39% | 72% (40 games) |
| Stampede R-G | 34% | 60% (40 games) |
| Infect B-G | 43% | 44% (80 games) |

Its AI never casts Moriok Replica, Neurok Replica, Culling Dais, Mindslaver, Memoricide, Oxidda Daredevil, Twisted Image
and Venser, the Sojourner; Turn to Slag and Kuldotha Rebirth are not marked but were cast in 0-10% of the games they were
drawn in. None of these is used. Sunblast Angel, Razor Hippogriff and Myr Battlesphere are cast late or rarely.

## Risks

- Red is the weakest Beginner color (Burn 30%, Stampede 38%): both decks need stronger older cards in their other half.
- Steel Legion is average at Amateur and good at Champion, so its middle levels need care to rise evenly.
- The Champion samples are mostly below 50%: the top decks need more than Scars mythics to match the Rise of the Eldrazi ones.
- The tested lists were picked after seeing results, so the best numbers above are probably a little lucky.

## Measurements

1. Stage check: each level's decks vs the Rise of the Eldrazi decks of the same level, target 50-58%.
2. Deck ladder: each level's decks vs the level below, same AI on both sides, every step above 50%.
3. AI + deck ladder: each level with its own AI vs the level below, every step 60-75%.

The raw test results and test deck lists are in `ai-lab/results-som/spike/` (`lookahead-ai.csv`: decks a and b are the same
Infect list, c is Skies, d is Stampede).
