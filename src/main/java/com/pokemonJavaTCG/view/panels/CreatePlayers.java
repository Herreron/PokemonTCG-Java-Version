package com.pokemonJavaTCG.view.panels;

import com.pokemonJavaTCG.controller.GameController;
import com.pokemonJavaTCG.util.ResourceManager;
import com.pokemonJavaTCG.util.ValidationUtil;
import com.pokemonJavaTCG.view.GuiView;
import com.pokemonJavaTCG.view.ThemeManager;
import com.pokemonJavaTCG.view.dialogs.PlayerDialogs;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

public class CreatePlayers extends JPanel {

    private static final String NAME_PLACEHOLDER = "Escribe tu nombre |";
    private static final Color ACCENT_BLUE = new Color(14, 76, 117);

    private final JPanel container;
    private final int playerNumber;
    private final GuiView view;
    private final String playerOneName;
    private final String playerOneDeck;

    private JTextField txtName;
    private JComboBox<String> cmbDeck;

    public CreatePlayers(JPanel container, int playerNumber, GuiView view) {
        this(container, playerNumber, view, null, null);
    }

    public CreatePlayers(JPanel container, int playerNumber, GuiView view,
            String playerOneName, String playerOneDeck) {
        this.container = container;
        this.playerNumber = playerNumber;
        this.view = view;
        this.playerOneName = playerOneName;
        this.playerOneDeck = playerOneDeck;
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

        String[] deckOptions = {
            "Elige tu mazo...",
            "Fuego",
            "Agua",
            "Eléctrico",
            "Psíquico",
            GameController.SAVED_DECK
        };
        cmbDeck = new JComboBox<>(deckOptions);
        cmbDeck.setFont(new Font("SansSerif", Font.BOLD, 18));
        cmbDeck.setBackground(Color.WHITE);

        JLabel lblPlayer = new JLabel("Jugador " + playerNumber, SwingConstants.CENTER);
        lblPlayer.setOpaque(true);
        lblPlayer.setBackground(ACCENT_BLUE);
        lblPlayer.setForeground(Color.WHITE);
        lblPlayer.setFont(new Font("SansSerif", Font.BOLD, 18));

        txtName = new JTextField(NAME_PLACEHOLDER);
        txtName.setFont(new Font("SansSerif", Font.BOLD, 22));
        txtName.setBorder(null);
        txtName.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                if (txtName.getText().equals(NAME_PLACEHOLDER)) {
                    txtName.setText("");
                }
            }

            @Override
            public void focusLost(FocusEvent e) {
                if (txtName.getText().isEmpty()) {
                    txtName.setText(NAME_PLACEHOLDER);
                }
            }
        });

        if (playerNumber == 1) {
            lblPlayer.setBounds(50, 160, 130, 40);
            txtName.setBounds(50, 210, 300, 40);
            cmbDeck.setBounds(450, 210, 210, 40);
        } else {
            cmbDeck.setBounds(80, 210, 210, 40);
            lblPlayer.setBounds(450, 160, 130, 40);
            txtName.setBounds(450, 210, 220, 40);
        }

        add(lblPlayer);
        setComponentZOrder(lblPlayer, 0);
        add(txtName);
        setComponentZOrder(txtName, 0);
        add(cmbDeck);
        setComponentZOrder(cmbDeck, 0);

        JButton btnNext = new JButton("Siguiente");
        btnNext.setBackground(ACCENT_BLUE);
        btnNext.setForeground(Color.WHITE);
        btnNext.setFont(new Font("SansSerif", Font.BOLD, 18));
        btnNext.setFocusPainted(false);
        btnNext.setBounds(530, 30, 140, 45);
        btnNext.addActionListener(e -> handleNext());
        bottomBar.add(btnNext);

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
    }

    private void handleNext() {
        String currentName = txtName.getText().trim();
        String currentDeck = (String) cmbDeck.getSelectedItem();

        if (!ValidationUtil.isPlayerNameEntered(currentName, NAME_PLACEHOLDER) || cmbDeck.getSelectedIndex() == 0) {
            PlayerDialogs.showMissingPlayerData(this);
            return;
        }
        if (ValidationUtil.hasForbiddenChar(currentName)) {
            PlayerDialogs.showForbiddenChar(this);
            return;
        }
        if (playerNumber == 2 && currentName.equalsIgnoreCase(playerOneName)) {
            PlayerDialogs.showDuplicatePlayerName(this);
            return;
        }

        CardLayout layout = (CardLayout) container.getLayout();
        if (playerNumber == 1) {
            CreatePlayers playerTwoPanel = new CreatePlayers(container, 2, view, currentName, currentDeck);
            container.add(playerTwoPanel, "PLAYER2");
            layout.show(container, "PLAYER2");
        } else {
            CoinFlipPanel coinPanel = new CoinFlipPanel(view, playerOneName, playerOneDeck, currentName, currentDeck);
            container.add(coinPanel, "COIN_FLIP");
            layout.show(container, "COIN_FLIP");
        }
    }
}
