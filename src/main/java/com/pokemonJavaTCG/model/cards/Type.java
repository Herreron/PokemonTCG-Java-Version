package com.pokemonJavaTCG.model.cards;

public enum Type {
    GRASS,
    FIRE,
    WATER,
    ELECTRIC,
    PSYCHIC,
    FIGHTING,
    DARKNESS,
    METAL,
    DRAGON,
    COLORLESS;

    public static final short WEAKNESS_BONUS = 20;

    ///Indica si el tipo de este Pokemon es debil al tipo del ataque recibido.
    public boolean isWeakTo(Type attacker) {
        switch (this) {
            case WATER:
                return attacker == ELECTRIC;
            case FIRE:
                return attacker == WATER;
            case COLORLESS:
                return attacker == PSYCHIC;
            default:
                return false;
        }
    }
}