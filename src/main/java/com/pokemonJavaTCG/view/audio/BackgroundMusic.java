package com.pokemonJavaTCG.view.audio;

public final class BackgroundMusic {
    private static final String INTRO_TRACK = "/audio/intros/Music_Intro_1.wav";
    private static final String BATTLE_TRACK = "/audio/battleSongs/SoundtrackCombatGen1.wav";

    private BackgroundMusic() {
    }

    public static void playIntro() {
        AudioManager.getInstance().playMusic(INTRO_TRACK);
    }

    public static void playBattle() {
        AudioManager.getInstance().playMusic(BATTLE_TRACK);
    }

    public static void stop() {
        AudioManager.getInstance().stopMusic();
    }
}
