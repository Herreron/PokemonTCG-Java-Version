package com.pokemonJavaTCG.model.cards;

import com.pokemonJavaTCG.model.battlesystem.Game;
import com.pokemonJavaTCG.model.battlesystem.Player;

public class MistyCard extends TrainerCard {

    public MistyCard() {
        super("Misty", "Soporte");
    }

    @Override
    public boolean requiresWaterTarget() {
        return true;
    }

    @Override
    public boolean activateEffect(Game game, Player player, PokemonCard target) {
        if (player == null) {
            return false;
        }

        return player.attachWaterEnergy(target, (byte) 3) > 0;
    }
}