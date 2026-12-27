package com.pokemonJavaTCG.view;

import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JPanel;

public final class ThemeManager {

    public static final String THEME_POKEBALL = "Pokeball RED (default)";
    public static final String THEME_SUPERBALL = "Superball BLUE";
    public static final String THEME_ULTRABALL = "Ultraball YELLOW";
    public static final String THEME_MASTERBALL = "Masterball PURPLE";

    private static final Color COLOR_POKEBALL = new Color(255, 56, 49);
    private static final Color COLOR_SUPERBALL = new Color(41, 121, 214);
    private static final Color COLOR_ULTRABALL = new Color(235, 190, 20);
    private static final Color COLOR_MASTERBALL = new Color(138, 63, 180);

    private static final ThemeManager INSTANCE = new ThemeManager();

    private final List<JPanel> registeredBars = new ArrayList<>();
    private String currentThemeName = THEME_POKEBALL;
    private Color currentBarColor = COLOR_POKEBALL;
    private boolean fullScreenEnabled = false;

    private ThemeManager() {
    }

    public static ThemeManager getInstance() {
        return INSTANCE;
    }

    public String[] getAvailableThemes() {
        return new String[] {
            THEME_POKEBALL,
            THEME_SUPERBALL,
            THEME_ULTRABALL,
            THEME_MASTERBALL
        };
    }

    public String getCurrentThemeName() {
        return currentThemeName;
    }

    public Color getCurrentBarColor() {
        return currentBarColor;
    }

    public boolean isFullScreenEnabled() {
        return fullScreenEnabled;
    }

    public void setFullScreenEnabled(boolean enabled) {
        this.fullScreenEnabled = enabled;
    }

    // Registra una barra para aplicarle el color actual y actualizarla al cambiar de tema
    public void registerBarPanel(JPanel panel) {
        if (panel == null) {
            return;
        }
        if (!registeredBars.contains(panel)) {
            registeredBars.add(panel);
        }
        panel.setBackground(currentBarColor);
        panel.repaint();
    }

    public void setTheme(String themeName) {
        if (themeName == null) {
            return;
        }
        if (themeName.equals(THEME_SUPERBALL)) {
            currentThemeName = THEME_SUPERBALL;
            currentBarColor = COLOR_SUPERBALL;
        } else if (themeName.equals(THEME_ULTRABALL)) {
            currentThemeName = THEME_ULTRABALL;
            currentBarColor = COLOR_ULTRABALL;
        } else if (themeName.equals(THEME_MASTERBALL)) {
            currentThemeName = THEME_MASTERBALL;
            currentBarColor = COLOR_MASTERBALL;
        } else {
            currentThemeName = THEME_POKEBALL;
            currentBarColor = COLOR_POKEBALL;
        }

        for (JPanel panel : registeredBars) {
            panel.setBackground(currentBarColor);
            panel.repaint();
        }
    }
}