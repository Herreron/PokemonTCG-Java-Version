package com.pokemonJavaTCG.view.data;

public final class VisualPokemonData {
    private final String name;
    private final String spritePath;
    private final String audioPath;
    private final int currentHp;
    private final int maxHp;
    private final String energyDisplayName;
    private final String energyType;
    private final int energyCount;
    private final int retreatCost;
    private final String stage;

    public VisualPokemonData(String name, String spritePath, String audioPath, int currentHp, int maxHp,
            String energyType, String energyDisplayName, int energyCount, int retreatCost, String stage) {
        this.name = name;
        this.spritePath = spritePath;
        this.audioPath = audioPath;
        this.currentHp = currentHp;
        this.maxHp = maxHp;
        this.energyDisplayName = energyDisplayName;
        this.energyType = energyType;
        this.energyCount = energyCount;
        this.retreatCost = retreatCost;
        this.stage = stage;
    }

    public String getName() { return name; }
    public String getSpritePath() { return spritePath; }
    public String getAudioPath() { return audioPath; }
    public int getCurrentHp() { return currentHp; }
    public int getMaxHp() { return maxHp; }
    public String getEnergyDisplayName() { return energyDisplayName; }
    public String getEnergyType() { return energyType; }
    public int getEnergyCount() { return energyCount; }
    public int getRetreatCost() { return retreatCost; }
    public String getStage() { return stage; }
}
