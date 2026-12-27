package com.pokemonJavaTCG.model.cards;

import java.util.ArrayList;

public abstract class PokemonCard extends AbstractCard {

    private short healthPoints;
    private final short maxHealthPoints;
    private byte retreatCost;
    private ArrayList<Attack> attacks;
    private boolean isEx;
    private byte attachedEnergy;
    private final String evolvesFrom;
    private Type type = Type.COLORLESS;

    public PokemonCard(String name, short healthPoints, byte retreatCost,
            ArrayList<Attack> attacks, boolean isEx) {
        this(name, healthPoints, retreatCost, attacks, isEx, null);
    }

    public PokemonCard(String name, short healthPoints, byte retreatCost,
            ArrayList<Attack> attacks, boolean isEx, String evolvesFrom) {
        super(name, "Pokemon");
        this.healthPoints = (short) Math.max(0, healthPoints);
        this.maxHealthPoints = this.healthPoints;
        this.retreatCost = (byte) Math.max(0, retreatCost);
        this.attacks = attacks != null ? attacks : new ArrayList<>();
        this.isEx = isEx;
        this.attachedEnergy = 0;
        this.evolvesFrom = evolvesFrom;
    }

    public PokemonCard(String name, short healthPoints, byte retreatCost,
            ArrayList<Attack> attacks, boolean isEx, String evolvesFrom, Type type) {
        this(name, healthPoints, retreatCost, attacks, isEx, evolvesFrom);
        setType(type);
    }

    public PokemonCard() {
        super("", "Pokemon");
        this.healthPoints = 0;
        this.maxHealthPoints = 0;
        this.retreatCost = 0;
        this.attacks = new ArrayList<>();
        this.isEx = false;
        this.attachedEnergy = 0;
        this.evolvesFrom = null;
        this.type = Type.COLORLESS;
    }

    public short getHealthPoints() {
        return healthPoints;
    }

    public short getMaxHealthPoints() {
        return maxHealthPoints;
    }

    public byte getRetreatCost() {
        return retreatCost;
    }

    public ArrayList<Attack> getAttacks() {
        return attacks;
    }

    public boolean isEx() {
        return isEx;
    }

    public byte getAttachedEnergy() {
        return attachedEnergy;
    }

    public String getEvolvesFrom() {
        return evolvesFrom;
    }

    public Type getType() {
        return type;
    }

    public void setType(Type type) {
        if (type != null) {
            this.type = type;
        }
    }

    public abstract boolean isBasicPokemon();

    public abstract String getStageName();

    public boolean canEvolveFrom(PokemonCard previous) {
        return false;
    }

    public void setAttachedEnergy(byte attachedEnergy) {
        this.attachedEnergy = (byte) Math.max(0, attachedEnergy);
    }

    public void receiveDamage(short amount) {
        if (amount > 0) {
            healthPoints = (short) Math.max(0, healthPoints - amount);
        }
    }

    public void receiveDamage(short amount, Type attackerType) {
        int total = amount;
        if (attackerType != null && type.isWeakTo(attackerType)) {
            total += Type.WEAKNESS_BONUS;
        }
        receiveDamage((short) Math.min(Short.MAX_VALUE, total));
    }

    public void heal(short amount) {
        if (amount > 0) {
            healthPoints = (short) Math.min(maxHealthPoints, healthPoints + amount);
        }
    }

    public boolean isDefeated() {
        return healthPoints <= 0;
    }

    public byte calculatePrizePoints() {
        return isEx ? (byte) 2 : (byte) 1;
    }

    @Override
    public String toString() {
        StringBuilder description = new StringBuilder();
        description.append(getName())
                .append(" (").append(getStageName()).append(")")
                .append(", ").append(healthPoints).append('/').append(maxHealthPoints).append(" PS");
        if (evolvesFrom != null) {
            description.append(", evoluciona de ").append(evolvesFrom);
        }
        return description.toString();
    }
}
