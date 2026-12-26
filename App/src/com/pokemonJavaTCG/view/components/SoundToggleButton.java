package com.pokemonJavaTCG.view.components;

import com.pokemonJavaTCG.util.ResourceManager;
import com.pokemonJavaTCG.view.audio.AudioManager;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;

public final class SoundToggleButton extends JButton {
    private final AudioManager audio;
    private final ImageIcon soundIcon;
    private final ImageIcon muteIcon;

    public SoundToggleButton(AudioManager audio) {
        this.audio = audio;
        soundIcon = ResourceManager.loadIcon("/images/windowsAccessories/sound.png", 22, 22);
        muteIcon = ResourceManager.loadIcon("/images/windowsAccessories/mute.png", 22, 22);
        setPreferredSize(new Dimension(28, 28));
        setBackground(Color.WHITE);
        setBorder(BorderFactory.createLineBorder(Color.GRAY));
        setMargin(new Insets(0, 0, 0, 0));
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent event) {
                audio.setMuted(!audio.isMuted());
                updateState();
            }
        });
        updateState();
    }

    private void updateState() {
        boolean muted = audio.isMuted();
        ImageIcon icon;
        String label;
        String fallback;
        if (muted) {
            icon = muteIcon;
            label = "Activar sonido";
            fallback = "M";
        } else {
            icon = soundIcon;
            label = "Silenciar sonido";
            fallback = "S";
        }
        setIcon(icon);
        if (icon == null) {
            setText(fallback);
        } else {
            setText(null);
        }
        setToolTipText(label);
        getAccessibleContext().setAccessibleName(label);
    }
}
