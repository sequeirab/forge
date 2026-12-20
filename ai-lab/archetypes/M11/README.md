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
| Advanced | two | yes | yes | up to 8 copies | up to 2 |
| Expert | two | yes | yes | up to 12 copies | up to 3 |
| Champion | two | yes | yes | no limit | no limit |

Rare dual lands (M11's five checklands) do not count toward the rarity budget, so the allied-color
archetypes (Skies, Vampires, Evasion Tempo, Ramp, Voltron) play them from Advanced on.

Beginner decks show their theme but stay loose: two copies of the premium commons at most, more
filler. Amateur has the full common/uncommon package with real multiples; Intermediate adds the
rares, a mythic signature and the best removal. Advanced, Expert and Champion keep each archetype's
plan and upgrade it: more copies of its key rares, mythic finishers (Titans, Baneslayer Angel,
planeswalkers) and dual lands, so each NPC's deck is recognisably the same plan, only stronger.

## Archetypes

Each color has two Beginner archetypes, and each of M11's ten two-color pairs is used once at
Amateur/Intermediate.

| Archetype | Beginner | Amateur / Intermediate | Plan | Signature (B / A / I) |
|---|---|---|---|---|
| Skies | W | W-U | evasive aggro: cheap fliers, pump, Pacifism | Vengeful Archon / Angelic Arbiter / Baneslayer Angel |
| Lifegain | W | W-B | gain life every turn, grow Ajani's Pridemate, drain | Serra Ascendant / Serra Ascendant / Ajani Goldmane |
| Spellslinger Burn | R | U-R | burn creatures, then the player; damage-reward creatures | Magma Phoenix / Ancient Hellkite / Chandra Nalaar |
| Goblin Rush | R | R-W | fast Goblin swarm, team pumps, burn to finish | Goblin Chieftain (all) |
| Vampire Horde | B | B-R | tribal aggro with sacrifice outlets | Captivating Vampire / Captivating Vampire / Liliana Vess |
| Grave Robbers | B | B-G | attrition: trade, then rebuy with Gravedigger | Royal Assassin / Mitotic Slime / Grave Titan |
| Mill | U | U-B | walls and Jace's Erasure, empty the library | Traumatize / Traumatize / Jace Beleren |
| Control | U | G-U | counter, bounce, Mind Control; ramp into finishers | Stormtide Leviathan / Conundrum Sphinx / Frost Titan |
| Ramp Stompy | G | R-G | Elves and Cultivate into huge creatures | Protean Hydra / Protean Hydra / Inferno Titan |
| Aura Voltron | G | G-W | hexproof or protected creature plus auras | Overwhelming Stampede / Knight Exemplar / Garruk Wildspeaker |

Signatures at the top levels (Advanced / Expert / Champion): Skies Baneslayer Angel / Sun Titan /
Baneslayer Angel; Lifegain Ajani Goldmane / Baneslayer Angel / Baneslayer Angel; Spellslinger Chandra
Nalaar / Inferno Titan / Inferno Titan; Goblin Rush Goblin Chieftain (all); Vampires Liliana Vess /
Grave Titan / Grave Titan; Grave Robbers Grave Titan (all); Evasion Tempo Jace Beleren (all); Control
Frost Titan (all); Ramp Inferno Titan (all); Voltron Garruk Wildspeaker (all).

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

Open points: Grave Robbers barely climbs from Amateur to Intermediate (56% -> 57%), Spellslinger Burn's
Intermediate list rates below its Amateur list (59% vs 65%), and Intermediate Ramp is high (78%). These
are within the ±10% per-deck noise of their level, but worth watching. These ratings use the stock AI on
both sides; in the game each level also has its own AI.
