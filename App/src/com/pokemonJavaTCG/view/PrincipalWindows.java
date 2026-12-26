package com.pokemonJavaTCG.view;

import com.pokemonJavaTCG.util.ResourceManager;
import com.pokemonJavaTCG.view.dialogs.SettingsDialog;
import com.pokemonJavaTCG.view.panels.MainMenu;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Rectangle;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.ContainerAdapter;
import java.awt.event.ContainerEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionAdapter;
import javax.swing.ImageIcon;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

public class PrincipalWindows extends JFrame {

    private static final String GEAR_ICON_PATH = "/images/windowsAccessories/engranaje.png";

    int xMouse;
    int yMouse;
    private JLabel labelExit;
    private JLabel labelSettings;
    private JPanel container;
    private MainMenu mainMenu;
    private JPanel panelExit;
    private JPanel panelSettings;
    private JPanel topBar;
    private Rectangle normalBounds;
    private boolean fullScreen;
    private int scaledWidth;
    private int scaledHeight;
    private GuiView view;

    public PrincipalWindows(GuiView view) {
        this.view = view;
        this.initComponents();
    }

    public JPanel getContentPanel() {
        return this.container;
    }

    private void initComponents() {
        this.container = new JPanel();
        this.mainMenu = new MainMenu(this.view);
        this.topBar = new JPanel();
        this.panelSettings = new JPanel();
        this.labelSettings = new JLabel();
        this.panelExit = new JPanel();
        this.labelExit = new JLabel();

        this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        this.setLocationByPlatform(true);
        this.setName("principalWindows");
        this.setUndecorated(true);
        this.setResizable(false);

        this.container.setPreferredSize(new Dimension(800, 500));
        this.container.setLayout(new CardLayout());
        this.container.addContainerListener(new ContainerAdapter() {
            @Override
            public void componentAdded(ContainerEvent evt) {
                ScaleManager.getInstance().applyScaleToComponent(evt.getChild(), false);
            }
        });
        this.container.addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent evt) {
                updateScale();
            }
        });
        this.container.add(this.mainMenu, "MENU");
        this.getContentPane().add(this.container, BorderLayout.CENTER);

        // Barra superior
        this.topBar.setBackground(Color.BLACK);
        this.topBar.setPreferredSize(new Dimension(800, 36));
        this.topBar.setLayout(new FlowLayout(FlowLayout.RIGHT, 10, 4));
        this.topBar.addMouseMotionListener(new MouseMotionAdapter() {
            @Override
            public void mouseDragged(MouseEvent evt) {
                topBarMouseDragged(evt);
            }
        });
        this.topBar.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent evt) {
                topBarMousePressed(evt);
            }
        });

        // Boton de configuraciones (engranaje)
        this.panelSettings.setBackground(Color.WHITE);
        this.panelSettings.setPreferredSize(new Dimension(28, 28));
        this.panelSettings.setLayout(new BorderLayout());

        this.labelSettings.setHorizontalAlignment(SwingConstants.CENTER);
        this.labelSettings.setVerticalAlignment(SwingConstants.CENTER);
        this.labelSettings.setCursor(new Cursor(Cursor.HAND_CURSOR));
        ImageIcon gearIcon = ResourceManager.loadStretchedIcon(GEAR_ICON_PATH, 20, 20);
        if (gearIcon != null) {
            this.labelSettings.setIcon(gearIcon);
        }
        this.labelSettings.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent evt) {
                openSettingsDialog();
            }

            @Override
            public void mouseEntered(MouseEvent evt) {
                panelSettings.setBackground(new Color(220, 220, 220));
            }

            @Override
            public void mouseExited(MouseEvent evt) {
                panelSettings.setBackground(Color.WHITE);
            }
        });
        this.panelSettings.add(this.labelSettings, BorderLayout.CENTER);

        // Boton cerrar
        this.panelExit.setBackground(Color.WHITE);
        this.panelExit.setPreferredSize(new Dimension(28, 28));
        this.panelExit.setLayout(new BorderLayout());

        this.labelExit.setFont(new Font("SansSerif", Font.PLAIN, 18));
        this.labelExit.setText("X");
        this.labelExit.setHorizontalAlignment(SwingConstants.CENTER);
        this.labelExit.setVerticalAlignment(SwingConstants.CENTER);
        this.labelExit.setCursor(new Cursor(Cursor.HAND_CURSOR));
        this.labelExit.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent evt) {
                labelExitMouseClicked(evt);
            }

            @Override
            public void mouseEntered(MouseEvent evt) {
                labelExitMouseEntered(evt);
            }

            @Override
            public void mouseExited(MouseEvent evt) {
                labelExitMouseExited(evt);
            }
        });
        this.panelExit.add(this.labelExit, BorderLayout.CENTER);

        this.topBar.add(this.panelSettings);
        this.topBar.add(this.panelExit);
        this.getContentPane().add(this.topBar, BorderLayout.NORTH);
        this.pack();
    }

    private void openSettingsDialog() {
        SettingsDialog dialog = new SettingsDialog(this);
        dialog.setVisible(true);
    }

    private void topBarMousePressed(MouseEvent evt) {
        this.xMouse = evt.getX();
        this.yMouse = evt.getY();
    }

    private void topBarMouseDragged(MouseEvent evt) {
        if (fullScreen) {
            return;
        }
        int x = evt.getXOnScreen();
        int y = evt.getYOnScreen();
        this.setLocation(x - this.xMouse, y - this.yMouse);
    }

    public void setFullScreenMode(boolean enabled) {
        if (fullScreen == enabled) {
            return;
        }
        fullScreen = enabled;
        if (enabled) {
            normalBounds = getBounds();
            setBounds(getGraphicsConfiguration().getBounds());
        } else {
            setBounds(normalBounds);
        }
        validate();
        updateScale();
        ThemeManager.getInstance().setFullScreenEnabled(enabled);
        repaint();
    }

    private void updateScale() {
        int width = container.getWidth();
        int height = container.getHeight();
        if (width > 0 && height > 0 && (width != scaledWidth || height != scaledHeight)) {
            scaledWidth = width;
            scaledHeight = height;
            ScaleManager.getInstance().updateScale(width, height);
            ScaleManager.getInstance().applyScale(container);
        }
    }

    private void labelExitMouseClicked(MouseEvent evt) {
        System.exit(0);
    }

    private void labelExitMouseEntered(MouseEvent evt) {
        this.panelExit.setBackground(new Color(220, 53, 69));
    }

    private void labelExitMouseExited(MouseEvent evt) {
        this.panelExit.setBackground(Color.WHITE);
    }
}