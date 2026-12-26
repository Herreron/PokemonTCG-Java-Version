package com.pokemonJavaTCG.view;

import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Image;
import java.awt.Rectangle;
import javax.swing.Icon;
import javax.swing.ImageIcon;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;

public final class ScaleManager {
    public static final String DYNAMIC_ICON_KEY = "scale.dynamicIcon";
    public static final String SKIP_CHILDREN_KEY = "scale.skipChildren";
    private static final String BOUNDS_KEY = "scale.originalBounds";
    private static final String FONT_KEY = "scale.originalFont";
    private static final String PREFERRED_SIZE_KEY = "scale.originalPreferredSize";
    private static final String ICON_KEY = "scale.originalIcon";
    private static final ScaleManager INSTANCE = new ScaleManager();

    private double scaleX = 1.0;
    private double scaleY = 1.0;

    private ScaleManager() {
    }

    public static ScaleManager getInstance() {
        return INSTANCE;
    }

    public int scaleMin(int value) {
        return Math.max(1, (int) Math.round(value * Math.min(scaleX, scaleY)));
    }

    public void updateScale(int width, int height) {
        if (width <= 0 || height <= 0) {
            throw new IllegalArgumentException("Scale dimensions must be positive");
        }
        scaleX = width / 800.0;
        scaleY = height / 500.0;
    }

    public void applyScale(Container root) {
        for (Component child : root.getComponents()) {
            applyScaleToComponent(child, root.getLayout() == null);
        }
        root.revalidate();
        root.repaint();
    }

    public void applyScaleToComponent(Component component, boolean parentUsesNullLayout) {
        if (!(component instanceof JComponent)) {
            return;
        }
        JComponent child = (JComponent) component;
        if (parentUsesNullLayout) {
            Rectangle bounds = (Rectangle) child.getClientProperty(BOUNDS_KEY);
            if (bounds == null) {
                bounds = new Rectangle(child.getBounds());
                child.putClientProperty(BOUNDS_KEY, bounds);
            }
            child.setBounds((int) Math.round(bounds.x * scaleX), (int) Math.round(bounds.y * scaleY),
                    Math.max(0, (int) Math.round(bounds.width * scaleX)),
                    Math.max(0, (int) Math.round(bounds.height * scaleY)));
        } else if (child.isPreferredSizeSet()) {
            Dimension preferred = (Dimension) child.getClientProperty(PREFERRED_SIZE_KEY);
            if (preferred == null) {
                preferred = new Dimension(child.getPreferredSize());
                child.putClientProperty(PREFERRED_SIZE_KEY, preferred);
            }
            child.setPreferredSize(new Dimension(scaleMin(preferred.width), scaleMin(preferred.height)));
        }

        Font font = (Font) child.getClientProperty(FONT_KEY);
        if (font == null && child.getFont() != null) {
            font = child.getFont();
            child.putClientProperty(FONT_KEY, font);
        }
        if (font != null) {
            child.setFont(font.deriveFont(Math.max(1.0f, font.getSize2D() * (float) Math.min(scaleX, scaleY))));
        }

        if (child instanceof JLabel && !Boolean.TRUE.equals(child.getClientProperty(DYNAMIC_ICON_KEY))) {
            scaleIcon((JLabel) child);
        }
        if (!Boolean.TRUE.equals(child.getClientProperty(SKIP_CHILDREN_KEY))) {
            if (child instanceof JPanel) {
                JPanel panel = (JPanel) child;
                for (Component nested : panel.getComponents()) {
                    applyScaleToComponent(nested, panel.getLayout() == null);
                }
            } else if (child instanceof JScrollPane) {
                Component view = ((JScrollPane) child).getViewport().getView();
                if (view != null) {
                    applyScaleToComponent(view, false);
                }
            }
        }
        if (child instanceof Rescalable) {
            ((Rescalable) child).onScaleChanged();
        }
    }

    private void scaleIcon(JLabel label) {
        ImageIcon original = (ImageIcon) label.getClientProperty(ICON_KEY);
        if (original == null) {
            Icon icon = label.getIcon();
            if (!(icon instanceof ImageIcon)) {
                return;
            }
            original = (ImageIcon) icon;
            label.putClientProperty(ICON_KEY, original);
        }
        if (scaleX == 1.0 && scaleY == 1.0) {
            label.setIcon(original);
        } else {
            Image image = original.getImage().getScaledInstance(scaleMin(original.getIconWidth()),
                    scaleMin(original.getIconHeight()), Image.SCALE_SMOOTH);
            label.setIcon(new ImageIcon(image));
        }
    }
}
