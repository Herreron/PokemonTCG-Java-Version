package com.pokemonJavaTCG.view.panels;

import com.pokemonJavaTCG.util.ResourceManager;
import com.pokemonJavaTCG.view.GuiView;
import com.pokemonJavaTCG.view.audio.BackgroundMusic;
import com.pokemonJavaTCG.view.components.StarterPokeball;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

public class MainMenu extends JPanel {

    private final GuiView view;

    public MainMenu(GuiView view) {
        this.view = view;
        initComponents();
        BackgroundMusic.playIntro();
    }

    private void initComponents() {
        setBackground(new Color(14, 76, 117));
        setLayout(null);

        JPanel whitePanel = new JPanel();
        whitePanel.setBackground(Color.WHITE);
        whitePanel.setBounds(0, 0, 400, 500);
        add(whitePanel);

        JLabel logoLabel = new JLabel();
        logoLabel.setIcon(ResourceManager.loadIcon("/images/windowsAccessories/logo.png", 500, 200));
        logoLabel.setHorizontalAlignment(SwingConstants.CENTER);
        logoLabel.setBounds(150, 30, 500, 200);
        add(logoLabel);
        setComponentZOrder(logoLabel, 0);

        JButton btnQuickMatch = new JButton("Partida Rápida");
        btnQuickMatch.setBounds(300, 240, 200, 40);
        btnQuickMatch.addActionListener(e -> view.startPlayerSetup(false));
        add(btnQuickMatch);
        setComponentZOrder(btnQuickMatch, 0);

        JButton btnTutorial = new JButton("Tutorial");
        btnTutorial.setBounds(300, 290, 200, 40);
        btnTutorial.addActionListener(e -> view.startPlayerSetup(true));
        add(btnTutorial);
        setComponentZOrder(btnTutorial, 0);

        JButton btnLoad = new JButton("Cargar partida");
        btnLoad.setBounds(300, 340, 200, 40);
        btnLoad.addActionListener(e -> view.loadSavedGame());
        add(btnLoad);
        setComponentZOrder(btnLoad, 0);

        JButton btnExit = new JButton("Salir al escritorio");
        btnExit.setBounds(300, 390, 200, 40);
        btnExit.addActionListener(e -> System.exit(0));
        add(btnExit);
        setComponentZOrder(btnExit, 0);

        List<StarterPokeball> starters = new ArrayList<>();
        starters.add(new StarterPokeball("Bulbasaur", "/images/pokemons/grass/bulbasaur.png",
                "/audio/screams/001bulbasaur.wav"));
        starters.add(new StarterPokeball("Charmander", "/images/pokemons/fire/charmander.png",
                "/audio/screams/004charmander.wav"));
        starters.add(new StarterPokeball("Squirtle", "/images/pokemons/water/squirtle.png",
                "/audio/screams/007squirtle.wav"));
        Collections.shuffle(starters);
        for (int i = 0; i < starters.size(); i++) {
            StarterPokeball starter = starters.get(i);
            starter.setBounds(630 + i * 50, 430, 40, 40);
            add(starter);
            setComponentZOrder(starter, 0);
        }
    }
}
