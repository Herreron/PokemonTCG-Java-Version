package com.pokemonJavaTCG.view;

import com.pokemonJavaTCG.util.ResourceManager;
import java.awt.image.BufferedImage;
import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.io.IOException;
import java.net.URL;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import javax.imageio.ImageIO;

public final class BattleBackgroundManager {
    public static final String DEFAULT_BACKGROUND = "/images/backgrounds/Bosque_Verde_HGSS.png";
    private static final String DIRECTORY = "/images/backgrounds";
    private static final BattleBackgroundManager INSTANCE = new BattleBackgroundManager();

    private final PropertyChangeSupport changes = new PropertyChangeSupport(this);
    private String currentPath = DEFAULT_BACKGROUND;
    private BufferedImage image;

    private BattleBackgroundManager() {
        try {
            image = readImage(currentPath);
        } catch (IOException exception) {
            System.err.println(exception.getMessage());
        }
    }

    public static BattleBackgroundManager getInstance() {
        return INSTANCE;
    }

    public List<String> getAvailableBackgrounds() throws IOException {
        Set<String> suffixes = new HashSet<>();
        for (String suffix : Arrays.asList(ImageIO.getReaderFileSuffixes())) {
            suffixes.add(suffix.toLowerCase(Locale.ROOT));
        }
        List<String> backgrounds = new ArrayList<>();
        for (String path : ResourceManager.listResources(DIRECTORY)) {
            int dot = path.lastIndexOf('.');
            if (dot > path.lastIndexOf('/') && suffixes.contains(path.substring(dot + 1).toLowerCase(Locale.ROOT))) {
                backgrounds.add(path);
            }
        }
        return backgrounds;
    }

    public String getCurrentPath() {
        return currentPath;
    }

    public BufferedImage getImage() {
        return image;
    }

    public void setBackground(String path) throws IOException {
        if (!getAvailableBackgrounds().contains(path)) {
            throw new IOException("El fondo seleccionado ya no está disponible: " + path);
        }
        BufferedImage selected = readImage(path);
        String oldPath = currentPath;
        currentPath = path;
        image = selected;
        changes.firePropertyChange("background", oldPath, path);
    }

    private BufferedImage readImage(String path) throws IOException {
        URL resource = ResourceManager.findResource(path);
        if (resource == null) {
            throw new IOException("No se encontró el fondo: " + path);
        }
        BufferedImage result = ImageIO.read(resource);
        if (result == null) {
            throw new IOException("No se pudo leer el fondo: " + path);
        }
        return result;
    }

    public void addChangeListener(PropertyChangeListener listener) {
        changes.addPropertyChangeListener("background", listener);
    }

    public void removeChangeListener(PropertyChangeListener listener) {
        changes.removePropertyChangeListener("background", listener);
    }
}
