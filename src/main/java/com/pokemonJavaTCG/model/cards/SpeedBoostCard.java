package com.pokemonJavaTCG.model.cards;

import com.pokemonJavaTCG.model.battlesystem.Game;
import com.pokemonJavaTCG.model.battlesystem.Player;

public class SpeedBoostCard extends ObjectCard {

    public SpeedBoostCard() {
        super("Turbo Velocidad");
    }

    @Override
    public boolean activateEffect(Game game, Player player, PokemonCard target) {
        return player != null && player.reduceActiveRetreatCost();
    }
}
