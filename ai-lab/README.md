# AI lab: making Forge's AI stronger

Goal: an opponent AI that beats Forge's stock AI (`Default` profile) **80%+ of games** in mirror matches
(same deck on both sides), so it can be the "Hard"/"Boss" level of a Duel Links-style Magic game.
Grinding auto-play keeps using the stock AI (fast); this work is about the strong end.

## What was measured so far (local Windows runs, 2026-12-18)

- Stock knobs do nothing measurable: every shipped `.ai` profile and the `hybrid`/`full` simulation modes
  landed 38-65% vs Default (40 games each, ±15%); Default vs itself showed 65%, i.e. noise.
- Starting life is a weak dial (6 vs 20 life still won ~30%).
- **Lookahead attacks (`Rollout` profile): 143-97 = 60% ±6% vs Default** over 240 seat-balanced games
  on Samut / Sorin / Gideon (`result_rollout_attacks_local.csv`). 38% of attack decisions changed, about 4 s per
  decision with 10 JVMs in parallel.
- Blocks, spells and peek profiles were measured in the cloud: see Cloud results below.

## Cloud results (Linux, 4 vCPU Xeon 2.3 GHz, 2026-12-19)

All runs: mirror matches vs `Default` on Samut / Sorin / Gideon, seats swapped every other 5-game job, no
undecided games. Win % is with a 95% margin. ms/decision is the planner's own time per decision during the
run. 4-6 JVMs shared 4 cores, so it is only roughly comparable between rows. Timed on a quiet machine
(3 JVMs on 4 cores): **RolloutAll 2.6 s, BossShuffle 1.9 s per decision, about 18 decisions a game**
(roughly 40 s of thinking per game).

**Bottom line: 80% was not reached by fair play.** The best fair profile, `RolloutAll` (attack, block and
spell lookahead), wins **65% ±6%** (fresh 240-game confirmation). Pooled over all 840 games of the
equivalent spell-lookahead profiles it wins 66% ±3%. Adding a mana-smoothing cheat (`BossShuffle`) gives
**78% ±5%** (fresh 240) / 77% ±4% (pooled 360), at the 80% target's margin. Without lookahead the same
base wins 48% ±6%, so the lookahead is worth about +17 points.

| Profile | Games | Win % | ms/dec | What changed |
|---|---|---|---|---|
| CtlEnumBase | 240 | 48% ±6% | - | control: no lookahead, enum-default base that the Rollout* profiles sit on |
| RolloutBlock | 60 | 57% ±13% | 5357 | blocks only |
| RolloutBoth | 240 | 61% ±6% | 3649 | attacks + blocks (same as the local attacks-only 60%) |
| RolloutPeek | 120 | 61% ±9% | 3779 | RolloutBoth + peek cheat: no gain |
| RolloutAll_prefix | 120 | 59% ±9% | 2406 | + spells, before the fix below |
| *screens: RolloutBoth plus one change* | | | | |
| ScrSamp8 | 120 | 53% ±9% | 8805 | 8 samples instead of 4 |
| ScrEnum4 | 120 | 57% ±9% | 4548 | every attacker subset when ≤4 can attack |
| ScrHor2 | 120 | 58% ±9% | 4812 | horizon two full turns |
| ScrPW | 120 | 63% ±9% | 3909 | planeswalkers as attack targets |
| ScrLife20 | 120 | 65% ±9% | 3049 | life-difference weight 20 |
| CmbLife40 | 120 | 53% ±9% | 2922 | life-difference weight 40 |
| ScrDBase | 120 | 52% ±9% | 3074 | same lookahead on a `Default.ai` base |
| *spell lookahead, with the fix* | | | | |
| RolloutAllFix | 120 | 70% ±8% | 2430 | RolloutAll after "keep the stock play when it cannot be simulated" |
| **RolloutAll_confirm** | **240** | **65% ±6%** | 2943 | **fresh confirmation of RolloutAll** |
| AllAlt4 | 120 | 57% ±9% | 3258 | 4 spell alternatives instead of 2 |
| CmbAllLife20 | 120 | 66% ±8% | 2969 | + life weight 20 |
| AllPW | 120 | 68% ±8% | 3792 | + planeswalker attack targets |
| AllPW_b / AllPW_c | 120 / 120 | 71% / 57% | 3005 / 2114 | two fresh repeats of AllPW: 64% ±6% together |
| *cheats* | | | | |
| BossShuffle | 120 | 74% ±8% | 2685 | RolloutAll + `EXP_CHEAT_SHUFFLE_ALWAYS` (mana-smoothed library) |
| **BossShuffle_confirm** | **240** | **78% ±5%** | 4140 | **fresh confirmation** |

What helped:
- The lookahead itself: +13 points for attacks+blocks, +17 with spells (48% → 61% → 65%).
- Fixing the spell planner: before, when the stock play could not be simulated (about 3% of rollouts, e.g. a
  "+1/+1 counter then fight" card), it always switched to another play. Keeping the stock play there moved
  RolloutAll from 59% to 65-70%.
- The mana-smoothing cheat: about +12 points on top of RolloutAll (65% → 78%). This is Forge's existing
  `cheatShuffle` (two lands in the opening seven, a steady land curve). The new property applies it to one
  profile even when the game's AI-cheat rule is off. In a Duel Links-style game it is a "boss skill", not
  better play.

What did not help (no change beyond noise, several point estimates lower): 8 samples, attacker-subset
enumeration, a two-turn horizon, planeswalker targets (63% and 68% in screens, 64% in the fresh repeat), life
weights 20/40, 4 spell alternatives, peeking at hidden cards, a `Default.ai` base. The one-step lookahead
seems saturated: once the stock AI's own choice is compared with nearby alternatives against an exact model
of the opponent (peek shows hidden information is not the limit), extra width, depth or samples don't change the result.

Noise warning: 120-game screens are ±9%. The two identical AllPW repeats landed 71% and 57%, and RolloutAll's
70% screen confirmed at 65%. Treat single screens as "large effect or not", and confirm with fresh games.

Ideas not tried: lookahead for instant-speed plays and targets (the spell planner only runs in its own main phase
with an empty stack, and never varies a spell's targets); using the improved policy inside the rollouts (2-level
search, much slower); for the boss tier, other dials (extra opening card, life) on top of BossShuffle.

## Difficulty ladder (cloud, 2026-12-20)

Six levels, each tested **head-to-head against the level below** (mirror decks, seats swapped, 120 games
unless noted). Target: each step wins 60-75%. Luck caps card-game win rates, so 100% is not a goal.
Deck quality, the table's other axis, is not tested here because every match is a mirror. Better
decks would add on top of these AI steps.

| Level | Setup | Step result | ≈ Elo vs level below |
|---|---|---|---|
| ⭐ Beginner | `LadderBeginner`: Default + 30% chance to skip a wanted non-land play, 30% chance to skip a planned attack | Default beats it 75% ±8% | -190 |
| ⭐⭐ Amateur | `Default` (stock Forge AI) | (reference) | 0 |
| ⭐⭐⭐ Intermediate | `RolloutBoth`: lookahead on attacks + blocks | 61% ±6% vs Amateur (240 games) | +80 |
| ⭐⭐⭐⭐ Advanced | `RolloutAll`: lookahead on attacks + blocks + main-phase spells | 62% ±9% vs Intermediate | +85 |
| ⭐⭐⭐⭐⭐ Expert | `LadderExpert75`: RolloutAll + mana-smoothed shuffle on 75% of shuffles (cheat) | 69% ±8% vs Advanced | +140 |
| 💀 Champion | `BossShuffle` (RolloutAll + full mana smoothing) + **8-card opening hand** (game setting) | 72% ±8% vs Expert (65% ±9% vs a full-smoothing Expert) | +165 |

Roughly 650 Elo from Beginner to Champion, in fairly even steps. Against `Default` the levels score about
25%, 50%, 61%, 65%, ~75% and ~87-91%.

Dials tried for the top two steps:
- Full mana smoothing beats Advanced 78% ±7% (a bit above the band); smoothing half the shuffles gives only
  52% ±9%; 75% of shuffles gives 69% ±8%.
- **Extra life does not separate equals.** BossShuffle at 25 life beats Default 91% ±5%, but beats BossShuffle
  at 20 life only 52% ±9%. An extra opening card does separate them: 65% ±9%. Against Default, +1 card,
  +5 life and +10 life are all about the same (87%, 91%, 88%).
- Every step is inside the 60-75% target (`result_cloud_Ladder_ChampionHand8_vs_Expert75.csv` for the last one).

How to set them up in the game: the profiles are AI-profile names. The Champion's extra card is
`RegisteredPlayer.setStartingHand(8)` (this also raises its maximum hand size to 8). Starting life is
`setStartingLife`. In A/B tests: `sim -life L1 L2 -hand H1 H2` per player, or `ab_test.py --boss-life N --boss-hand N`
for the profile under test. New off-by-default properties: `EXP_BLUNDER_PLAY_CHANCE`, `EXP_BLUNDER_ATTACK_CHANCE`
(weakening, in percent; no random draw is taken when 0) and `EXP_CHEAT_SHUFFLE_CHANCE` (percent of shuffles
smoothed when `EXP_CHEAT_SHUFFLE_ALWAYS` is on).

Head-to-head files: `result_cloud_LadderBeginner_vs_Default*.csv`, `result_cloud_Ladder_*.csv`; boss screens vs
Default: `result_cloud_BossShuffle_{life25,hand8,life30}.csv`.

## M11 card pool and the random deck generator

Forge ships only five M11-only decks: the intro packs Blades of Victory, Breath of Fire, Power of Prophecy,
Reign of Vampirism and Stampede of Beasts (`forge-gui/res/quest/precons/`); they are the gauntlet the deck
ratings use. Every other Forge deck mixes in other sets. M11 has 40 cards per color (20 common, 9 uncommon,
11 rare/mythic), 22 colorless artifacts and 7 lands: enough for 60-card decks, though mono-color commons decks
can only draw on 20 cards.

A first batch of 30 randomly generated M11 decks (no plan, picked by draft rankings) was replaced by the
archetype decks below and deleted; its ratings are kept in `result_decks_M11_rating.csv` for reference.
The generator itself stays available for quick decks from other sets (`forge.jar decklab gen`, run from
`forge-gui/`): every card of the set in the allowed rarities with a random number of copies, then Forge's
sealed builder picks the best cards by the set's draft rankings in the forced colors
(`LimitedDeckBuilder.setDeckSize(60, 24)`; its 40-card default is unchanged):

```bash
cd forge-gui
java -Djava.awt.headless=true -jar ../forge-gui-desktop/target/forge.jar decklab gen set=M11 size=60 lands=24 \
  out=OUTDIR count=10 prefix="M11 Test" rarity=CU copies=1-4 colors=pairs
```

Options: `rarity` (C, CU, CUR), `copies` (random copies per card), `drop` (leave out each color's N best-ranked
cards), `colors` (W/U/B/R/G, a pair like WU, `pairs` to cycle through all ten, or `auto`), `boosters=N` (build
from N opened boosters instead). Rate decks against a gauntlet with
`python3 ai-lab/rate_decks.py GAMES_PER_SEAT WORKERS GAUNTLET_DIR out.csv DECKS...` and summarize with
`python3 ai-lab/deck_report.py out.csv`.

## M11 archetype decks

`ai-lab/archetypes/M11/` holds 10 archetype templates (a plan, a signature card, and a card list for each of
the six levels); `python3 ai-lab/build_archetype_decks.py` checks the level rules and writes the 60 decks to
`ai-lab/npc-decks/M11-archetypes/`. See `ai-lab/archetypes/M11/README.md` for the deck anatomy, rules and ratings.

## M11 levels with their own decks (AI + deck, head-to-head)

The complete M11 stage. Each level plays its own AI with its own archetype decks
(`ai-lab/npc-decks/M11-archetypes/`); every deck of a level meets every deck of the level below, seats
swapped. Target: each step 60-75%.

| Level | AI profile | Decks |
|---|---|---|
| Beginner | `LadderBeginner15`: stock AI, skips 15% of wanted plays and planned attacks | 1-Beginner |
| Amateur | `LadderAmateur`: stock AI plus the eight cards from "Cards Forge's AI refuses to play" below | 2-Amateur |
| Intermediate | `LadderIntermediate`: `RolloutBoth` (lookahead on attacks and blocks) with the same cards | 3-Intermediate |
| Advanced | `LadderAdvanced60`: lookahead on attacks, blocks and spells + mana smoothing on 60% of shuffles | 4-Advanced |
| Expert | `LadderExpert100`: the same + mana smoothing on every shuffle | 5-Expert |
| Champion | `LadderExpert100` + an 8-card opening hand (game setting) | 6-Champion |

| Step | Higher level | Lower level | Higher level wins | Before the card fix | Games |
|---|---|---|---|---|---|
| Amateur over Beginner | `LadderAmateur` + Amateur decks | `LadderBeginner15` + Beginner decks | **65% ±5%** | 74% | 400 |
| Intermediate over Amateur | `LadderIntermediate` + Intermediate decks | `LadderAmateur` + Amateur decks | **66.5% ±5%** | 67% | 400 |
| Advanced over Intermediate | `LadderAdvanced60` + Advanced decks | `LadderIntermediate` + Intermediate decks | **66.5% ±5%** | 68% | 400 |
| Expert over Advanced | `LadderExpert100` + Expert decks | `LadderAdvanced60` + Advanced decks | **63.5% ±5%** | 63% | 400 |
| Champion over Expert | `LadderExpert100` + 8-card hand + Champion decks | `LadderExpert100` + Expert decks | **66.5% ±7%** | 67% | 200 |

All five steps are inside the band. Files: `result_ladder_M11_playable_*.csv`. After the card fix, Amateur over
Beginner was replayed in full; in the other steps only the pairings with a changed deck (Vampire Horde, Amateur
Aura Voltron) were replayed and the rest kept. How it got there (numbers from before the card fix):
- Beginner uses the 15% mistake rate: with decks, the 30% version (`LadderBeginner`) gave 80%.
- Advanced with plain `RolloutAll` beat Intermediate only 58% ±5% (400 games, `result_ladder_M11_Advanced_vs_Intermediate.csv`);
  stronger Advanced decks would have made Expert's decks no better than Advanced's, so Advanced got the
  first step of the cheat ramp instead: mana smoothing on 60% of shuffles (68%).
- Expert at 75% or 90% smoothing then beat that Advanced only 60% / 54% (200 games each): partial
  smoothing differences are too small once both sides smooth. Full smoothing gives 63% over 400 games.
- The Champion's extra opening card is `RegisteredPlayer.setStartingHand(8)` (also raises its maximum hand
  size to 8); `decklab rate` takes it as `LadderExpert100+hand=8`. (The runs used the `BossShuffle`
  profile, which has the same settings as `LadderExpert100`.)
- Deck and AI gaps do not simply add up; the decks alone give 54-60% per top step (stock AI on both sides,
  `result_decks_M11_h2h_*.csv`).

Decks alone also rise at every level: 49% / 62% / 68% against the M11 intro packs for Beginner /
Amateur / Intermediate, then Advanced beats Intermediate decks 60%, Expert beats Advanced 54% and
Champion beats Expert 54% (stock AI on both sides). See `ai-lab/archetypes/M11/README.md`.

## Zendikar + M11 levels

The second stage, 60 more decks (`ai-lab/npc-decks/ZEN-M11-archetypes/`). Its ladder is 71.5 / 63 / 62.5 / 63.5 / 70.5%
from Amateur over Beginner to Champion over Expert. Roster, AI per level, ratings and tuning notes:
`ai-lab/archetypes/ZEN-M11/README.md`.

## Worldwake + Zendikar + M11 levels

The third stage, 60 more decks (`ai-lab/npc-decks/WWK-archetypes/`), with the Zendikar AI settings, except that Champion
starts at 20 life instead of 24. Its ladder is 69.5 / 61 / 64 / 65 / 67% from Amateur over Beginner to Champion over Expert. Roster, ratings and tuning notes:
`ai-lab/archetypes/WWK/README.md`.

## Rise of the Eldrazi + Worldwake + Zendikar + M11 levels

The fourth stage, 60 more decks (`ai-lab/npc-decks/ROE-archetypes/`), with the Worldwake AI settings. Its ladder is
69.5 / 67 / 62.8 / 61.8 / 68.3% from Amateur over Beginner to Champion over Expert. Roster, ratings and tuning notes:
`ai-lab/archetypes/ROE/README.md`.

## Scars of Mirrodin + Rise of the Eldrazi + Worldwake + Zendikar + M11 levels

The fifth stage, 60 more decks (`ai-lab/npc-decks/SOM-archetypes/`), with the Rise of the Eldrazi AI settings. Its ladder is
67.8 / 64 / 63.5 / 64.2 / 63.5% from Amateur over Beginner to Champion over Expert. Roster, ratings and tuning notes:
`ai-lab/archetypes/SOM/README.md`.

## Cards Forge's AI refuses to play

Forge drops every card marked `AI:RemoveDeck:All` from its AI's options, so an NPC never casts one: it is a dead
card in the deck (0 casts of Viscera Seer, Diminish and Alluring Siren in 20 games). The profile property
`EXP_PLAY_FLAGGED_CARDS` (card names separated by `;`, empty by default) lists the ones a profile may play anyway.
All ladder profiles in use list the same eight; `LadderAmateur` is `Default` plus that list, `LadderIntermediate`
is `RolloutBoth` plus that list.

| Card | How the AI plays it | In test games |
|---|---|---|
| Viscera Seer | sacrifices only creatures that are about to die (`AILogic$ SacDoomed`) | 31 casts in 30 games |
| Alluring Siren | lures a creature into a losing fight (`ForceBadAttack`) | 18 of 21 lured creatures died |
| Incite | the same | 3 casts, the target survived each time |
| Diminish | after blocks, to win a fight or survive lethal damage (`ShrinkInCombat`) | 18 of 31 targets died |
| Primal Cocoon | the creature stays home until it has 3 counters (`SVar:AIHoldAttacker:3`) | about 2 counters per cast |
| Vengeful Archon | as a 7/7 flier; the prevention ability is not used | 5 casts |
| Vampire Lacerator, Kor Outfitter | normal casting logic; in no deck | unit test only |

Chandra Ablaze is not supported. Tests: `forge-gui-desktop/src/test/java/forge/ai/FlaggedCardsAiTest.java`.
Stock AI is unchanged: seeded `Default` games give identical logs on the old and new builds.

## How the lookahead works

`forge-ai/src/main/java/forge/ai/simulation/RolloutAttackPlanner.java`, switched on by profile properties
(`AiProps.EXP_ROLLOUT_*`; stock AI unchanged when they are off):

- **Attacks** (hook in `AiController.declareAttackers`): candidates = stock plan, no attack, all-in, stock plan
  minus one attacker / plus one attacker (max 10).
- **Blocks** (hook in `AiController.declareBlockersFor`): stock blocks, no blocks, minus one block, plus one
  new block (biggest attackers first, max 12).
- **Spells** (hook at the end of `AiController.chooseSpellAbilityToPlay`, own main phase, empty stack): the
  stock play, up to N other plays the stock AI would also accept, and passing. Uses `GameSimulator` to cast on
  the copy.
- Each candidate is played `EXP_ROLLOUT_ATTACK_SAMPLES` times on a `GameCopier` copy, forward through the end of the
  next turn with the stock AI on both sides, then scored by `GameStateEvaluator` (win/loss = ±20000). Best mean
  wins; it must beat the stock choice by `EXP_ROLLOUT_ATTACK_MARGIN`. If the stock choice itself cannot be
  simulated (some spells fail in `GameSimulator`), the stock choice is kept (before the cloud run the planner
  then always switched away from it).
- Options added in the cloud run (all off by default): `EXP_ROLLOUT_HORIZON` (turns to play forward, 1 = through
  the next turn), `EXP_ROLLOUT_ENUMERATE_MAX` (try every attacker subset when at most this many can attack),
  `EXP_ROLLOUT_PW_TARGETS` (also try attacks at the opponent's planeswalkers), `EXP_ROLLOUT_LIFE_WEIGHT` (extra score
  per point of life difference; the stock evaluator gives 2 a point against ~140 for a 2/2),
  `EXP_ROLLOUT_SPELL_SAME_CARD` (spell lookahead also compares other abilities of the same permanent; not measured)
  and the cheat `EXP_CHEAT_SHUFFLE_ALWAYS` (Forge's mana-smoothing shuffle for this AI even when the game's AI-cheat
  rule is off).
- Hidden information: each copy reshuffles opponents' hand+library (and own library). `EXP_ROLLOUT_PEEK=true`
  skips that (the AI cheats by seeing the real hand and draws).
- `PhaseHandler.simBeginCurrentPhase()` / `simResumePriority()` let a copy continue like a normal game.
- `-Drollout.debug=true` prints every decision's candidates and scores.

Profiles in `forge-gui/res/ai/`: `Rollout` (attacks), `RolloutBlock`, `RolloutBoth` (attacks+blocks),
`RolloutPeek` (attacks+blocks, cheating), `RolloutSpell`, `RolloutAll` (attacks+blocks+spells), and the cloud-run
experiments `Scr*`, `Cmb*`, `All*`, `CtlEnumBase` and `BossShuffle` (each file's first line says what it is; they can be
deleted once no longer needed, since every profile shows up in Forge's AI profile list).
Note: a profile only lists what it changes and everything else falls back to the `AiProps` enum defaults, not to
`Default.ai` (they differ in 25 properties). The `CtlEnumBase` control (enum defaults, no lookahead) measured 48% ±6%
vs Default, so the enum base is not stronger by itself. `ai-lab/make_profile.py` writes a profile as `Default.ai` plus
overrides if that is wanted (`ScrDBase` measured 52% ±9%, vs 61% for the same lookahead on the enum base).
**Every `.ai` file is loaded at start-up and an unknown property crashes the JVM**: never add a profile with a new
property while a test using an older jar is running.

## Build and run

```bash
mvn -q -B -pl forge-gui-desktop -am install -DskipTests -Dcheckstyle.skip=true
cp forge-gui-desktop/target/forge-gui-desktop-*-jar-with-dependencies.jar forge-gui-desktop/target/forge.jar
python3 ai-lab/ab_test.py RolloutBoth Default 80 8 ai-lab/result_both.csv      # 80 games per deck x 3 decks
python3 ai-lab/summarize.py ai-lab/result_both.csv
```

For long runs, freeze the jar and `res/` first so that rebuilding or adding profiles cannot break running JVMs:
`ai-lab/snapshot.sh /some/dir` then `FORGE_JAR=/some/dir/forge.jar FORGE_CWD=/some/dir python3 ai-lab/ab_test.py ...`.
`ai-lab/table.py result*.csv` prints README table rows.

Linux (cloud) notes: Java 21 and Maven 3 worked as-is; `-Djava.awt.headless=true` is all `sim` needs, and decks go to
`~/.forge/decks/constructed` (the script copies them). `sim` stops any game after 120 s and scores it a draw that the
tally skips; `ab_test.py` now passes `-c 1800`. A JVM uses about 1.1-1.3 GB; on 4 cores, 4 workers.

Single game with decisions printed:
`cd forge-gui && java -Djava.awt.headless=true -Drollout.debug=true -jar ../forge-gui-desktop/target/forge.jar sim -d "WAR 31 Sorin Vengeful.dck" "WAR 31 Sorin Vengeful.dck" -a RolloutBoth Default -n 1 -q`
(decks must already be in `~/.forge/decks/constructed`; `ab_test.py` copies them there).

Statistics: n games at win rate p has a 95% margin of about ±1.96·sqrt(p(1-p)/n): 240 games → ±6%.
Always swap seats (the script does) and use 3+ decks.
