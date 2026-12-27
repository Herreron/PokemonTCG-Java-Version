package com.pokemonJavaTCG.view.data;

import com.pokemonJavaTCG.model.cards.AbstractCard;
import com.pokemonJavaTCG.model.cards.PokemonCard;
import com.pokemonJavaTCG.model.cards.Type;
import java.util.Map;

public final class PokemonMediaCatalog {

    private static final Map<String, Integer> POKEDEX_NUMBERS = Map.ofEntries(
            Map.entry("Charmander", 4),
            Map.entry("Charmeleon", 5),
            Map.entry("Charizard", 6),
            Map.entry("Squirtle", 7),
            Map.entry("Wartortle", 8),
            Map.entry("Blastoise", 9),
            Map.entry("Pikachu", 25),
            Map.entry("Raichu", 26),
            Map.entry("Jigglypuff", 39),
            Map.entry("Wigglytuff", 40),
            Map.entry("Psyduck", 54),
            Map.entry("Golduck", 55),
            Map.entry("Growlithe", 58),
            Map.entry("Arcanine", 59),
            Map.entry("Gastly", 92),
            Map.entry("Haunter", 93),
            Map.entry("Gengar", 94),
            Map.entry("Electabuzz", 125),
            Map.entry("Magikarp", 129),
            Map.entry("Gyarados", 130),
            Map.entry("Snorlax", 143),
            Map.entry("Articuno ex", 144),
            Map.entry("Zapdos ex", 145),
            Map.entry("Moltres ex", 146),
            Map.entry("Mewtwo ex", 150)
    );

    private static final Map<String, String> NON_POKEMON_SPRITES = Map.of(
            "Pocion", "/images/objects/potion.png",
            "Poción", "/images/objects/potion.png",
            "Poke Ball", "/images/objects/pokeball.png",
            "Turbo Velocidad", "/images/objects/x-speed.png",
            "Investigacion del Profesor", "/images/trainers/oak.png",
            "Misty", "/images/trainers/misty.png"
    );

    private PokemonMediaCatalog() {
    }

    public static String getImagePath(PokemonCard pokemon) {
        if (pokemon == null || pokemon.getName() == null || pokemon.getName().isEmpty()) {
            return null;
        }
        return "/images/pokemons/" + folderForType(pokemon.getType()) + "/" + normalizeFileName(pokemon.getName()) + ".png";
    }

    public static String getAudioPath(PokemonCard pokemon) {
        if (pokemon == null || pokemon.getName() == null || pokemon.getName().isEmpty()) {
            return null;
        }
        Integer pokedexNumber = POKEDEX_NUMBERS.get(pokemon.getName());
        if (pokedexNumber == null) {
            return null;
        }
        return String.format("/audio/screams/%03d%s.wav", pokedexNumber, normalizeFileName(pokemon.getName()));
    }

    public static String getCardSpritePath(AbstractCard card) {
        if (card == null) {
            return null;
        }
        if (card instanceof PokemonCard pokemon) {
            return getImagePath(pokemon);
        }
        return NON_POKEMON_SPRITES.get(card.getName());
    }

    private static String normalizeFileName(String pokemonName) {
        return pokemonName.toLowerCase().replace(" ex", "");
    }

    private static String folderForType(Type type) {
        if (type == null) {
            return "uncolored";
        }
        return switch (type) {
            case FIRE -> "fire";
            case WATER -> "water";
            case ELECTRIC -> "electric";
            case PSYCHIC -> "psico";
            default -> "uncolored";
        };
    }
}
