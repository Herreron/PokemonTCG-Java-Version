package com.pokemonJavaTCG.model.cards;

import com.pokemonJavaTCG.model.battlesystem.Game;
import com.pokemonJavaTCG.model.battlesystem.Player;

public class PokeBallCard extends ObjectCard {

    public PokeBallCard() {
        super("Poke Ball");
    }

    @Override
    public boolean activateEffect(Game game, Player player, PokemonCard target) {
        return player != null && player.searchBasicPokemonInDeck();
    }
}