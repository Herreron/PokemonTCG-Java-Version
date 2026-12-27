package com.pokemonJavaTCG.model.persistence;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.pokemonJavaTCG.model.battlesystem.DeckFactory;
import com.pokemonJavaTCG.model.battlesystem.Game;
import com.pokemonJavaTCG.model.battlesystem.Hand;
import com.pokemonJavaTCG.model.battlesystem.Player;
import com.pokemonJavaTCG.model.cards.ObjectCatalog;
import com.pokemonJavaTCG.model.cards.PokemonCard;
import com.pokemonJavaTCG.model.cards.PokemonCatalog;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class PersistenceTest {

    @TempDir
    Path tempDir;

    @Test
    void gameRepositoryRoundTripPreservesFullState() throws IOException, SaveGameNotFoundException, CorruptFileException {
        Path saveFile = tempDir.resolve("partida.txt");
        GameRepository repo = new GameRepository(saveFile.toString());

        PokemonCard charmeleon = PokemonCatalog.createCharmeleon();
        charmeleon.receiveDamage((short) 30);
        charmeleon.setAttachedEnergy((byte) 2);
        PokemonCard growlithe = PokemonCatalog.createGrowlithe();
        Player one = new Player("Ash", DeckFactory.createFireDeck(), new Hand(), new ArrayList<>(), charmeleon, (byte) 1, (byte) 1);
        one.setDeckType("Fuego");
        one.getBank().add(growlithe);
        one.getHand().addCard(ObjectCatalog.createPotion());
        one.discardCard(ObjectCatalog.createPokeBall());
        one.setTurnsStarted((byte) 2);
        one.setHasAttacked(true);
        one.setHasPlayedTrainer(false);
        one.setActiveRetreatCostReduced(true);
        one.markEligibleToEvolve(charmeleon);

        PokemonCard wartortle = PokemonCatalog.createWartortle();
        wartortle.setAttachedEnergy((byte) 1);
        Player two = new Player("Gary", DeckFactory.createWaterDeck(), new Hand(), new ArrayList<>(), wartortle, (byte) 2, (byte) 0);
        two.setDeckType("Agua");
        two.getHand().addCard(PokemonCatalog.createSquirtle());
        two.setTurnsStarted((byte) 1);

        Game game = new Game(one, two);
        game.setCurrentPlayer(one);
        game.setTurnNumber((short) 4);

        String savedPath = repo.saveGame(game, "Ash vs Gary");
        assertTrue(savedPath.endsWith("Ash_vs_Gary.txt"));
        assertTrue(repo.existsSavedGame("Ash_vs_Gary"));
        assertEquals(List.of("Ash_vs_Gary.txt"), repo.listSavedGames());

        Game loaded = repo.loadGame("Ash_vs_Gary.txt");
        assertEquals(4, loaded.getTurnNumber());
        assertEquals("Ash", loaded.getCurrentPlayer().getName());
        assertEquals(1, loaded.getPlayerOne().getPrizePoints());
        assertEquals(2, loaded.getPlayerTwo().getPrizePoints());
        assertEquals("Charmeleon", loaded.getPlayerOne().getActivePokemon().getName());
        assertEquals(60, loaded.getPlayerOne().getActivePokemon().getHealthPoints());
        assertEquals(2, loaded.getPlayerOne().getActivePokemon().getAttachedEnergy());
        assertTrue(loaded.getPlayerOne().isEligibleToEvolve(loaded.getPlayerOne().getActivePokemon()));
        assertTrue(loaded.getPlayerOne().hasAttacked());
        assertTrue(loaded.getPlayerOne().isActiveRetreatCostReduced());
        assertEquals(1, loaded.getPlayerOne().getBank().size());
        assertEquals(1, loaded.getPlayerOne().getDiscardPileSize());
        assertEquals("Poke Ball", loaded.getPlayerOne().peekTopDiscard().getName());
        assertEquals(1, loaded.getPlayerTwo().getHand().size());
        assertEquals("Agua", loaded.getPlayerTwo().getDeckType());
    }

    @Test
    void normalizeFileNameBlocksPathTraversalAndInvalidCharacters() {
        GameRepository repo = new GameRepository(tempDir.resolve("partida.txt").toString());

        assertEquals("Ash_vs_Gary.txt", repo.normalizeFileName("  Ash vs Gary  "));
        assertEquals("match-1.txt", repo.normalizeFileName("match-1.txt"));

        assertNull(repo.normalizeFileName("../hack"));
        assertNull(repo.normalizeFileName("a/b"));
        assertNull(repo.normalizeFileName("   "));
        assertNull(repo.normalizeFileName("nombre;invalido"));
        assertNull(repo.normalizeFileName(null));
    }

    @Test
    void gameRepositoryThrowsDomainExceptionsOnMissingAndCorruptFiles() throws IOException {
        Path missing = tempDir.resolve("missing.txt");
        GameRepository repo = new GameRepository(missing.toString());
        assertThrows(SaveGameNotFoundException.class, repo::loadGame);

        Path corruptTag = tempDir.resolve("bad_tag.txt");
        Files.writeString(corruptTag, "UNKNOWN;1\n");
        assertThrows(CorruptFileException.class, () -> repo.loadGame("bad_tag.txt"));

        Path corruptHp = tempDir.resolve("bad_hp.txt");
        Files.writeString(corruptHp, String.join("\n",
                "TURN;1",
                "CURRENT;1",
                "POINTS;0;0",
                "NAME;1;Ash",
                "DECKTYPE;1;Fuego",
                "ENERGY;1;1",
                "FLAGS;1;false;false;false;1",
                "HAND;1;",
                "DECK;1;",
                "DISCARD;1;",
                "ACTIVE;1;Charmander;999;0;false",
                "NAME;2;Gary",
                "DECKTYPE;2;Agua",
                "ENERGY;2;0",
                "FLAGS;2;false;false;false;0",
                "HAND;2;",
                "DECK;2;",
                "DISCARD;2;",
                "ACTIVE;2;Squirtle;60;0;false"
        ));
        assertThrows(CorruptFileException.class, () -> repo.loadGame("bad_hp.txt"));

        Path corruptBool = tempDir.resolve("bad_bool.txt");
        Files.writeString(corruptBool, Files.readString(corruptHp).replace("false;false;false;1", "si;false;false;1"));
        assertThrows(CorruptFileException.class, () -> repo.loadGame("bad_bool.txt"));
    }

    @Test
    void deckRepositorySavesReplacesAndDetectsCorruption() throws IOException, CorruptFileException {
        Path decksFile = tempDir.resolve("mazos.csv");
        DeckRepository repo = new DeckRepository(decksFile.toString());

        assertFalse(repo.hasDeck("Ash"));
        repo.saveDeck("Ash", List.of("Charmander", "Pocion"), "Fuego");
        assertTrue(repo.hasDeck("Ash"));
        assertEquals(List.of("Charmander", "Pocion"), repo.loadCards("Ash"));
        assertEquals("Fuego", repo.loadEnergy("Ash"));

        // Reemplaza sin duplicar
        repo.saveDeck("Ash", List.of("Squirtle", "Misty"), "Agua");
        assertEquals(1, Files.readAllLines(decksFile).size());
        assertEquals(List.of("Squirtle", "Misty"), repo.loadCards("Ash"));
        assertEquals("Agua", repo.loadEnergy("Ash"));

        Files.writeString(decksFile, "Ash;linea_rota\n");
        assertThrows(CorruptFileException.class, () -> repo.hasDeck("Ash"));
        assertNotNull(decksFile);
    }
}
