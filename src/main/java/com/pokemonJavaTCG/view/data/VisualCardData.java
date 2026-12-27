package com.pokemonJavaTCG.view.data;

public final class VisualCardData {
    private final String name;
    private final String spritePath;

    public VisualCardData(String name, String spritePath) {
        this.name = name;
        this.spritePath = spritePath;
    }

    public String getName() { return name; }
    public String getSpritePath() { return spritePath; }
}
