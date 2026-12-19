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
- Blocks, spells and peek profiles below are built and smoke-tested, **not yet measured** (the local run was cut off).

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
