package com.pokemonJavaTCG.model.cards;

public class StageOnePokemonCard extends PokemonCard {

    public StageOnePokemonCard(String name, short healthPoints, byte retreatCost,
            java.util.ArrayList<Attack> attacks, boolean isEx, String evolvesFrom) {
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
    if (previous == null) {
        return false;
    }
    if (!previous.isBasicPokemon()) {
        return false;
    }
    if (getEvolvesFrom() == null) {
        return false;
    }
    return getEvolvesFrom().equals(previous.getName());
    }
}   