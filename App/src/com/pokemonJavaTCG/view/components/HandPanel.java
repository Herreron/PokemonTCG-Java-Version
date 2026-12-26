package com.pokemonJavaTCG.view.components;

import com.pokemonJavaTCG.util.ResourceManager;
import com.pokemonJavaTCG.view.Rescalable;
import com.pokemonJavaTCG.view.ScaleManager;
import com.pokemonJavaTCG.view.data.VisualCardData;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
import javax.swing.ImageIcon;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

public class HandPanel extends JPanel implements Rescalable {
    public interface CardClickListener {
        void cardClicked(int index, JLabel label);
    }

    private final CardClickListener listener;
    private List<VisualCardData> cards = new ArrayList<>();

    public HandPanel(CardClickListener listener) {
        super(new FlowLayout(FlowLayout.LEFT, 10, 6));
        this.listener = listener;
        setOpaque(false);
        putClientProperty(ScaleManager.SKIP_CHILDREN_KEY, Boolean.TRUE);
    }

    public void setCards(List<VisualCardData> cards) {
        this.cards = new ArrayList<>(cards);
        removeAll();
        for (int i = 0; i < this.cards.size(); i++) {
            final int index = i;
            final JLabel label = new JLabel();
            label.setHorizontalAlignment(SwingConstants.CENTER);
            label.setCursor(new Cursor(Cursor.HAND_CURSOR));
            label.setToolTipText(this.cards.get(i).getName());
            label.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent event) {
                    listener.cardClicked(index, label);
                }
            });
            add(label);
        }
        onScaleChanged();
    }

    public void clearCards() {
        setCards(new ArrayList<VisualCardData>());
    }

    @Override
    public void onScaleChanged() {
        ScaleManager scale = ScaleManager.getInstance();
        FlowLayout layout = (FlowLayout) getLayout();
        layout.setHgap(scale.scaleMin(10));
        layout.setVgap(scale.scaleMin(6));
        for (int i = 0; i < cards.size(); i++) {
            JLabel label = (JLabel) getComponent(i);
            int cardSize = scale.scaleMin(54);
            int spriteSize = scale.scaleMin(50);
            label.setPreferredSize(new Dimension(cardSize, cardSize));
            ImageIcon icon = ResourceManager.loadSprite(cards.get(i).getSpritePath(), spriteSize, spriteSize);
            if (icon != null) {
                label.setIcon(icon);
                label.setText("");
            } else {
                label.setIcon(null);
                label.setText(cards.get(i).getName());
            }
        }
        revalidate();
        repaint();
    }
}
