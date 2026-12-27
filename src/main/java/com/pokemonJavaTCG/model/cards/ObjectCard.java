package com.pokemonJavaTCG.model.cards;

import com.pokemonJavaTCG.model.battlesystem.Game;
import com.pokemonJavaTCG.model.battlesystem.Player;

public abstract class ObjectCard extends AbstractCard implements Activable {

    public ObjectCard(String name) {
        super(name, "Objeto");
    }

    @Override
    public boolean activateEffect(Game game, Player player) {
        return activateEffect(game, player, null);
    }

    @Override
    public abstract boolean activateEffect(Game game, Player player, PokemonCard target);
}