package com.pokemonJavaTCG.model.cards;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class TypeAndPokemonCardTest {

    @Test
    void weaknessTableMatchesPocketRules() {
        assertTrue(Type.FIRE.isWeakTo(Type.WATER));
        assertTrue(Type.WATER.isWeakTo(Type.ELECTRIC));
        assertTrue(Type.COLORLESS.isWeakTo(Type.PSYCHIC));

        assertFalse(Type.FIRE.isWeakTo(Type.ELECTRIC));
        assertFalse(Type.WATER.isWeakTo(Type.FIRE));
        assertFalse(Type.PSYCHIC.isWeakTo(Type.WATER));
        assertFalse(Type.ELECTRIC.isWeakTo(Type.COLORLESS));
    }

    @Test
    void receiveDamageAppliesWeaknessBonusAndClampsAtZero() {
        PokemonCard charmander = PokemonCatalog.createCharmander();
        assertEquals(60, charmander.getHealthPoints());

        charmander.receiveDamage((short) 20, Type.WATER);
        assertEquals(20, charmander.getHealthPoints());
        assertFalse(charmander.isDefeated());

        charmander.receiveDamage((short) 50, Type.FIRE);
        assertEquals(0, charmander.getHealthPoints());
        assertTrue(charmander.isDefeated());
    }

    @Test
    void healDoesNotExceedMaxHealthPoints() {
        PokemonCard pikachu = PokemonCatalog.createPikachu();
        pikachu.receiveDamage((short) 30);
        assertEquals(30, pikachu.getHealthPoints());

        pikachu.heal((short) 20);
        assertEquals(50, pikachu.getHealthPoints());

        pikachu.heal((short) 100);
        assertEquals(60, pikachu.getHealthPoints());
    }

    @Test
    void prizePointsDependOnExStatus() {
        PokemonCard pikachu = PokemonCatalog.createPikachu();
        PokemonCard mewtwoEx = PokemonCatalog.createMewtwoEx();

        assertEquals(1, pikachu.calculatePrizePoints());
        assertEquals(2, mewtwoEx.calculatePrizePoints());
    }

    @Test
    void evolutionStagesEnforceValidLineage() {
        PokemonCard charmander = PokemonCatalog.createCharmander();
        PokemonCard charmeleon = PokemonCatalog.createCharmeleon();
        PokemonCard charizard = PokemonCatalog.createCharizard();
        PokemonCard squirtle = PokemonCatalog.createSquirtle();

        assertTrue(charmander.isBasicPokemon());
        assertFalse(charmeleon.isBasicPokemon());
        assertFalse(charizard.isBasicPokemon());

        assertTrue(charmeleon.canEvolveFrom(charmander));
        assertTrue(charizard.canEvolveFrom(charmeleon));

        assertFalse(charizard.canEvolveFrom(charmander));
        assertFalse(charmeleon.canEvolveFrom(squirtle));
        assertFalse(charmeleon.canEvolveFrom(null));
        assertFalse(charmander.canEvolveFrom(charmander));
    }

    @Test
    void activableCardsExposeCorrectWaterTargetFlag() {
        assertTrue(TrainerCatalog.createMisty().requiresWaterTarget());
        assertFalse(TrainerCatalog.createProfessorResearch().requiresWaterTarget());
        assertFalse(ObjectCatalog.createPotion().requiresWaterTarget());
        assertFalse(ObjectCatalog.createPokeBall().requiresWaterTarget());
        assertFalse(ObjectCatalog.createSpeedBoost().requiresWaterTarget());
    }
}
