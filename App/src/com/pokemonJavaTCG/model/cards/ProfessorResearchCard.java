package com.pokemonJavaTCG.model.cards;

import com.pokemonJavaTCG.model.battlesystem.Game;
import com.pokemonJavaTCG.model.battlesystem.Player;

public class ProfessorResearchCard extends TrainerCard {

    public ProfessorResearchCard() {
        super("Investigacion del Profesor", "Soporte");
    }

    @Override
    public boolean activateEffect(Game game, Player player, PokemonCard target) {
        if (player == null) {
            return false;
        }

        return player.useProfessorResearch();
    }
}
