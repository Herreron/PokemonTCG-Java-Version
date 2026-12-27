package com.pokemonJavaTCG.model.cards;

import java.util.ArrayList;

public class BasicPokemonCard extends PokemonCard {

    public BasicPokemonCard() {
        super();
    }

    public BasicPokemonCard(String name, short healthPoints, byte retreatCost,
            ArrayList<Attack> attacks, boolean isEx) {
        super(name, healthPoints, retreatCost, attacks, isEx);
    }

    @Override
    public boolean isBasicPokemon() {
        return true;
    }

    @Override
    public String getStageName() {
        return "Básico";
    }
}
