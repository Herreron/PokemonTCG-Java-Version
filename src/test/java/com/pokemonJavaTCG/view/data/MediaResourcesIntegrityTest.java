package com.pokemonJavaTCG.view.data;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import com.pokemonJavaTCG.model.cards.ObjectCatalog;
import com.pokemonJavaTCG.model.cards.PokemonCard;
import com.pokemonJavaTCG.model.cards.PokemonCatalog;
import com.pokemonJavaTCG.model.cards.TrainerCatalog;
import com.pokemonJavaTCG.util.ResourceManager;
import java.net.URL;
import java.util.List;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import org.junit.jupiter.api.Test;

class MediaResourcesIntegrityTest {

    @Test
    void allCatalogPokemonHaveExistingImagesAndPlayableAudio() {
        for (PokemonCard pokemon : PokemonCatalog.createAllPokemonCards()) {
            String imagePath = PokemonMediaCatalog.getImagePath(pokemon);
            String audioPath = PokemonMediaCatalog.getAudioPath(pokemon);

            assertNotNull(imagePath, "Missing image path for " + pokemon.getName());
            assertNotNull(audioPath, "Missing audio path for " + pokemon.getName());
            assertNotNull(ResourceManager.findResource(imagePath), "Image not found: " + imagePath);
            assertReadableWav(audioPath);
        }
    }

    @Test
    void allObjectsAndTrainersHaveExistingSprites() {
        ObjectCatalog.createAllObjectCards().forEach(card -> {
            String path = PokemonMediaCatalog.getCardSpritePath(card);
            assertNotNull(path, "Missing sprite path for " + card.getName());
            assertNotNull(ResourceManager.findResource(path), "Sprite not found: " + path);
        });

        TrainerCatalog.createAllTrainerCards().forEach(card -> {
            String path = PokemonMediaCatalog.getCardSpritePath(card);
            assertNotNull(path, "Missing sprite path for " + card.getName());
            assertNotNull(ResourceManager.findResource(path), "Sprite not found: " + path);
        });
    }

    @Test
    void menuStartersBackgroundsAndSoundtracksAreValid() {
        List<String> images = List.of(
                "/images/pokemons/grass/bulbasaur.png",
                "/images/backgrounds/Bosque_Verde_HGSS.png",
                "/images/backgrounds/Calle_Victoria_PB_HGSS.png",
                "/images/backgrounds/Hearthome_Gym_Battlefield.png",
                "/images/windowsAccessories/logo.png",
                "/images/windowsAccessories/logo2.png",
                "/images/windowsAccessories/logo3.png",
                "/images/windowsAccessories/pokeball.png"
        );
        for (String image : images) {
            assertNotNull(ResourceManager.findResource(image), "Missing image: " + image);
        }

        List<String> wavs = List.of(
                "/audio/screams/001bulbasaur.wav",
                "/audio/intros/Music_Intro_1.wav",
                "/audio/battleSongs/SoundtrackCombatGen1.wav"
        );
        for (String wav : wavs) {
            assertReadableWav(wav);
        }
    }

    private void assertReadableWav(String path) {
        URL url = ResourceManager.findResource(path);
        assertNotNull(url, "WAV not found: " + path);
        assertDoesNotThrow(() -> {
            try (AudioInputStream stream = AudioSystem.getAudioInputStream(url)) {
                assertNotNull(stream.getFormat());
            }
        }, "Unreadable WAV: " + path);
    }
}
