package com.pokemonJavaTCG.model.cards;

import java.util.ArrayList;

public class StageTwoPokemonCard extends PokemonCard {

    public StageTwoPokemonCard(String name, short healthPoints, byte retreatCost,
            ArrayList<Attack> attacks, boolean isEx, String evolvesFrom) {
        super(name, healthPoints, retreatCost, attacks, isEx, evolvesFrom);
    }

    @Override
    public boolean isBasicPokemon() {
        return false;
    }

    @Override
    public String getStageName() {
        return "Fase 2";
    }

    @Override
    public boolean canEvolveFrom(PokemonCard previous) {
        return previous instanceof StageOnePokemonCard
                && getEvolvesFrom() != null
                && getEvolvesFrom().equals(previous.getName());
    }
}
