package com.pokemonJavaTCG.view.components;

import com.pokemonJavaTCG.model.cards.PokemonCard;
import com.pokemonJavaTCG.view.data.VisualPokemonData;
import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

public class PlayerFieldPanel extends JPanel {
    public interface SlotClickListener {
        void slotClicked(PokemonSlotPanel slot);
    }

    private static final Color CARD_COLOR = new Color(208, 214, 222, 235);
    private final PokemonSlotPanel[] slots = new PokemonSlotPanel[3];
    private final PokemonCard[] benchOrder = new PokemonCard[2];
    private final JLabel scoreLabel;
    private final String playerName;

    public PlayerFieldPanel(int owner, String playerName, final SlotClickListener listener) {
        this.playerName = playerName;
        setLayout(null);
        setOpaque(false);

        RoundedPanel scorePanel = new RoundedPanel(25, CARD_COLOR);
        scorePanel.setLayout(null);
        int scoreX = 12;
        if (owner == 1) {
            scoreX = 139;
        }
        scorePanel.setBounds(scoreX, 0, 205, 34);
        add(scorePanel);
        scoreLabel = new JLabel(playerName + ": 0/3", SwingConstants.CENTER);
        scoreLabel.setFont(new Font("SansSerif", Font.BOLD, 17));
        scoreLabel.setBounds(5, 4, 195, 26);
        scorePanel.add(scoreLabel);

        int activeX = 188;
        int benchX = 15;
        if (owner == 1) {
            activeX = 0;
            benchX = 183;
        }
        slots[0] = createSlot(owner, 0, activeX, 98, 168, 92, listener);
        slots[1] = createSlot(owner, 1, benchX, 42, 158, 84, listener);
        slots[2] = createSlot(owner, 2, benchX, 133, 158, 84, listener);
        addFieldLabel("Pokémon activo", activeX + 29, 194, 110);
        addFieldLabel("Pokémon en banca", benchX + 17, 221, 124);
    }

    private PokemonSlotPanel createSlot(int owner, int position, int x, int y, int width, int height,
            final SlotClickListener listener) {
        final PokemonSlotPanel slot = new PokemonSlotPanel(owner, position, CARD_COLOR);
        slot.setBounds(x, y, width, height);
        slot.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent event) {
                listener.slotClicked(slot);
            }
        });
        add(slot);
        return slot;
    }

    private void addFieldLabel(String text, int x, int y, int width) {
        RoundedPanel pill = new RoundedPanel(16, CARD_COLOR);
        pill.setLayout(null);
        pill.setBounds(x, y, width, 20);
        JLabel label = new JLabel(text, SwingConstants.CENTER);
        label.setFont(new Font("SansSerif", Font.BOLD, 11));
        label.setBounds(2, 2, width - 4, 16);
        pill.add(label);
        add(pill);
    }

    public void syncBench(List<PokemonCard> bank, int pendingSlot) {
        List<Integer> freedSlots = new ArrayList<>();
        for (int i = 0; i < benchOrder.length; i++) {
            if (benchOrder[i] != null && !bank.contains(benchOrder[i])) {
                benchOrder[i] = null;
                freedSlots.add(i);
            }
        }
        for (PokemonCard pokemon : bank) {
            if (benchOrder[0] == pokemon || benchOrder[1] == pokemon) {
                continue;
            }
            int slot;
            if (!freedSlots.isEmpty()) {
                slot = freedSlots.remove(0);
            } else if (pendingSlot >= 0 && pendingSlot < benchOrder.length && benchOrder[pendingSlot] == null) {
                slot = pendingSlot;
            } else if (benchOrder[0] == null) {
                slot = 0;
            } else {
                slot = 1;
            }
            benchOrder[slot] = pokemon;
        }
    }

    public PokemonCard getBenchPokemon(int position) {
        return benchOrder[position];
    }

    @Override
    public boolean contains(int x, int y) {
        for (Component component : getComponents()) {
            if (component.isVisible() && component.getBounds().contains(x, y)) {
                return true;
            }
        }
        return false;
    }

    public void setPokemon(int position, VisualPokemonData data) {
        slots[position].setPokemon(data);
    }

    public void setScore(int points, int deckCount) {
        scoreLabel.setText(playerName + ": " + points + "/3 · Mazo " + deckCount);
        scoreLabel.setToolTipText(scoreLabel.getText());
    }
}
