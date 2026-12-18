package forge.ai.simulation;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.function.Function;

import forge.ai.AiAttackController;
import forge.game.Game;
import forge.game.GameEntity;
import forge.game.card.Card;
import forge.game.combat.Combat;
import forge.game.combat.CombatUtil;
import forge.game.phase.PhaseHandler;
import forge.game.phase.PhaseType;
import forge.game.player.Player;
import forge.game.zone.ZoneType;

/**
 * Experimental: chooses between candidate combat plans (attacks or blocks) by playing each one
 * forward on copies of the game, through the end of the next turn, with the normal AI on both
 * sides, and comparing the average resulting board score. Every copy reshuffles the opponents'
 * hands with their libraries (and the AI's own library), so the planner does not see hidden cards.
 */
public final class RolloutAttackPlanner {
    private static final ThreadLocal<Boolean> IN_ROLLOUT = ThreadLocal.withInitial(() -> false);
    private static final ThreadLocal<Map<Card, GameEntity>> FORCED_ATTACK = new ThreadLocal<>();
    private static final ThreadLocal<Map<Card, Card>> FORCED_BLOCK = new ThreadLocal<>();
    private static final int WIN = 20000;
    private static final int MAX_STEPS = 4000;
    private static final int MAX_ATTACK_CANDIDATES = 10;
    private static final int MAX_BLOCK_CANDIDATES = 12;
    private static final int MAX_PW_CANDIDATES = 6;

    public static long decisions, changed, blockDecisions, blockChanged, rollouts, failures, millis;
    private static boolean hooked;

    private RolloutAttackPlanner() { }

    public static boolean inRollout() {
        return IN_ROLLOUT.get();
    }

    private static void hookStats() {
        if (!hooked) {
            hooked = true;
            Runtime.getRuntime().addShutdownHook(new Thread(() -> System.out.println(
                    "ROLLOUT-STATS decisions=" + decisions + " changed=" + changed
                    + " blockDecisions=" + blockDecisions + " blockChanged=" + blockChanged
                    + " spellDecisions=" + spellDecisions + " spellChanged=" + spellChanged
                    + " rollouts=" + rollouts + " failures=" + failures + " ms=" + millis)));
        }
    }

    // ------------------------------------------------------------------ forced plans inside copies

    /** Inside a rollout copy: declare the attack plan under test instead of thinking. */
    public static boolean applyForced(Player attacker, Combat combat) {
        Map<Card, GameEntity> plan = FORCED_ATTACK.get();
        if (plan == null) {
            return false;
        }
        FORCED_ATTACK.remove();
        for (Map.Entry<Card, GameEntity> e : plan.entrySet()) {
            Card c = e.getKey();
            if (c.getGame() == attacker.getGame() && CombatUtil.canAttack(c, e.getValue())) {
                combat.addAttacker(c, e.getValue());
            }
        }
        return true;
    }

    /** Inside a rollout copy: declare the block plan under test instead of thinking. */
    public static boolean applyForcedBlocks(Player defender, Combat combat) {
        Map<Card, Card> plan = FORCED_BLOCK.get();
        if (plan == null) {
            return false;
        }
        FORCED_BLOCK.remove();
        for (Map.Entry<Card, Card> e : plan.entrySet()) {
            Card blocker = e.getKey(), attacker = e.getValue();
            if (blocker.getGame() == defender.getGame() && combat.isAttacking(attacker)
                    && CombatUtil.canBlock(attacker, blocker, combat)) {
                combat.addBlocker(attacker, blocker);
            }
        }
        return true;
    }

    // ------------------------------------------------------------------ attacks

    /** combat holds the heuristic attack plan; replace it if another candidate plays out better. */
    public static void improve(Player ai, Combat combat, int samples, int margin) {
        hookStats();
        long start = System.currentTimeMillis();
        Map<Card, GameEntity> base = new LinkedHashMap<>();
        for (Card c : combat.getAttackers()) {
            base.put(c, combat.getDefenderByAttacker(c));
        }
        Player defender = AiAttackController.choosePreferredDefenderPlayer(ai);
        List<Card> possible = new ArrayList<>();
        for (Card c : ai.getCreaturesInPlay()) {
            if (defender != null && CombatUtil.canAttack(c, defender)) {
                possible.add(c);
            }
        }
        if (possible.isEmpty()) {
            return;
        }

        List<Map<Card, GameEntity>> candidates = new ArrayList<>();
        candidates.add(base);
        addCandidate(candidates, new LinkedHashMap<>());
        Map<Card, GameEntity> all = new LinkedHashMap<>(base);
        for (Card c : possible) {
            all.putIfAbsent(c, defender);
        }
        addCandidate(candidates, all);
        for (Card c : base.keySet()) {
            Map<Card, GameEntity> m = new LinkedHashMap<>(base);
            m.remove(c);
            addCandidate(candidates, m);
        }
        for (Card c : possible) {
            if (!base.containsKey(c)) {
                Map<Card, GameEntity> m = new LinkedHashMap<>(base);
                m.put(c, defender);
                addCandidate(candidates, m);
            }
        }
        int cap = MAX_ATTACK_CANDIDATES;
        if (enumerateMax > 0 && possible.size() <= enumerateMax) {
            // every subset, each attacker keeping the stock plan's target if it had one
            for (int mask = 0; mask < (1 << possible.size()); mask++) {
                Map<Card, GameEntity> m = new LinkedHashMap<>();
                for (int k = 0; k < possible.size(); k++) {
                    if ((mask & (1 << k)) != 0) {
                        Card c = possible.get(k);
                        m.put(c, base.getOrDefault(c, defender));
                    }
                }
                addCandidate(candidates, m);
            }
            cap = Math.max(cap, candidates.size());
        }
        if (candidates.size() > cap) {
            candidates = new ArrayList<>(candidates.subList(0, cap));
        }
        if (planeswalkerTargets && defender != null) {
            // per planeswalker: the whole stock plan at it, and each stock attacker redirected to it alone
            // (with no stock attack: each possible attacker alone at it); added after the cap
            int added = 0;
            for (Card pw : defender.getPlaneswalkersInPlay()) {
                List<Map<Card, GameEntity>> pwPlans = new ArrayList<>();
                Map<Card, GameEntity> allAt = new LinkedHashMap<>();
                for (Card c : base.keySet()) {
                    if (CombatUtil.canAttack(c, pw)) {
                        allAt.put(c, pw);
                    }
                }
                if (!allAt.isEmpty()) {
                    pwPlans.add(allAt);
                }
                for (Card c : base.isEmpty() ? possible : new ArrayList<>(base.keySet())) {
                    if (CombatUtil.canAttack(c, pw)) {
                        Map<Card, GameEntity> m = new LinkedHashMap<>(base);
                        m.put(c, pw);
                        pwPlans.add(m);
                    }
                }
                for (Map<Card, GameEntity> m : pwPlans) {
                    if (added < MAX_PW_CANDIDATES && addCandidate(candidates, m)) {
                        added++;
                    }
                }
            }
        }
        if (candidates.size() < 2) {
            return;
        }

        // Copies must start from an empty declaration.
        combat.clearAttackers();
        int best;
        try {
            final List<Map<Card, GameEntity>> cands = candidates;
            best = choose(ai, candidates, samples, margin, (copier) -> {
                Map<Card, GameEntity> plan = currentAttack;
                Map<Card, GameEntity> mapped = new LinkedHashMap<>();
                for (Map.Entry<Card, GameEntity> e : plan.entrySet()) {
                    mapped.put((Card) copier.find(e.getKey()), (GameEntity) copier.find(e.getValue()));
                }
                FORCED_ATTACK.set(mapped);
                return null;
            }, i -> currentAttack = cands.get(i));
        } finally {
            for (Map.Entry<Card, GameEntity> e : base.entrySet()) {
                combat.addAttacker(e.getKey(), e.getValue());
            }
        }
        decisions++;
        if (best != 0) {
            changed++;
            combat.clearAttackers();
            for (Map.Entry<Card, GameEntity> e : candidates.get(best).entrySet()) {
                if (CombatUtil.canAttack(e.getKey(), e.getValue())) {
                    combat.addAttacker(e.getKey(), e.getValue());
                }
            }
        }
        millis += System.currentTimeMillis() - start;
    }

    // set by the candidate selector right before each rollout (single-threaded)
    private static Map<Card, GameEntity> currentAttack;
    private static Map<Card, Card> currentBlock;
    /** When true the copies keep the real hidden cards: the planner cheats by seeing the opponent's hand and draws. */
    public static boolean peek;
    /** Turns each rollout is played forward: 1 = through the end of the next turn. */
    public static int horizon = 1;
    /** When at most this many creatures can attack, try every subset of them (0 = off). */
    public static int enumerateMax;
    /** Also try sending attackers at the opponent's planeswalkers. */
    public static boolean planeswalkerTargets;
    /** Extra score per point of life difference (0 = the stock evaluator alone). */
    public static int lifeWeight;

    // ------------------------------------------------------------------ blocks

    /** combat holds the heuristic blocks; replace them if another candidate plays out better. */
    public static void improveBlocks(Player ai, Combat combat, int samples, int margin) {
        hookStats();
        long start = System.currentTimeMillis();
        List<Card> attackers = new ArrayList<>();
        for (Card a : combat.getAttackers()) {
            if (combat.getDefenderPlayerByAttacker(a) == ai || ai.equals(combat.getDefenderPlayerByAttacker(a))) {
                attackers.add(a);
            }
        }
        if (attackers.isEmpty()) {
            return;
        }
        Map<Card, Card> base = new LinkedHashMap<>();
        for (Card a : attackers) {
            for (Card b : combat.getBlockers(a)) {
                if (b.getController() == ai) {
                    base.putIfAbsent(b, a);
                }
            }
        }
        List<Card> possibleBlockers = new ArrayList<>();
        for (Card b : ai.getCreaturesInPlay()) {
            if (CombatUtil.canBlock(b, combat)) {
                possibleBlockers.add(b);
            }
        }
        if (possibleBlockers.isEmpty()) {
            return;
        }

        List<Map<Card, Card>> candidates = new ArrayList<>();
        candidates.add(base);
        addBlockCandidate(candidates, new LinkedHashMap<>());
        for (Card b : base.keySet()) {
            Map<Card, Card> m = new LinkedHashMap<>(base);
            m.remove(b);
            addBlockCandidate(candidates, m);
        }
        // add one new block to the heuristic plan, biggest attackers first
        List<Card> byPower = new ArrayList<>(attackers);
        byPower.sort((x, y) -> y.getNetCombatDamage() - x.getNetCombatDamage());
        outer:
        for (Card a : byPower) {
            for (Card b : possibleBlockers) {
                if (!base.containsKey(b) && CombatUtil.canBlock(a, b, combat)) {
                    Map<Card, Card> m = new LinkedHashMap<>(base);
                    m.put(b, a);
                    addBlockCandidate(candidates, m);
                    if (candidates.size() >= MAX_BLOCK_CANDIDATES) {
                        break outer;
                    }
                }
            }
        }
        if (candidates.size() < 2) {
            return;
        }

        // Copies must start with no blocks declared.
        for (Card b : base.keySet()) {
            combat.undoBlockingAssignment(b);
        }
        int best;
        try {
            final List<Map<Card, Card>> cands = candidates;
            best = choose(ai, candidates, samples, margin, (copier) -> {
                Map<Card, Card> mapped = new LinkedHashMap<>();
                for (Map.Entry<Card, Card> e : currentBlock.entrySet()) {
                    mapped.put((Card) copier.find(e.getKey()), (Card) copier.find(e.getValue()));
                }
                FORCED_BLOCK.set(mapped);
                return null;
            }, i -> currentBlock = cands.get(i));
        } finally {
            for (Map.Entry<Card, Card> e : base.entrySet()) {
                combat.addBlocker(e.getValue(), e.getKey());
            }
        }
        blockDecisions++;
        if (best != 0) {
            blockChanged++;
            for (Card b : base.keySet()) {
                combat.undoBlockingAssignment(b);
            }
            for (Map.Entry<Card, Card> e : candidates.get(best).entrySet()) {
                if (CombatUtil.canBlock(e.getValue(), e.getKey(), combat)) {
                    combat.addBlocker(e.getValue(), e.getKey());
                }
            }
        }
        millis += System.currentTimeMillis() - start;
    }

    // ------------------------------------------------------------------ main-phase plays

    private static final ThreadLocal<Player> FORCED_PASS = new ThreadLocal<>();
    public static long spellDecisions, spellChanged;

    /** Inside a rollout copy: true once, for the player whose plan under test is to pass priority now. */
    public static boolean consumeForcedPass(Player p) {
        Player forced = FORCED_PASS.get();
        if (forced != null && forced == p) {
            FORCED_PASS.remove();
            return true;
        }
        return false;
    }

    /**
     * candidates.get(0) is the heuristic's play; the others are alternative plays it would also accept.
     * Also considers passing (holding the cards). Returns the play to make, or null to pass.
     */
    public static forge.game.spellability.SpellAbility improveSpell(Player ai,
            List<forge.game.spellability.SpellAbility> plays, int samples, int margin) {
        hookStats();
        long start = System.currentTimeMillis();
        List<forge.game.spellability.SpellAbility> candidates = new ArrayList<>(plays);
        candidates.add(null); // pass
        Game game = ai.getGame();
        long seed = game.getPhaseHandler().getTurn() * 7919L + game.getTimestamp();
        double[] mean = new double[candidates.size()];
        boolean[] valid = new boolean[candidates.size()];
        for (int i = 0; i < candidates.size(); i++) {
            double sum = 0;
            int n = 0;
            for (int s = 0; s < samples; s++) {
                Double v = spellRollout(game, ai, candidates.get(i), new Random(seed + s));
                if (v != null) {
                    sum += v;
                    n++;
                }
            }
            valid[i] = n > 0;
            mean[i] = n > 0 ? sum / n : Double.NEGATIVE_INFINITY;
        }
        int best = 0;
        for (int i = 1; i < candidates.size(); i++) {
            if (valid[i] && mean[i] > mean[best]) {
                best = i;
            }
        }
        if (Boolean.getBoolean("rollout.debug")) {
            StringBuilder sb = new StringBuilder("ROLLOUT turn " + game.getPhaseHandler().getTurn() + " "
                    + game.getPhaseHandler().getPhase() + " life " + ai.getLife() + ":");
            for (int i = 0; i < candidates.size(); i++) {
                sb.append("\n   ").append(i == 0 ? "[heuristic] " : "").append(i == best ? "* " : "")
                  .append(candidates.get(i) == null ? "PASS" : candidates.get(i).getHostCard() + ": " + candidates.get(i))
                  .append(" -> ").append(valid[i] ? Math.round(mean[i]) : "n/a");
            }
            System.out.println(sb);
        }
        // keep the stock choice when it could not be evaluated or nothing beats it by the margin
        if (best != 0 && (!valid[0] || mean[best] <= mean[0] + margin)) {
            best = 0;
        }
        spellDecisions++;
        if (best != 0) {
            spellChanged++;
        }
        millis += System.currentTimeMillis() - start;
        return candidates.get(best);
    }

    private static Double spellRollout(Game game, Player ai, forge.game.spellability.SpellAbility sa, Random rng) {
        rollouts++;
        IN_ROLLOUT.set(true);
        try {
            Game copy;
            Player me;
            if (sa == null) {
                GameCopier copier = new GameCopier(game);
                copy = copier.makeCopy(null, ai);
                me = (Player) copier.find(ai);
                if (!peek) {
                    determinize(copy, me, rng);
                }
                FORCED_PASS.set(me);
            } else {
                GameSimulator sim = new GameSimulator(new SimulationController(new GameStateEvaluator.Score(0), 0), game, ai, null);
                copy = sim.getSimulatedGameState();
                me = (Player) sim.getGameCopier().find(ai);
                if (!peek) {
                    determinize(copy, me, rng);
                }
                if (sim.simulateSpellAbility(sa).value == Integer.MIN_VALUE) {
                    failures++;
                    if (Boolean.getBoolean("rollout.debug")) {
                        System.out.println("ROLLOUT-FAIL simulate " + sa);
                    }
                    return null;
                }
            }
            return playOut(copy, me, false);
        } catch (Throwable t) {
            failures++;
            if (Boolean.getBoolean("rollout.debug")) {
                System.out.println("ROLLOUT-FAIL " + t);
            }
            return null;
        } finally {
            FORCED_PASS.remove();
            IN_ROLLOUT.set(false);
        }
    }

    /** Carry a copy forward to the end of the next turn and score it for me. */
    private static Double playOut(Game copy, Player me, boolean beginPhase) {
        PhaseHandler ph = copy.getPhaseHandler();
        int startTurn = ph.getTurn();
        if (beginPhase) {
            ph.simBeginCurrentPhase();
        } else {
            ph.simResumePriority();
        }
        int endTurn = startTurn + Math.max(1, horizon);
        int maxSteps = MAX_STEPS * Math.max(1, horizon);
        int steps = 0;
        while (!copy.isGameOver() && steps++ < maxSteps) {
            if (ph.getTurn() > endTurn
                    || ph.getTurn() == endTurn && ph.getPhase() == PhaseType.END_OF_TURN) {
                break;
            }
            ph.mainLoopStep();
        }
        if (steps >= maxSteps) {
            failures++;
            if (Boolean.getBoolean("rollout.debug")) {
                System.out.println("ROLLOUT-FAIL step limit");
            }
            return null;
        }
        if (copy.isGameOver()) {
            return (double) (me.hasWon() ? WIN : -WIN);
        }
        double score = new GameStateEvaluator().getScoreForGameState(copy, me).value;
        if (lifeWeight != 0) {
            // the stock evaluator gives 2 points a life point against ~140 for a 2/2, so short rollouts
            // undervalue damage; add weight * (my life - average opponent life)
            int oppLife = 0, opps = 0;
            for (Player o : me.getOpponents()) {
                oppLife += o.getLife();
                opps++;
            }
            score += lifeWeight * (me.getLife() - (opps > 0 ? (double) oppLife / opps : 0));
        }
        return score;
    }

    // ------------------------------------------------------------------ shared search

    private static <T> int choose(Player ai, List<T> candidates, int samples, int margin,
                                  Function<GameCopier, Void> force, java.util.function.IntConsumer select) {
        Game game = ai.getGame();
        long seed = game.getPhaseHandler().getTurn() * 7919L + game.getTimestamp();
        double[] mean = new double[candidates.size()];
        boolean[] valid = new boolean[candidates.size()];
        for (int i = 0; i < candidates.size(); i++) {
            select.accept(i);
            double sum = 0;
            int n = 0;
            for (int s = 0; s < samples; s++) {
                Double v = rollout(game, ai, force, new Random(seed + s));
                if (v != null) {
                    sum += v;
                    n++;
                }
            }
            valid[i] = n > 0;
            mean[i] = n > 0 ? sum / n : Double.NEGATIVE_INFINITY;
        }
        int best = 0;
        for (int i = 1; i < candidates.size(); i++) {
            if (valid[i] && mean[i] > mean[best]) {
                best = i;
            }
        }
        if (Boolean.getBoolean("rollout.debug")) {
            StringBuilder sb = new StringBuilder("ROLLOUT turn " + game.getPhaseHandler().getTurn() + " " + game.getPhaseHandler().getPhase()
                    + " life " + ai.getLife() + ":");
            for (int i = 0; i < candidates.size(); i++) {
                sb.append("\n   ").append(i == 0 ? "[heuristic] " : "").append(i == best ? "* " : "")
                  .append(candidates.get(i)).append(" -> ").append(valid[i] ? Math.round(mean[i]) : "n/a");
            }
            System.out.println(sb);
        }
        // keep the stock choice when it could not be evaluated or nothing beats it by the margin
        if (best != 0 && (!valid[0] || mean[best] <= mean[0] + margin)) {
            best = 0;
        }
        return best;
    }

    private static boolean addCandidate(List<Map<Card, GameEntity>> list, Map<Card, GameEntity> m) {
        for (Map<Card, GameEntity> other : list) {
            if (other.equals(m)) {
                return false;
            }
        }
        list.add(m);
        return true;
    }

    private static void addBlockCandidate(List<Map<Card, Card>> list, Map<Card, Card> m) {
        for (Map<Card, Card> other : list) {
            if (other.equals(m)) {
                return;
            }
        }
        list.add(m);
    }

    private static Double rollout(Game game, Player ai, Function<GameCopier, Void> force, Random rng) {
        rollouts++;
        IN_ROLLOUT.set(true);
        try {
            GameCopier copier = new GameCopier(game);
            Game copy = copier.makeCopy(null, ai);
            Player me = (Player) copier.find(ai);
            if (!peek) {
                determinize(copy, me, rng);
            }
            force.apply(copier);
            return playOut(copy, me, true);
        } catch (Throwable t) {
            failures++;
            if (Boolean.getBoolean("rollout.debug")) {
                System.out.println("ROLLOUT-FAIL " + t);
            }
            return null;
        } finally {
            FORCED_ATTACK.remove();
            FORCED_BLOCK.remove();
            IN_ROLLOUT.set(false);
        }
    }

    /** Reshuffle what the planner cannot see: each opponent's hand with their library, and its own library. */
    private static void determinize(Game copy, Player me, Random rng) {
        for (Player p : copy.getPlayers()) {
            if (p == me) {
                List<Card> lib = new ArrayList<>(p.getCardsIn(ZoneType.Library));
                Collections.shuffle(lib, rng);
                p.getZone(ZoneType.Library).setCards(lib);
                continue;
            }
            List<Card> hand = new ArrayList<>(p.getCardsIn(ZoneType.Hand));
            List<Card> pool = new ArrayList<>(hand);
            pool.addAll(p.getCardsIn(ZoneType.Library));
            Collections.shuffle(pool, rng);
            p.getZone(ZoneType.Hand).setCards(new ArrayList<>(pool.subList(0, hand.size())));
            p.getZone(ZoneType.Library).setCards(new ArrayList<>(pool.subList(hand.size(), pool.size())));
        }
    }
}
