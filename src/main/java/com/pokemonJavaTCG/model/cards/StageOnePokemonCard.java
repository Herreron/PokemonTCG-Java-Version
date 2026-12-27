package com.pokemonJavaTCG.model.cards;

import java.util.ArrayList;

public class StageOnePokemonCard extends PokemonCard {

    public StageOnePokemonCard(String name, short healthPoints, byte retreatCost,
            ArrayList<Attack> attacks, boolean isEx, String evolvesFrom) {
        super(name, healthPoints, retreatCost, attacks, isEx, evolvesFrom);
    }

    @Override
    public boolean isBasicPokemon() {
        return false;
    }

    @Override
    public String getStageName() {
        return "Fase 1";
    }

    @Override
    public boolean canEvolveFrom(PokemonCard previous) {
        return previous != null
                && previous.isBasicPokemon()
                && getEvolvesFrom() != null
                && getEvolvesFrom().equals(previous.getName());
    }
}
