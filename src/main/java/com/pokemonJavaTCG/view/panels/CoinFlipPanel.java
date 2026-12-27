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
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.Timer;

public class CoinFlipPanel extends JPanel implements Rescalable {

    private static final String HEADS_IMAGE_PATH = "/images/windowsAccessories/moneda_cara.png";
    private static final String TAILS_IMAGE_PATH = "/images/windowsAccessories/moneda_sello.png";
    private static final Color ACCENT_BLUE = new Color(14, 76, 117);
    private static final int TOTAL_FRAMES = 18;
    private static final int COIN_DIAMETER = 170;

    private final GuiView view;
    private final String playerOneName;
    private final String playerOneDeck;
    private final String playerTwoName;
    private final String playerTwoDeck;

    private JLabel winnerTitle;
    private JLabel lblWinner;
    private JButton btnAction;
    private CoinCanvas coinCanvas;

    private Timer animationTimer;
    private ImageIcon headsImage;
    private ImageIcon tailsImage;

    private int currentFrame;
    private double verticalScale = 1.0;
    private boolean showingHeads = true;
    private boolean coinFlipped;
    private boolean playerOneStarts = true;
    private String winnerName = "";

    public CoinFlipPanel(GuiView view, String playerOneName, String playerOneDeck,
            String playerTwoName, String playerTwoDeck) {
        this.view = view;
        this.playerOneName = playerOneName;
        this.playerOneDeck = playerOneDeck;
        this.playerTwoName = playerTwoName;
        this.playerTwoDeck = playerTwoDeck;
        initComponents();
    }

    private void initComponents() {
        setBackground(Color.WHITE);
        setLayout(null);

        JPanel rightBluePanel = new JPanel();
        rightBluePanel.setBackground(ACCENT_BLUE);
        rightBluePanel.setBounds(700, 0, 100, 500);
        add(rightBluePanel);

        JPanel topBar = new JPanel();
        ThemeManager.getInstance().registerBarPanel(topBar);
        topBar.setBounds(0, 0, 700, 110);
        add(topBar);

        JPanel bottomBar = new JPanel();
        ThemeManager.getInstance().registerBarPanel(bottomBar);
        bottomBar.setLayout(null);
        bottomBar.setBounds(0, 390, 700, 110);
        add(bottomBar);

        JLabel verticalPokeballs = new JLabel("", SwingConstants.CENTER);
        ImageIcon pokeballsIcon = ResourceManager.loadIcon(
                "/images/windowsAccessories/vertical_pokeballs_recortadas.png", 100, 380);
        if (pokeballsIcon != null) {
            verticalPokeballs.setIcon(pokeballsIcon);
        }
        verticalPokeballs.setBounds(700, 5, 100, 380);
        add(verticalPokeballs);
        setComponentZOrder(verticalPokeballs, 0);

        JLabel logoSmall = new JLabel();
        ImageIcon logoIcon = ResourceManager.loadIcon("/images/windowsAccessories/logo2.png", 90, 90);
        if (logoIcon != null) {
            logoSmall.setIcon(logoIcon);
        }
        logoSmall.setBounds(705, 395, 90, 90);
        add(logoSmall);
        setComponentZOrder(logoSmall, 0);

        JLabel startMessage = new JLabel("Lanza la moneda", SwingConstants.CENTER);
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

        lblWinner = new JLabel("", SwingConstants.CENTER);
        lblWinner.setFont(new Font("SansSerif", Font.BOLD, 22));
        lblWinner.putClientProperty("html.disable", Boolean.TRUE);
        lblWinner.setBounds(485, 245, 190, 35);
        lblWinner.setVisible(false);
        add(lblWinner);
        setComponentZOrder(lblWinner, 0);

        headsImage = ResourceManager.loadIcon(HEADS_IMAGE_PATH, COIN_DIAMETER, COIN_DIAMETER);
        tailsImage = ResourceManager.loadIcon(TAILS_IMAGE_PATH, COIN_DIAMETER, COIN_DIAMETER);

        coinCanvas = new CoinCanvas();
        coinCanvas.setOpaque(false);
        coinCanvas.setBounds(255, 160, 190, 180);
        add(coinCanvas);
        setComponentZOrder(coinCanvas, 0);

        btnAction = new JButton("Lanzar moneda");
        btnAction.setBackground(ACCENT_BLUE);
        btnAction.setForeground(Color.WHITE);
        btnAction.setFont(new Font("SansSerif", Font.BOLD, 17));
        btnAction.setFocusPainted(false);
        btnAction.setBounds(505, 30, 170, 45);
        bottomBar.add(btnAction);

        animationTimer = new Timer(50, e -> advanceAnimation());
        btnAction.addActionListener(e -> handleAction());
    }

    private void advanceAnimation() {
        currentFrame++;
        verticalScale = Math.abs(Math.cos(currentFrame * 0.6));

        if (currentFrame % 3 == 0) {
            showingHeads = !showingHeads;
        }

        coinCanvas.repaint();

        if (currentFrame >= TOTAL_FRAMES) {
            animationTimer.stop();
            showingHeads = playerOneStarts;
            verticalScale = 1.0;
            coinCanvas.repaint();

            lblWinner.setText(winnerName);
            winnerTitle.setVisible(true);
            lblWinner.setVisible(true);

            coinFlipped = true;
            btnAction.setText("Siguiente");
            btnAction.setEnabled(true);
        }
    }

    private void handleAction() {
        if (!coinFlipped) {
            btnAction.setEnabled(false);
            view.startMatch(this, playerOneName, playerOneDeck, playerTwoName, playerTwoDeck);
        } else {
            view.openBoard();
        }
    }

    public void showResult(String starterName) {
        winnerName = starterName;
        playerOneStarts = starterName.equals(playerOneName);
        currentFrame = 0;
        animationTimer.start();
    }

    private class CoinCanvas extends JPanel {
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            ImageIcon currentImage = showingHeads ? headsImage : tailsImage;
            if (currentImage == null) {
                return;
            }

            Graphics2D g2d = (Graphics2D) g;
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int diameter = Math.min(getWidth(), getHeight()) - ScaleManager.getInstance().scaleMin(10);
            if (diameter <= 0) {
                return;
            }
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
