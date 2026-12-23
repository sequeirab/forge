package forge.view;

import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import forge.LobbyPlayer;
import forge.card.CardEdition;
import forge.card.ColorSet;
import forge.deck.Deck;
import forge.deck.io.DeckSerializer;
import forge.game.Game;
import forge.game.GameLogEntry;
import forge.game.GameLogEntryType;
import forge.game.GameRules;
import forge.game.GameType;
import forge.game.Match;
import forge.game.player.Player;
import forge.game.player.RegisteredPlayer;
import forge.game.zone.ZoneType;
import forge.gamemodes.limited.SealedDeckBuilder;
import forge.item.PaperCard;
import forge.item.generation.UnOpenedProduct;
import forge.model.FModel;
import forge.player.GamePlayerUtil;

/**
 * AI lab: make and rate NPC decks from one set's cards (command line, headless).
 *
 * <pre>
 * decklab gen set=M11 out=DIR count=5 prefix=NAME size=60 lands=24 rarity=C|CU|CUR copies=1-4 colors=W|WU|pairs|auto
 *     [drop=N: leave out each color's N best-ranked cards] (see gen() for the options)
 * decklab rate GAMES_PER_SEAT GAUNTLET_DIR AI_PROFILE DECK.dck ...
 *     plays every deck against every gauntlet deck, GAMES_PER_SEAT games in each seat, both sides
 *     using AI_PROFILE (or CANDIDATE_AI:GAUNTLET_AI, each optionally with +hand=N / +life=N handicaps);
 *     prints one "RATE deck opponent wins losses" line per pairing, then one
 *     "CARD deck card gamesDrawn winsDrawn gamesPlayed winsPlayed" line per card of the deck.
 * </pre>
 */
public final class DeckLab {
    private static final String[] PAIRS = {"white blue", "blue black", "black red", "red green", "green white",
            "white black", "blue red", "black green", "red white", "green blue"};

    private DeckLab() { }

    public static void run(final String[] args) {
        FModel.initialize(null, null);
        if (args.length > 1 && "gen".equals(args[1])) {
            gen(Arrays.copyOfRange(args, 2, args.length));
        } else if (args.length > 1 && "rate".equals(args[1])) {
            rate(Arrays.copyOfRange(args, 2, args.length));
        } else {
            System.out.println("decklab gen key=value... | decklab rate GAMES_PER_SEAT GAUNTLET_DIR AI_PROFILE DECK.dck ...");
        }
    }

    /**
     * key=value options: set=M11 out=DIR count=5 prefix=NAME size=60 lands=24 rarity=C|CU|CUR
     * copies=1-4 (random copies of each allowed card in the pool) colors=W|U|B|R|G|WU...|pairs|auto
     * [boosters=N: pool from N opened boosters instead of the set list]. Non-basic cards are capped
     * at 4 copies; Forge's sealed builder then picks the deck using the set's draft rankings.
     */
    private static void gen(final String[] a) {
        Map<String, String> o = new HashMap<>();
        for (String kv : a) {
            String[] p = kv.split("=", 2);
            o.put(p[0], p.length > 1 ? p[1] : "");
        }
        String set = o.getOrDefault("set", "M11");
        File out = new File(o.get("out"));
        int count = Integer.parseInt(o.getOrDefault("count", "1"));
        String prefix = o.getOrDefault("prefix", "Deck");
        int size = Integer.parseInt(o.getOrDefault("size", "60"));
        int lands = Integer.parseInt(o.getOrDefault("lands", "24"));
        String rarity = o.getOrDefault("rarity", "CUR");
        String[] cp = o.getOrDefault("copies", "4-4").split("-");
        int minCopies = Integer.parseInt(cp[0]), maxCopies = Integer.parseInt(cp[cp.length - 1]);
        String colors = o.getOrDefault("colors", "auto");
        out.mkdirs();
        CardEdition edition = FModel.getMagicDb().getEditions().get(set);
        java.util.Random rng = forge.util.MyRandom.getRandom();
        Map<String, Integer> numbering = new HashMap<>();
        for (int i = 0; i < count; i++) {
            List<PaperCard> cards = new ArrayList<>();
            if (o.containsKey("boosters")) {
                for (int b = 0; b < Integer.parseInt(o.get("boosters")); b++) {
                    cards.addAll(new UnOpenedProduct(FModel.getMagicDb().getBoosters().get(set)).get());
                }
            } else {
                java.util.Set<String> seen = new java.util.HashSet<>();
                for (CardEdition.EditionEntry e : edition.getAllCardsInSet()) {
                    PaperCard pc = FModel.getMagicDb().getCommonCards().getCard(e.name(), set);
                    if (pc == null || !seen.add(pc.getName())) {
                        continue;
                    }
                    int n = minCopies + rng.nextInt(maxCopies - minCopies + 1);
                    for (int k = 0; k < n; k++) {
                        cards.add(pc);
                    }
                }
            }
            // rarity band and the 4-copy rule; basics are added by the builder
            Map<String, Integer> copies = new HashMap<>();
            List<PaperCard> pool = new ArrayList<>();
            for (PaperCard pc : cards) {
                if (pc.getRules().getType().isBasicLand() || !rarityOk(pc, rarity)) {
                    continue;
                }
                if (copies.merge(pc.getName(), 1, Integer::sum) <= 4) {
                    pool.add(pc);
                }
            }
            // drop=N: remove each color's N best-ranked cards (set draft rankings) for weaker decks
            int drop = Integer.parseInt(o.getOrDefault("drop", "0"));
            if (drop > 0) {
                Map<Byte, List<String>> byColor = new HashMap<>();
                for (PaperCard pc : pool) {
                    ColorSet cs = pc.getRules().getColor();
                    if (cs.isMonoColor()) {
                        List<String> l = byColor.computeIfAbsent(cs.getColor(), k -> new ArrayList<>());
                        if (!l.contains(pc.getName())) {
                            l.add(pc.getName());
                        }
                    }
                }
                java.util.Set<String> dropped = new java.util.HashSet<>();
                for (List<String> l : byColor.values()) {
                    l.sort(java.util.Comparator.comparingDouble(n -> {
                        Double r = forge.gamemodes.limited.DraftRankCache.getRanking(n, set);
                        return r == null ? 1.0 : r;
                    }));
                    dropped.addAll(l.subList(0, Math.min(drop, l.size())));
                }
                pool.removeIf(pc -> dropped.contains(pc.getName()));
            }
            try {
                SealedDeckBuilder builder = new SealedDeckBuilder(pool);
                String c = "pairs".equals(colors) ? PAIRS[i % PAIRS.length] : colors;
                if (!"auto".equals(c)) {
                    builder.setColors(ColorSet.fromNames(colorNames(c)));
                }
                builder.setDeckSize(size, lands);
                Deck built = builder.buildDeck(set);
                String label = "auto".equals(c) ? "" : " " + colorLabel(c);
                String name = prefix + label + " " + numbering.merge(label, 1, Integer::sum);
                Deck deck = new Deck(name);
                deck.getMain().addAll(built.getMain());
                DeckSerializer.writeDeck(deck, new File(out, name.replaceAll("[^A-Za-z0-9 _-]", "") + ".dck"));
                System.out.println("GEN " + name + " " + deck.getMain().countAll());
            } catch (RuntimeException ex) {
                System.out.println("GEN-FAIL " + prefix + " " + (i + 1) + " " + ex);
            }
        }
    }

    private static boolean rarityOk(final PaperCard pc, final String band) {
        switch (pc.getRarity()) {
            case Common: return band.contains("C");
            case Uncommon: return band.contains("U");
            case Rare: case MythicRare: return band.contains("R");
            default: return band.contains("C"); // special/land rarities count as common
        }
    }

    /** "WU" -> "White-Blue". */
    private static String colorLabel(final String c) {
        StringBuilder sb = new StringBuilder();
        for (String n : colorNames(c)) {
            sb.append(sb.length() > 0 ? "-" : "").append(Character.toUpperCase(n.charAt(0))).append(n.substring(1));
        }
        return sb.toString();
    }

    /** "W" -> white, "WU" -> white blue, or already spelled-out names. */
    private static String[] colorNames(final String c) {
        if (c.contains(" ") || c.length() > 2) {
            return c.split(" ");
        }
        List<String> names = new ArrayList<>();
        for (char ch : c.toCharArray()) {
            names.add(switch (ch) {
                case 'W' -> "white"; case 'U' -> "blue"; case 'B' -> "black"; case 'R' -> "red"; default -> "green";
            });
        }
        return names.toArray(new String[0]);
    }

    private static void applyHandicaps(final RegisteredPlayer rp, final String[] spec) {
        for (int k = 1; k < spec.length; k++) {
            String[] kv = spec[k].split("=");
            if ("hand".equals(kv[0])) {
                rp.setStartingHand(Integer.parseInt(kv[1]));
            } else if ("life".equals(kv[0])) {
                rp.setStartingLife(Integer.parseInt(kv[1]));
            }
        }
    }

    private static void rate(final String[] a) {
        int games = Integer.parseInt(a[0]);
        File[] gauntlet = new File(a[1]).listFiles((d, n) -> n.endsWith(".dck"));
        // "Default" = same AI for both; "RolloutBoth:Default" = candidates' AI : gauntlet's AI
        // each side: PROFILE[+hand=N][+life=N], e.g. "BossShuffle+hand=8:LadderExpert75"
        String[] profiles = a[2].split(":");
        String[] meSpec = profiles[0].split("\\+");
        String[] oppSpec = (profiles.length > 1 ? profiles[1] : profiles[0]).split("\\+");
        String profile = meSpec[0];
        String oppProfile = oppSpec[0];
        Arrays.sort(gauntlet);
        for (int i = 3; i < a.length; i++) {
            File cand = new File(a[i]);
            Deck d = DeckSerializer.fromFile(cand);
            Map<String, int[]> cardStats = new java.util.TreeMap<>();
            for (File opp : gauntlet) {
                Deck o = DeckSerializer.fromFile(opp);
                int wins = 0, losses = 0;
                for (int seat = 0; seat < 2; seat++) {
                    LobbyPlayer me = GamePlayerUtil.createAiPlayer("Candidate", 0, profile);
                    LobbyPlayer them = GamePlayerUtil.createAiPlayer("Gauntlet", 1, oppProfile);
                    List<RegisteredPlayer> pp = new ArrayList<>();
                    RegisteredPlayer rpMe = new RegisteredPlayer(d);
                    rpMe.setPlayer(me);
                    RegisteredPlayer rpThem = new RegisteredPlayer(o);
                    rpThem.setPlayer(them);
                    applyHandicaps(rpMe, meSpec);
                    applyHandicaps(rpThem, oppSpec);
                    if (seat == 0) {
                        pp.add(rpMe);
                        pp.add(rpThem);
                    } else {
                        pp.add(rpThem);
                        pp.add(rpMe);
                    }
                    GameRules rules = new GameRules(GameType.Constructed);
                    rules.setSimTimeout(600);
                    Match mc = new Match(rules, pp, "Rate");
                    for (int g = 0; g < games; g++) {
                        Game game = mc.createGame();
                        SimulateMatch.playQuietly(mc, game);
                        if (game.getOutcome() != null && !game.getOutcome().isDraw()) {
                            countCards(game, d, me, cardStats);
                            if (game.getOutcome().isWinner(me)) {
                                wins++;
                            } else {
                                losses++;
                            }
                        }
                    }
                }
                System.out.println("RATE\t" + cand.getName() + "\t" + opp.getName() + "\t" + wins + "\t" + losses);
                System.out.flush();
            }
            for (Map.Entry<String, int[]> e : cardStats.entrySet()) {
                int[] c = e.getValue();
                System.out.println("CARD\t" + cand.getName() + "\t" + e.getKey() + "\t" + c[0] + "\t" + c[1] + "\t" + c[2] + "\t" + c[3]);
            }
            System.out.flush();
        }
    }

    /** Adds this finished game to each card's {games drawn, wins drawn, games played, wins played}. */
    private static void countCards(final Game game, final Deck deck, final LobbyPlayer me, final Map<String, int[]> stats) {
        int won = game.getOutcome().isWinner(me) ? 1 : 0;
        Map<String, Integer> inLibrary = new HashMap<>();
        for (Player p : game.getRegisteredPlayers()) {
            if (p.getLobbyPlayer() == me) {
                p.getCardsIn(ZoneType.Library).forEach(c -> inLibrary.merge(c.getName(), 1, Integer::sum));
            }
        }
        java.util.Set<String> played = new java.util.HashSet<>();
        for (GameLogEntryType type : new GameLogEntryType[] {GameLogEntryType.STACK_ADD, GameLogEntryType.LAND}) {
            for (GameLogEntry entry : game.getGameLog().getLogEntriesExact(type)) {
                String msg = entry.message();
                for (String verb : new String[] {" cast ", " played "}) {
                    if (msg.startsWith(me.getName() + verb)) {
                        played.add(msg.substring((me.getName() + verb).length()));
                    }
                }
            }
        }
        for (Map.Entry<PaperCard, Integer> e : deck.getMain()) {
            String name = e.getKey().getName();
            int[] c = stats.computeIfAbsent(name, k -> new int[4]);
            if (inLibrary.getOrDefault(name, 0) < e.getValue()) {
                c[0]++;
                c[1] += won;
            }
            // log text after the name: " targeting ..." or " (card id)"
            if (played.stream().anyMatch(m -> m.equals(name) || m.startsWith(name + " "))) {
                c[2]++;
                c[3] += won;
            }
        }
    }
}
