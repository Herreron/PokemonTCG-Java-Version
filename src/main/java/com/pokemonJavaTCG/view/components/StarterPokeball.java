package com.pokemonJavaTCG.view.components;

import com.pokemonJavaTCG.util.ResourceManager;
import com.pokemonJavaTCG.view.Rescalable;
import com.pokemonJavaTCG.view.ScaleManager;
import com.pokemonJavaTCG.view.audio.AudioManager;
import java.awt.Cursor;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.ImageIcon;
import javax.swing.JLabel;
import javax.swing.SwingConstants;

public class StarterPokeball extends JLabel implements Rescalable {
    private final String pokemonName;
    private final String spritePath;
    private final String audioPath;
    private boolean revealed;

    public StarterPokeball(String pokemonName, String spritePath, String audioPath) {
        super("", SwingConstants.CENTER);
        this.pokemonName = pokemonName;
        this.spritePath = spritePath;
        this.audioPath = audioPath;
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        putClientProperty(ScaleManager.DYNAMIC_ICON_KEY, Boolean.TRUE);
        setToolTipText("Haz clic para descubrir un Pokémon");
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent event) {
                if (!revealed) {
                    revealed = true;
                    setToolTipText(pokemonName);
                    onScaleChanged();
                }
                AudioManager.getInstance().playEffect(StarterPokeball.this.audioPath);
            }
        });
        onScaleChanged();
    }

    @Override
    public void onScaleChanged() {
        int size = ScaleManager.getInstance().scaleMin(40);
        ImageIcon icon;
        if (revealed) {
            icon = ResourceManager.loadSprite(spritePath, size, size);
        } else {
            icon = ResourceManager.loadIcon("/images/windowsAccessories/pokeball.png", size, size);
        }
        setIcon(icon);
        if (icon == null && revealed) {
            setText(pokemonName);
        } else if (icon == null) {
            setText("Poké Ball");
        } else {
            setText("");
        }
    }
}
