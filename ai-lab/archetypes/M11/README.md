# M11 NPC deck archetypes

Each NPC deck follows a plan. The templates in this folder (one file per archetype) list the cards
for each level; `python3 ai-lab/build_archetype_decks.py` checks the rules below and writes Forge decks
to `ai-lab/npc-decks/M11-archetypes/`. Edit a template and re-run to change a deck.

## Anatomy of a good deck (60 cards)

1. **One clear game plan**: how the deck wins (aggro, midrange, control, ramp, synergy/tribal,
   alternate win). Every card should serve it.
2. **A curve that fits the plan**: aggro about 22 lands and mostly 1-3 mana spells; midrange about 24
   lands peaking at 3-4; control and ramp 24-25 lands with expensive finishers.
3. **A role mix**:

   | Role | Aggro | Midrange | Control |
   |---|---|---|---|
   | Creatures / threats | 20-26 | 16-22 | 8-18 (finishers) |
   | Removal / interaction | 4-8 burn or tricks | 6-8 | 10-14 incl. counters |
   | Card advantage | 0-2 | 2-4 | 4-8 |

4. **Consistency**: 4 copies of the cards that define the plan, 3 of solid support, 1-2 of situational
   or expensive cards.
5. **Synergy**: cards that reward each other (a tribe and its lord, lifegain and its payoffs).
6. **No dead cards**: nothing off-plan or often unusable.
7. **A signature card** (marked `*` in the templates): the NPC's "ace", 1 copy at Beginner.

## Level rules

| Level | Colors | Commons | Uncommons | Rares | Mythics |
|---|---|---|---|---|---|
| Beginner | mono | yes | up to 4 copies | exactly 1 (the signature) | none |
| Amateur | two | yes | yes | up to 2 copies | none |
| Intermediate | two | yes | yes | up to 4 copies | up to 1 |
| Advanced | two | yes | yes | up to 6 copies | up to 1 |
| Expert | two | yes | yes | up to 9 copies | up to 2 |
| Champion | two | yes | yes | no limit | no limit |

Rare dual lands (M11's five checklands) do not count toward the rarity budget, so the allied-color
archetypes (Skies, Vampires, Evasion Tempo, Ramp, Voltron) play them from Advanced on.

Beginner decks show their theme but stay loose: two copies of the premium commons at most, more
filler. Amateur has the full common/uncommon package with real multiples; Intermediate adds the
rares, a mythic signature and the best removal. Advanced, Expert and Champion keep each archetype's
plan and upgrade it, so each NPC's deck is recognisably the same plan, only stronger:

- Advanced: the Intermediate list plus more copies of its key rares, one mythic and dual lands.
- Expert: more rares and a second mythic, but one premium removal spell fewer than Advanced/Champion.
- Champion: the Expert list with the full removal suite and extra copies of the archetype's most
  efficient cards.

Lesson from testing: rarity is not strength in Forge's hands. Cheap efficient creatures and removal
beat extra Titans and planeswalkers, which make lists clunky. "More mythics" alone left Champion no
better than Expert (48-51%); the removal step and efficiency upgrades are what separate the top levels.

## Archetypes

Each color has two Beginner archetypes, and each of M11's ten two-color pairs is used once at
Amateur/Intermediate.

| Archetype | Beginner | Amateur to Champion | Plan | Signature (Beg / Am / Int / Adv / Exp / Ch) |
|---|---|---|---|---|
| Control | U | G-U | Counter, bounce and freeze the early threats; ramp (Intermediate/Amateur: green mana) into big finishers and steal the opponent's best creature with Mind Control | Stormtide Leviathan / Conundrum Sphinx / Frost Titan / Frost Titan / Frost Titan / Frost Titan |
| Goblin Rush | R | R-W | Fast aggro | Goblin Chieftain / Goblin Chieftain / Goblin Chieftain / Goblin Chieftain / Goblin Chieftain / Goblin Chieftain |
| Grave Robbers | B | B-G | Attrition midrange | Royal Assassin / Mitotic Slime / Grave Titan / Grave Titan / Grave Titan / Grave Titan |
| Lifegain | W | W-B | Synergy | Serra Ascendant / Serra Ascendant / Ajani Goldmane / Ajani Goldmane / Baneslayer Angel / Baneslayer Angel |
| Ramp Stompy | G | R-G | Accelerate with Llanowar Elves, Sylvan Ranger and Cultivate, then play creatures bigger than anything the opponent has; burn (Amateur/Intermediate) clears blockers | Protean Hydra / Protean Hydra / Inferno Titan / Inferno Titan / Inferno Titan / Inferno Titan |
| Skies | W | W-U | Evasive aggro | Vengeful Archon / Angelic Arbiter / Baneslayer Angel / Baneslayer Angel / Baneslayer Angel / Baneslayer Angel |
| Spellslinger Burn | R | U-R | Burn the opponent's creatures early, then the opponent | Magma Phoenix / Ancient Hellkite / Chandra Nalaar / Chandra Nalaar / Inferno Titan / Inferno Titan |
| Evasion Tempo | U | U-B | Evasive pressure | Merfolk Sovereign / Merfolk Sovereign / Jace Beleren / Jace Beleren / Jace Beleren / Jace Beleren |
| Vampire Horde | B | B-R | Tribal aggro | Captivating Vampire / Captivating Vampire / Liliana Vess / Liliana Vess / Grave Titan / Grave Titan |
| Aura Voltron | G | G-W | Build one creature the opponent can't answer: hexproof Sacred Wolf or protection knights, then stack auras and equipment on it and attack | Overwhelming Stampede / Knight Exemplar / Garruk Wildspeaker / Garruk Wildspeaker / Garruk Wildspeaker / Garruk Wildspeaker |

Mill was dropped after the first rating (15-22% at every level: M11 has too little mill for 60
cards); Evasion Tempo took the blue Beginner slot and the U-B pair.

## Template format

```
Name: Skies
Plan: one or more lines (indent continuation lines)
Signature: free text
Colors: W | WU | WU          (Beginner | Amateur | Intermediate)
Lands: 23 | 22 | 23          (basic lands, split by the spells' colored mana symbols)

[Beginner]
4 Stormfront Pegasus
1 Vengeful Archon *          (* = signature card)
```

## Ratings (stock AI on both sides vs the 5 M11 intro packs)

`ai-lab/result_decks_M11_archetypes.csv`: 80 games per deck for the first three levels (±10% per
deck, ±3% per level), 40 for the top three (±14% per deck, ±4% per level). Against the intro packs
the top levels compress (the intro packs are an easy yardstick by then); the head-to-head ladder tests
in `ai-lab/README.md` measure the real steps.

| Archetype | Beginner | Amateur | Intermediate | Advanced | Expert | Champion |
|---|---|---|---|---|---|---|
| Aura Voltron | 55% | 64% | 72% | 72% | 68% | 80% |
| Control | 46% | 61% | 70% | 78% | 90% | 80% |
| Evasion Tempo | 40% | 69% | 68% | 68% | 78% | 85% |
| Goblin Rush | 54% | 57% | 72% | 80% | 70% | 60% |
| Grave Robbers | 50% | 56% | 57% | 65% | 82% | 70% |
| Lifegain | 51% | 61% | 68% | 75% | 70% | 82% |
| Ramp Stompy | 57% | 62% | 78% | 82% | 80% | 80% |
| Skies | 52% | 61% | 74% | 80% | 72% | 85% |
| Spellslinger Burn | 38% | 65% | 50% | 62% | 72% | 72% |
| Vampire Horde | 50% | 59% | 74% | 80% | 80% | 78% |
| **Level average** | **49%** | **62%** | **68%** | **74%** | **76%** | **77%** |

Targets were Beginner 40-50%, Amateur 55-60%, Intermediate 65-70%. The intro packs score about 56% in
the same test, so Beginner decks are a bit below an intro pack and Intermediate clearly above.

How the levels got there (four rating rounds):
- Mill was dropped: Forge's AI plays it correctly, but M11 has too little mill for 60 cards (15-22% at
  every level). Evasion Tempo (U, then U-B) took its slots.
- Beginner: mono-color mana is very consistent, so Beginner decks run 23-25 lands, at most 1-2 copies
  of the premium commons, and no efficient uncommons in the strongest archetypes.
- The set's draft rankings barely predict deck strength here (correlation -0.2): speed and how easily
  Forge's AI pilots a plan matter more. Slow, grindy lists (Grave Robbers) needed cheaper creatures;
  aura-heavy Voltron needed sturdier threats.

Open points: per-deck numbers are noisy (±10-15%), and some archetypes are simply weaker than
others at the same level (Spellslinger Burn and Grave Robbers at the top, against the Expert decks 42%),
so a single NPC can rate below the average deck of the level beneath. The level averages climb
consistently. These ratings use the stock AI on both sides; in the game each level also has its own AI.

## Deck ladder: each level's decks against the level below (stock AI on both sides)

Every deck of a level plays every deck of the level below, seats swapped. Files
`ai-lab/result_decks_M11_h2h_*.csv`.

| Step | Higher level's decks win |
|---|---|
| Advanced over Intermediate | 60% ±5% (400 games) |
| Expert over Advanced | 54% ±3% (800 games) |
| Champion over Expert | 54% ±3% (799 games) |

For the first three levels the intro-pack ratings above show the climb (49% -> 62% -> 68%). The gaps at
the top are small because M11's card pool runs out of upgrades; the level's AI (and the cheats at
Expert/Champion) carry most of those steps, see the head-to-heads in `ai-lab/README.md`.
