package com.pokemonJavaTCG.model.cards;

import com.pokemonJavaTCG.model.battlesystem.Game;
import com.pokemonJavaTCG.model.battlesystem.Player;

public abstract class TrainerCard extends AbstractCard implements Activable {

    private final String trainerType; // "Soporte" u "Objeto"

    public TrainerCard(String name, String trainerType) {
        super(name, "Trainer");
        this.trainerType = trainerType;
    }

    public String getTrainerType() {
        return trainerType;
    }

    public boolean isSupport() {
        return "Soporte".equals(trainerType);
    }

    @Override
    public boolean activateEffect(Game game, Player player) {
        return activateEffect(game, player, null);
    }

    @Override
    public abstract boolean activateEffect(Game game, Player player, PokemonCard target);
}