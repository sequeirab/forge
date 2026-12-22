package forge.ai;

import forge.game.Game;
import forge.game.card.Card;
import forge.game.card.CounterEnumType;
import forge.game.phase.PhaseType;
import forge.game.player.Player;
import forge.game.zone.ZoneType;
import org.testng.AssertJUnit;
import org.testng.annotations.Test;

/**
 * Cards marked AI:RemoveDeck:All: the stock AI never plays them, an AI whose profile lists them in
 * EXP_PLAY_FLAGGED_CARDS does, and uses their abilities at sensible moments.
 */
public class FlaggedCardsAiTest extends AITest {
    private static final String LADDER = "LadderAmateur";

    private Game game;
    private Player ai;
    private Player opp;

    private void setUp(String profile) {
        game = initAndCreateGame();
        ai = game.getPlayers().get(1);
        opp = game.getPlayers().get(0);
        ai.setTeam(0);
        opp.setTeam(1);
        ((LobbyPlayerAi) ai.getLobbyPlayer()).setAiProfile(profile);
        for (Player p : game.getPlayers()) {
            for (int i = 0; i < 10; i++) {
                addCardToZone("Plains", p, ZoneType.Library);
            }
        }
    }

    private void startAt(PhaseType phase, Player turn) {
        for (Card c : game.getCardsIn(ZoneType.Battlefield)) {
            c.setSickness(false);
        }
        game.getPhaseHandler().devModeSet(phase, turn);
        game.getAction().checkStateEffects(true);
    }

    private void assertCast(String profile, String name, String land, int lands, boolean expected) {
        setUp(profile);
        addCards(land, lands, ai);
        addCard("Runeclaw Bear", ai);
        addCardToZone(name, ai, ZoneType.Hand);
        startAt(PhaseType.MAIN1, ai);
        playUntilNextTurn(game);
        AssertJUnit.assertEquals(profile + " casts " + name, expected ? 0 : 1, countCardsWithName(game, name, ZoneType.Hand));
    }

    @Test
    public void stockAiNeverCastsFlaggedCards() {
        assertCast("Default", "Viscera Seer", "Swamp", 1, false);
        assertCast("Default", "Primal Cocoon", "Forest", 1, false);
        assertCast("Default", "Vengeful Archon", "Plains", 7, false);
    }

    @Test
    public void ladderAiCastsFlaggedPermanents() {
        assertCast(LADDER, "Viscera Seer", "Swamp", 1, true);
        assertCast(LADDER, "Primal Cocoon", "Forest", 1, true);
        assertCast(LADDER, "Vengeful Archon", "Plains", 7, true);
        assertCast(LADDER, "Alluring Siren", "Island", 2, true);
        assertCast(LADDER, "Vampire Lacerator", "Swamp", 1, true);
        assertCast(LADDER, "Kor Outfitter", "Plains", 2, true);
    }

    @Test
    public void ladderAiStillSkipsFlaggedCardsItDoesNotList() {
        assertCast(LADDER, "Chandra Ablaze", "Mountain", 6, false);
    }

    @Test
    public void visceraSeerDoesNotEatHealthyCreatures() {
        for (String profile : new String[] {LADDER, "LadderExpert100"}) {
            setUp(profile);
            addCard("Viscera Seer", ai);
            addCard("Child of Night", ai);
            addCard("Runeclaw Bear", ai);
            startAt(PhaseType.UPKEEP, ai);
            playUntilNextTurn(game);
            AssertJUnit.assertEquals(profile + " keeps its creatures", 0, ai.getZone(ZoneType.Graveyard).size());
        }
    }

    @Test
    public void visceraSeerSacrificesACreatureAboutToDie() {
        setUp(LADDER);
        addCard("Viscera Seer", ai);
        Card doomed = addCard("Serra Angel", ai);
        addCards("Swamp", 2, opp);
        addCardToZone("Doom Blade", opp, ZoneType.Hand);
        startAt(PhaseType.MAIN1, opp);
        final int[] scried = {0};
        game.subscribeToEvents(new Object() {
            @com.google.common.eventbus.Subscribe
            public void onScry(forge.game.event.GameEventScry e) {
                scried[0]++;
            }
        });
        playUntilNextTurn(game);
        AssertJUnit.assertTrue("Angel is gone", ai.getZone(ZoneType.Graveyard).contains(doomed));
        AssertJUnit.assertEquals("scried in response to the removal", 1, scried[0]);
    }

    @Test
    public void alluringSirenLuresAnAttackerIntoABadFight() {
        setUp(LADDER);
        addCard("Alluring Siren", ai);
        addCard("Giant Spider", ai);
        Card lured = addCard("Runeclaw Bear", opp);
        startAt(PhaseType.MAIN1, opp);
        playUntilNextTurn(game);
        AssertJUnit.assertTrue("the Bear had to attack into the Spider", opp.getZone(ZoneType.Graveyard).contains(lured));
        AssertJUnit.assertEquals(20, ai.getLife());
    }

    @Test
    public void alluringSirenLeavesAStrongAttackerAlone() {
        setUp(LADDER);
        Card siren = addCard("Alluring Siren", ai);
        addCard("Runeclaw Bear", ai);
        addCard("Craw Wurm", opp);
        startAt(PhaseType.MAIN1, opp);
        playUntilPhase(game, PhaseType.COMBAT_DECLARE_ATTACKERS);
        AssertJUnit.assertFalse("nothing here can stop the Wurm", siren.isTapped());
    }

    @Test
    public void inciteForcesABadAttack() {
        setUp(LADDER);
        addCard("Mountain", ai);
        addCard("Giant Spider", ai);
        addCardToZone("Incite", ai, ZoneType.Hand);
        Card lured = addCard("Runeclaw Bear", opp);
        startAt(PhaseType.MAIN1, opp);
        playUntilNextTurn(game);
        AssertJUnit.assertTrue(opp.getZone(ZoneType.Graveyard).contains(lured));
    }

    @Test
    public void diminishWinsAFight() {
        setUp(LADDER);
        addCard("Island", ai);
        Card mine = addCard("Giant Spider", ai);
        addCardToZone("Diminish", ai, ZoneType.Hand);
        Card wurm = addCard("Craw Wurm", opp);
        ai.setLife(4, null); // must block the Wurm
        startAt(PhaseType.MAIN1, opp);
        playUntilNextTurn(game);
        AssertJUnit.assertTrue("shrunk Wurm dies", opp.getZone(ZoneType.Graveyard).contains(wurm));
        AssertJUnit.assertTrue("Spider survives", ai.getZone(ZoneType.Battlefield).contains(mine));
    }

    @Test
    public void diminishIsKeptWithoutAFight() {
        setUp(LADDER);
        addCard("Island", ai);
        addCard("Runeclaw Bear", ai);
        addCardToZone("Diminish", ai, ZoneType.Hand);
        addCard("Wall of Frost", opp);
        startAt(PhaseType.MAIN1, ai);
        playUntilNextTurn(game);
        AssertJUnit.assertEquals(1, countCardsWithName(game, "Diminish", ZoneType.Hand));
    }

    @Test
    public void primalCocoonGrowsItsCreatureBeforeItAttacks() {
        setUp(LADDER);
        Card bear = addCard("Runeclaw Bear", ai);
        addCard("Forest", ai);
        addCardToZone("Primal Cocoon", ai, ZoneType.Hand);
        startAt(PhaseType.MAIN1, ai);
        int life = opp.getLife();
        for (int turn = 0; turn < 6; turn++) { // our turns 1, 3 and 5: two upkeeps
            playUntilNextTurn(game);
        }
        AssertJUnit.assertEquals("stayed home while growing", 2, bear.getCounters(CounterEnumType.P1P1));
        AssertJUnit.assertEquals(life, opp.getLife());
        playUntilNextTurn(game); // third upkeep: attacks as a 5/5
        AssertJUnit.assertEquals(3, bear.getCounters(CounterEnumType.P1P1));
        AssertJUnit.assertEquals(life - 5, opp.getLife());
    }
}
