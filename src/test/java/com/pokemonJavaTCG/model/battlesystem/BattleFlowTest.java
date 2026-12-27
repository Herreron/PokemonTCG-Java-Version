package com.pokemonJavaTCG.model.battlesystem;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.pokemonJavaTCG.model.cards.AbstractCard;
import com.pokemonJavaTCG.model.cards.Attack;
import com.pokemonJavaTCG.model.cards.ObjectCatalog;
import com.pokemonJavaTCG.model.cards.PokemonCard;
import com.pokemonJavaTCG.model.cards.PokemonCatalog;
import com.pokemonJavaTCG.model.cards.TrainerCatalog;
import java.util.ArrayList;
import org.junit.jupiter.api.Test;

class BattleFlowTest {

    private Player buildPlayer(String name, PokemonCard active, Deck deck) {
        return new Player(name, deck, new Hand(), new ArrayList<>(), active, (byte) 0, (byte) 0);
    }

    @Test
    void firstPlayerCannotAttackOnTurnOneAndOnlyOneAttackPerTurn() throws InvalidActionException {
        PokemonCard charmander = PokemonCatalog.createCharmander();
        charmander.setAttachedEnergy((byte) 2);
        PokemonCard squirtle = PokemonCatalog.createSquirtle();

        Player p1 = buildPlayer("Ash", charmander, DeckFactory.createFireDeck());
        Player p2 = buildPlayer("Gary", squirtle, DeckFactory.createWaterDeck());

        Attack ascuas = charmander.getAttacks().get(0);

        p1.prepareTurn(false);
        assertThrows(InvalidActionException.class, () -> p1.attackOpponent(p2, ascuas));

        p1.prepareTurn(true);
        assertTrue(p1.attackOpponent(p2, ascuas));
        assertEquals(30, squirtle.getHealthPoints());
        assertThrows(InvalidActionException.class, () -> p1.attackOpponent(p2, ascuas));
    }

    @Test
    void attackRequiresEnoughEnergy() {
        PokemonCard charmander = PokemonCatalog.createCharmander();
        PokemonCard squirtle = PokemonCatalog.createSquirtle();

        Player p1 = buildPlayer("Ash", charmander, DeckFactory.createFireDeck());
        Player p2 = buildPlayer("Gary", squirtle, DeckFactory.createWaterDeck());
        p1.prepareTurn(true);

        Attack ascuas = charmander.getAttacks().get(0);
        assertThrows(InvalidActionException.class, () -> p1.attackOpponent(p2, ascuas));
    }

    @Test
    void onlyOneZoneEnergyCanBeAttachedPerTurn() throws InvalidActionException {
        PokemonCard charmander = PokemonCatalog.createCharmander();
        PokemonCard growlithe = PokemonCatalog.createGrowlithe();
        Player p1 = buildPlayer("Ash", charmander, DeckFactory.createFireDeck());
        p1.getBank().add(growlithe);

        p1.prepareTurn(true);
        p1.attachEnergy(charmander);
        assertEquals(1, charmander.getAttachedEnergy());
        assertEquals(0, p1.getAvailableEnergy());
        assertThrows(InvalidActionException.class, () -> p1.attachEnergy(growlithe));
    }

    @Test
    void evolutionRulesEnforceTimingAndPreserveDamageAndEnergy() throws InvalidActionException {
        PokemonCard charmander = PokemonCatalog.createCharmander();
        charmander.receiveDamage((short) 40);
        charmander.setAttachedEnergy((byte) 2);
        PokemonCard charmeleon = PokemonCatalog.createCharmeleon();
        PokemonCard charizard = PokemonCatalog.createCharizard();

        Player p1 = buildPlayer("Ash", charmander, DeckFactory.createFireDeck());
        p1.getHand().addCard(charmeleon);
        p1.getHand().addCard(charizard);

        // Turno 1: no se puede evolucionar
        p1.prepareTurn(false);
        assertThrows(InvalidActionException.class, () -> p1.evolvePokemon(charmeleon, charmander));

        // Turno 2: evoluciona a Charmeleon conservando 40 de daño (90 - 40 = 50 PS) y 2 energías
        p1.prepareTurn(true);
        p1.evolvePokemon(charmeleon, charmander);
        assertEquals("Charmeleon", p1.getActivePokemon().getName());
        assertEquals(50, p1.getActivePokemon().getHealthPoints());
        assertEquals(2, p1.getActivePokemon().getAttachedEnergy());

        // No puede evolucionar dos veces en el mismo turno
        assertThrows(InvalidActionException.class, () -> p1.evolvePokemon(charizard, charmeleon));

        // En el turno siguiente sí puede evolucionar a Charizard
        p1.prepareTurn(true);
        p1.evolvePokemon(charizard, charmeleon);
        assertEquals("Charizard", p1.getActivePokemon().getName());
        assertEquals(110, p1.getActivePokemon().getHealthPoints());
        assertEquals(2, p1.getActivePokemon().getAttachedEnergy());
    }

    @Test
    void retreatDiscardsCostAndSpeedBoostReducesCostOnlyForCurrentTurn() throws InvalidActionException {
        PokemonCard charmeleon = PokemonCatalog.createCharmeleon(); // retreatCost = 2
        charmeleon.setAttachedEnergy((byte) 1);
        PokemonCard growlithe = PokemonCatalog.createGrowlithe();
        Player p1 = buildPlayer("Ash", charmeleon, DeckFactory.createFireDeck());
        p1.getBank().add(growlithe);
        AbstractCard speedBoost = ObjectCatalog.createSpeedBoost();
        p1.getHand().addCard(speedBoost);
        Game game = new Game(p1, buildPlayer("Gary", PokemonCatalog.createSquirtle(), DeckFactory.createWaterDeck()));

        p1.prepareTurn(true);
        assertThrows(InvalidActionException.class, () -> p1.retreatActive(growlithe));

        p1.playPlayableCard(speedBoost, game, null);
        assertEquals(1, p1.getActiveRetreatCost());

        p1.retreatActive(growlithe);
        assertEquals(growlithe, p1.getActivePokemon());
        assertTrue(p1.getHand().getCards().contains(charmeleon));
        assertEquals(0, charmeleon.getAttachedEnergy());
        assertFalse(p1.isActiveRetreatCostReduced());
    }

    @Test
    void activableCardsWorkAndLimitOneSupportPerTurn() throws InvalidActionException {
        PokemonCard squirtle = PokemonCatalog.createSquirtle();
        squirtle.receiveDamage((short) 30);
        Player p1 = buildPlayer("Gary", squirtle, DeckFactory.createWaterDeck());
        Player p2 = buildPlayer("Ash", PokemonCatalog.createCharmander(), DeckFactory.createFireDeck());
        Game game = new Game(p1, p2);

        AbstractCard potion = ObjectCatalog.createPotion();
        AbstractCard pokeBall = ObjectCatalog.createPokeBall();
        AbstractCard misty = TrainerCatalog.createMisty();
        AbstractCard research = TrainerCatalog.createProfessorResearch();

        p1.getHand().addCard(potion);
        p1.getHand().addCard(pokeBall);
        p1.getHand().addCard(misty);
        p1.getHand().addCard(research);
        p1.prepareTurn(true);

        // Varios objetos en el mismo turno
        p1.playPlayableCard(potion, game, squirtle);
        assertEquals(50, squirtle.getHealthPoints());

        int deckBefore = p1.getDeck().size();
        p1.playPlayableCard(pokeBall, game, null);
        assertEquals(deckBefore - 1, p1.getDeck().size());

        // Soporte Misty
        p1.playPlayableCard(misty, game, squirtle);
        assertEquals(3, squirtle.getAttachedEnergy());

        // Segundo soporte en el mismo turno debe fallar
        assertThrows(InvalidActionException.class, () -> p1.playPlayableCard(research, game, null));
    }

    @Test
    void gameDetectsAllThreeVictoryReasons() {
        // 1. Puntos de premio
        Player p1 = buildPlayer("Ash", PokemonCatalog.createCharmander(), DeckFactory.createFireDeck());
        Player p2 = buildPlayer("Gary", PokemonCatalog.createSquirtle(), DeckFactory.createWaterDeck());
        p1.setPrizePoints((byte) 3);
        Game prizeGame = new Game(p1, p2);
        assertTrue(prizeGame.checkWinner());
        assertEquals(p1, prizeGame.getWinner());
        assertEquals(Game.VictoryReason.PRIZE_POINTS, prizeGame.getVictoryReason());

        // 2. Rival sin Pokémon en juego
        Player p3 = buildPlayer("Ash", PokemonCatalog.createCharmander(), DeckFactory.createFireDeck());
        Player p4 = buildPlayer("Gary", null, DeckFactory.createWaterDeck());
        Game noPokemonGame = new Game(p3, p4);
        assertTrue(noPokemonGame.checkWinner());
        assertEquals(p3, noPokemonGame.getWinner());
        assertEquals(Game.VictoryReason.NO_POKEMON_IN_PLAY, noPokemonGame.getVictoryReason());

        // 3. Mazo vacío al iniciar turno
        Player p5 = buildPlayer("Ash", PokemonCatalog.createCharmander(), new Deck());
        Player p6 = buildPlayer("Gary", PokemonCatalog.createSquirtle(), DeckFactory.createWaterDeck());
        Game emptyDeckGame = new Game(p5, p6);
        emptyDeckGame.setCurrentPlayer(p5);
        assertFalse(emptyDeckGame.startTurn());
        assertTrue(emptyDeckGame.isFinished());
        assertEquals(p6, emptyDeckGame.getWinner());
        assertEquals(Game.VictoryReason.EMPTY_DECK, emptyDeckGame.getVictoryReason());
        assertNull(p5.getDeck().drawCard());
    }
}
