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

Beginner decks show their theme but stay loose: two copies of the premium commons at most, more
filler. Amateur has the full common/uncommon package with real multiples; Intermediate adds the
rares, a mythic signature and the best removal.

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

## First rating (stock AI on both sides, 40 games per deck vs the 5 M11 intro packs)

`ai-lab/result_decks_M11_archetypes.csv`, per deck ±15%:

| Archetype | Beginner | Amateur | Intermediate |
|---|---|---|---|
| Skies | 80% | 75% | 80% |
| Control | 85% | 57% | 78% |
| Lifegain | 60% | 68% | 68% |
| Ramp Stompy | 60% | 57% | 72% |
| Grave Robbers | 60% | 52% | 57% |
| Aura Voltron | 57% | 52% | 52% |
| Vampire Horde | 50% | 57% | 65% |
| Spellslinger Burn | 48% | 38% | 62% |
| Goblin Rush | 35% | 52% | 72% |
| Mill | 15% | 20% | 22% |
| **Level average** | **55%** | **53%** | **63%** |

Not tuned yet: Beginner is not weaker than Amateur (Beginner Control and Skies are too strong), and
Mill loses at every level. Forge's AI plays Mill correctly (it always mills the opponent), but M11 has
too little mill for a 60-card deck: about 25 cards milled by turn 17 while aggressive decks win on damage.
