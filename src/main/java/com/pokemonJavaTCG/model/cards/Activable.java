package com.pokemonJavaTCG.model.cards;

import com.pokemonJavaTCG.model.battlesystem.Game;
import com.pokemonJavaTCG.model.battlesystem.Player;

public interface Activable {
    boolean activateEffect(Game game, Player player);
    default boolean activateEffect(Game game, Player player, PokemonCard target) {
        return activateEffect(game, player);
    }
    default boolean requiresWaterTarget() {
        return false;
    }
}