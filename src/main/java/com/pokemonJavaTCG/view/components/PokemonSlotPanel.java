package com.pokemonJavaTCG.view.components;

import com.pokemonJavaTCG.util.ResourceManager;
import com.pokemonJavaTCG.view.Rescalable;
import com.pokemonJavaTCG.view.ScaleManager;
import com.pokemonJavaTCG.view.data.VisualPokemonData;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import javax.swing.ImageIcon;
import javax.swing.JLabel;
import javax.swing.SwingConstants;

public class PokemonSlotPanel extends RoundedPanel implements Rescalable {

    private int owner;
    private int slotType;
    private VisualPokemonData data;

    private JLabel nameLabel;
    private JLabel spriteLabel;
    private JLabel hpLabel;
    private JLabel energyLabel;
    private JLabel retreatLabel;

    public PokemonSlotPanel(int owner, int slotType, Color bgColor) {
        super(28, bgColor);
        this.owner = owner;
        this.slotType = slotType;
        setLayout(null);
        setCursor(new Cursor(Cursor.HAND_CURSOR));

        nameLabel = new JLabel("");
        nameLabel.setFont(new Font("SansSerif", Font.BOLD, 12));
        nameLabel.setBounds(12, 6, 145, 16);
        add(nameLabel);

        spriteLabel = new JLabel("", SwingConstants.CENTER);
        spriteLabel.putClientProperty(ScaleManager.DYNAMIC_ICON_KEY, Boolean.TRUE);
        spriteLabel.setBounds(8, 24, 54, 54);
        add(spriteLabel);

        hpLabel = new JLabel("");
        hpLabel.setFont(new Font("SansSerif", Font.PLAIN, 11));
        hpLabel.setBounds(66, 24, 95, 16);
        add(hpLabel);

        energyLabel = new JLabel("");
        energyLabel.setFont(new Font("SansSerif", Font.PLAIN, 11));
        energyLabel.putClientProperty(ScaleManager.DYNAMIC_ICON_KEY, Boolean.TRUE);
        energyLabel.setBounds(66, 41, 90, 22);
        add(energyLabel);

        retreatLabel = new JLabel("");
        retreatLabel.setFont(new Font("SansSerif", Font.PLAIN, 11));
        retreatLabel.setBounds(66, 65, 90, 16);
        add(retreatLabel);
    }

    public int getOwner() {
        return owner;
    }

    public int getSlotType() {
        return slotType;
    }

    public VisualPokemonData getData() {
        return data;
    }

    public void setPokemon(VisualPokemonData data) {
        this.data = data;
        refresh();
    }

    public void refresh() {
        if (data == null) {
            nameLabel.setText("");
            spriteLabel.setIcon(null);
            hpLabel.setText("");
            energyLabel.setText("");
            energyLabel.setIcon(null);
            energyLabel.setToolTipText(null);
            retreatLabel.setText("");
        } else {
            nameLabel.setText(data.getName() + " · " + data.getStage());
            hpLabel.setText("PS: " + data.getCurrentHp() + "/" + data.getMaxHp());
            int energySize = ScaleManager.getInstance().scaleMin(22);
            String energyPath = "/images/typesPokemons/teraTypes/Tera" + data.getEnergyType() + ".png";
            if ("Normal".equals(data.getEnergyType())) {
                energyPath = "/images/typesPokemons/typesEnergy/Normal.png";
            }
            ImageIcon energyIcon = ResourceManager.loadIcon(energyPath, energySize, energySize);
            energyLabel.setIcon(energyIcon);
            if (energyIcon == null) {
                energyLabel.setText(data.getEnergyDisplayName() + " " + data.getEnergyCount());
            } else {
                energyLabel.setText(Integer.toString(data.getEnergyCount()));
            }
            energyLabel.setToolTipText("Energía " + data.getEnergyDisplayName() + " adjunta");
            retreatLabel.setText("Retirada: " + data.getRetreatCost());
            int spriteSize = ScaleManager.getInstance().scaleMin(50);
            ImageIcon icon = ResourceManager.loadSprite(data.getSpritePath(), spriteSize, spriteSize);
            spriteLabel.setIcon(icon);
        }
        repaint();
    }

    @Override
    public void onScaleChanged() {
        refresh();
    }
}
