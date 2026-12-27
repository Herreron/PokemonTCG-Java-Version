package com.pokemonJavaTCG.model.battlesystem;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.pokemonJavaTCG.model.cards.AbstractCard;
import com.pokemonJavaTCG.model.cards.PokemonCard;
import com.pokemonJavaTCG.model.cards.PokemonCatalog;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class DeckAndFactoryTest {

    @Test
    void allThemeDecksAreValidAndContainUniqueInstances() {
        List<Deck> decks = List.of(
                DeckFactory.createFireDeck(),
                DeckFactory.createWaterDeck(),
                DeckFactory.createElectricDeck(),
                DeckFactory.createPsychicDeck()
        );

        for (Deck deck : decks) {
            assertNotNull(deck);
            assertEquals(20, deck.size());
            assertTrue(deck.validateDeck());

            List<AbstractCard> cards = deck.getCards();
            for (int i = 0; i < cards.size(); i++) {
                for (int j = i + 1; j < cards.size(); j++) {
                    assertNotSame(cards.get(i), cards.get(j));
                }
            }
        }
    }

    @Test
    void validateDeckRejectsWrongSizeMoreThanTwoCopiesAndTooFewBasics() {
        ArrayList<AbstractCard> nineteenCards = new ArrayList<>();
        for (int i = 0; i < 19; i++) {
            nineteenCards.add(PokemonCatalog.createCharmander());
        }
        assertFalse(new Deck(nineteenCards).validateDeck());

        ArrayList<AbstractCard> twentyOneCards = new ArrayList<>();
        for (int i = 0; i < 21; i++) {
            twentyOneCards.add(PokemonCatalog.createCharmander());
        }
        assertFalse(new Deck(twentyOneCards).validateDeck());

        // 20 cartas válidas en básicos pero 3 copias de Pikachu
        ArrayList<AbstractCard> threeCopies = new ArrayList<>(DeckFactory.createElectricDeck().getCards());
        threeCopies.set(0, PokemonCatalog.createPikachu());
        threeCopies.set(1, PokemonCatalog.createPikachu());
        threeCopies.set(2, PokemonCatalog.createPikachu());
        assertFalse(new Deck(threeCopies).validateDeck());

        // 20 cartas pero solo 4 básicos (2 Charmander + 2 Growlithe)
        ArrayList<AbstractCard> tooFewBasics = new ArrayList<>();
        String[] names = {
            "Charmander", "Charmander", "Growlithe", "Growlithe",
            "Charmeleon", "Charmeleon", "Charizard", "Charizard",
            "Arcanine", "Arcanine", "Raichu", "Raichu",
            "Wartortle", "Wartortle", "Blastoise", "Blastoise",
            "Haunter", "Haunter", "Gengar", "Gengar"
        };
        for (String name : names) {
            tooFewBasics.add(PokemonCatalog.createCardByName(name));
        }
        assertFalse(new Deck(tooFewBasics).validateDeck());
    }

    @Test
    void dealInitialHandAlwaysReturnsFiveCardsWithAtLeastOneBasic() {
        Deck deck = DeckFactory.createFireDeck();
        ArrayList<AbstractCard> hand = deck.dealInitialHand();

        assertEquals(5, hand.size());
        assertEquals(15, deck.size());
        assertTrue(hand.stream().anyMatch(card -> card instanceof PokemonCard p && p.isBasicPokemon()));
    }

    @Test
    void createDeckFromNamesBuildsValidDeckAndRejectsInvalidInputs() throws InvalidDeckException {
        List<String> validNames = DeckFactory.createWaterDeck().getCards().stream()
                .map(AbstractCard::getName)
                .toList();

        Deck restored = DeckFactory.createDeckFromNames(validNames);
        assertEquals(20, restored.size());
        assertTrue(restored.validateDeck());

        assertThrows(InvalidDeckException.class, () -> DeckFactory.createDeckFromNames(List.of()));
        assertThrows(InvalidDeckException.class, () -> DeckFactory.createDeckFromNames(List.of("MissingNo")));

        List<String> tooShort = validNames.subList(0, 10);
        assertThrows(InvalidDeckException.class, () -> DeckFactory.createDeckFromNames(tooShort));
    }
}
