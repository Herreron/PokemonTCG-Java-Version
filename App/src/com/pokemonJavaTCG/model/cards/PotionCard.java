package com.pokemonJavaTCG.model.cards;

import com.pokemonJavaTCG.model.battlesystem.Game;
import com.pokemonJavaTCG.model.battlesystem.Player;

public class PotionCard extends ObjectCard {

    public PotionCard() {
        super("Pocion");
    }

    @Override
    public boolean activateEffect(Game game, Player player, PokemonCard target) {
        if (player == null) {
            return false;
        }

        PokemonCard pokemonToHeal = target;
        if (pokemonToHeal == null) {
            pokemonToHeal = player.getActivePokemon();
        }

        return player.healPokemon(pokemonToHeal, (short) 20);
    }
}