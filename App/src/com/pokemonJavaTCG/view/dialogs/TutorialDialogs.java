package com.pokemonJavaTCG.view.dialogs;

import com.pokemonJavaTCG.model.cards.AbstractCard;
import com.pokemonJavaTCG.model.cards.MistyCard;
import com.pokemonJavaTCG.model.cards.PokeBallCard;
import com.pokemonJavaTCG.model.cards.PotionCard;
import com.pokemonJavaTCG.model.cards.ProfessorResearchCard;
import com.pokemonJavaTCG.model.cards.SpeedBoostCard;
import java.awt.Component;
import javax.swing.JOptionPane;

public final class TutorialDialogs {
    private final Component parent;

    public TutorialDialogs(Component parent) {
        this.parent = parent;
    }

    public void show(String message) {
        JOptionPane.showMessageDialog(parent, message, "Tutorial Pokémon TCG", JOptionPane.INFORMATION_MESSAGE);
    }

    public void showCard(AbstractCard card) {
        String message;
        if (card instanceof PotionCard) {
            message = "Poción cura 20 PS a tu Pokémon activo.";
        } else if (card instanceof PokeBallCard) {
            message = "Poké Ball busca un Pokémon básico en tu mazo y lo añade a tu mano.";
        } else if (card instanceof SpeedBoostCard) {
            message = "Turbo Velocidad reduce en 1 el costo de retirada del Pokémon activo durante este turno.";
        } else if (card instanceof ProfessorResearchCard) {
            message = "Investigación del Profesor descarta el resto de tu mano y roba dos cartas.";
        } else if (card instanceof MistyCard) {
            message = "Misty adjunta hasta tres energías a un Pokémon de Agua propio.";
        } else {
            message = "Selecciona la carta para intentar activar su efecto.";
        }
        show(message + "\nPuedes jugar varios objetos, pero solo un soporte por turno.");
    }
}
