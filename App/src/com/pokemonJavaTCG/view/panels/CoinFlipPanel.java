package com.pokemonJavaTCG.view.panels;

import com.pokemonJavaTCG.util.ResourceManager;
import com.pokemonJavaTCG.view.GuiView;
import com.pokemonJavaTCG.view.Rescalable;
import com.pokemonJavaTCG.view.ScaleManager;
import com.pokemonJavaTCG.view.ThemeManager;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.Timer;

public class CoinFlipPanel extends JPanel implements Rescalable {

    private static final String HEADS_IMAGE_PATH = "/images/windowsAccessories/moneda_cara.png";
    private static final String TAILS_IMAGE_PATH = "/images/windowsAccessories/moneda_sello.png";
    private static final int TOTAL_FRAMES = 18;
    private static final int COIN_DIAMETER = 170;

    private JPanel redPaneltop;
    private JPanel redPanelbottom;
    private JPanel bluePanelVerticalRight;
    private JLabel pokeballsVerticales;
    private JLabel logoSmall;

    private JLabel startMessage;
    private JLabel winnerTitle;
    private JLabel lblGanador;
    private JButton btnAccion;
    private CoinCanvas coinCanvas;

    private Timer animationTimer;
    private ImageIcon headsImage;
    private ImageIcon tailsImage;

    private int currentFrame;
    private double verticalScale = 1.0;
    private boolean showingHeads = true;
    private boolean monedaLanzada = false;
    private boolean empiezaJugador1 = true;
    private String ganador = "";

    private GuiView view;
    private String nombreP1;
    private String deckP1;
    private String nombreP2;
    private String deckP2;

    public CoinFlipPanel(GuiView view, String nombreP1, String deckP1, String nombreP2, String deckP2) {
        this.view = view;
        this.nombreP1 = nombreP1;
        this.deckP1 = deckP1;
        this.nombreP2 = nombreP2;
        this.deckP2 = deckP2;
        initComponents();
    }

    private void initComponents() {
        setBackground(Color.WHITE);
        setLayout(null);

        // Paneles de colores
        bluePanelVerticalRight = new JPanel();
        bluePanelVerticalRight.setBackground(new Color(14, 76, 117));
        bluePanelVerticalRight.setBounds(700, 0, 100, 500);
        add(bluePanelVerticalRight);

        redPaneltop = new JPanel();
        ThemeManager.getInstance().registerBarPanel(redPaneltop);
        redPaneltop.setBounds(0, 0, 700, 110);
        add(redPaneltop);

        redPanelbottom = new JPanel();
        ThemeManager.getInstance().registerBarPanel(redPanelbottom);
        redPanelbottom.setLayout(null);
        redPanelbottom.setBounds(0, 390, 700, 110);
        add(redPanelbottom);

        // Decoraciones laterales
        pokeballsVerticales = new JLabel("", SwingConstants.CENTER);
        ImageIcon iconPokeballs = ResourceManager.loadIcon("/images/windowsAccessories/vertical_pokeballs_recortadas.png", 100, 380);
        if (iconPokeballs != null) pokeballsVerticales.setIcon(iconPokeballs);
        pokeballsVerticales.setBounds(700, 5, 100, 380);
        add(pokeballsVerticales);
        setComponentZOrder(pokeballsVerticales, 0);

        logoSmall = new JLabel();
        ImageIcon iconLogo2 = ResourceManager.loadIcon("/images/windowsAccessories/logo2.png", 90, 90);
        if (iconLogo2 != null) logoSmall.setIcon(iconLogo2);
        logoSmall.setBounds(705, 395, 90, 90);
        add(logoSmall);
        setComponentZOrder(logoSmall, 0);

        // Textos y moneda
        startMessage = new JLabel("Lanza la moneda", SwingConstants.CENTER);
        startMessage.setFont(new Font("SansSerif", Font.BOLD, 22));
        startMessage.setBounds(30, 210, 195, 70);
        add(startMessage);
        setComponentZOrder(startMessage, 0);

        winnerTitle = new JLabel("Empieza", SwingConstants.CENTER);
        winnerTitle.setFont(new Font("SansSerif", Font.BOLD, 22));
        winnerTitle.setBounds(485, 210, 190, 35);
        winnerTitle.setVisible(false);
        add(winnerTitle);
        setComponentZOrder(winnerTitle, 0);

        lblGanador = new JLabel("", SwingConstants.CENTER);
        lblGanador.setFont(new Font("SansSerif", Font.BOLD, 22));
        lblGanador.putClientProperty("html.disable", Boolean.TRUE);
        lblGanador.setBounds(485, 245, 190, 35);
        lblGanador.setVisible(false);
        add(lblGanador);
        setComponentZOrder(lblGanador, 0);

        headsImage = ResourceManager.loadIcon(HEADS_IMAGE_PATH, COIN_DIAMETER, COIN_DIAMETER);
        tailsImage = ResourceManager.loadIcon(TAILS_IMAGE_PATH, COIN_DIAMETER, COIN_DIAMETER);

        coinCanvas = new CoinCanvas();
        coinCanvas.setOpaque(false);
        coinCanvas.setBounds(255, 160, 190, 180);
        add(coinCanvas);
        setComponentZOrder(coinCanvas, 0);

        // Boton de accion
        btnAccion = new JButton("Lanzar moneda");
        btnAccion.setBackground(new Color(14, 76, 117));
        btnAccion.setForeground(Color.WHITE);
        btnAccion.setFont(new Font("SansSerif", Font.BOLD, 17));
        btnAccion.setFocusPainted(false);
        btnAccion.setBounds(505, 30, 170, 45);
        redPanelbottom.add(btnAccion);

        // Animacion y eventos
        animationTimer = new Timer(50, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                currentFrame++;
                verticalScale = Math.abs(Math.cos(currentFrame * 0.6));

                if (currentFrame % 3 == 0) {
                    showingHeads = !showingHeads;
                }

                coinCanvas.repaint();

                if (currentFrame >= TOTAL_FRAMES) {
                    animationTimer.stop();
                    showingHeads = empiezaJugador1;
                    verticalScale = 1.0;
                    coinCanvas.repaint();

                    lblGanador.setText(ganador);
                    winnerTitle.setVisible(true);
                    lblGanador.setVisible(true);

                    monedaLanzada = true;
                    btnAccion.setText("Siguiente");
                    btnAccion.setEnabled(true);
                }
            }
        });

        btnAccion.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (!monedaLanzada) {
                    btnAccion.setEnabled(false);
                    // El modelo decide
                    view.startMatch(CoinFlipPanel.this, nombreP1, deckP1, nombreP2, deckP2);
                } else {
                    view.openBoard();
                }
            }
        });
    }

    // Animar resultado
    public void showResult(String starterName) {
        ganador = starterName;
        empiezaJugador1 = starterName.equals(nombreP1);
        currentFrame = 0;
        animationTimer.start();
    }

    private class CoinCanvas extends JPanel {
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            ImageIcon currentImage = tailsImage;
            if (showingHeads) {
                currentImage = headsImage;
            }
            if (currentImage == null) return;

            Graphics2D g2d = (Graphics2D) g;
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int diameter = Math.min(getWidth(), getHeight()) - ScaleManager.getInstance().scaleMin(10);
            if (diameter <= 0) return;
            int x = (getWidth() - diameter) / 2;
            int baseY = (getHeight() - diameter) / 2;
            int dynamicHeight = Math.max(1, (int) (diameter * verticalScale));
            int dynamicY = baseY + (diameter - dynamicHeight) / 2;

            g2d.drawImage(currentImage.getImage(), x, dynamicY, diameter, dynamicHeight, this);
        }
    }

    @Override
    public void onScaleChanged() {
        int size = Math.max(1, Math.min(coinCanvas.getWidth(), coinCanvas.getHeight())
                - ScaleManager.getInstance().scaleMin(10));
        headsImage = ResourceManager.loadIcon(HEADS_IMAGE_PATH, size, size);
        tailsImage = ResourceManager.loadIcon(TAILS_IMAGE_PATH, size, size);
        coinCanvas.repaint();
    }
}