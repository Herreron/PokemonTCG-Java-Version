package com.pokemonJavaTCG;

import com.pokemonJavaTCG.controller.GameController;
import com.pokemonJavaTCG.view.GameView;
import com.pokemonJavaTCG.view.GuiView;
import com.pokemonJavaTCG.view.console.ConsoleView;
import java.util.Scanner;

public class App {

    public static void main(String[] args) {
        if (args.length > 0) {
            String mode = args[0].trim();
            if ("--help".equals(mode) || "-h".equals(mode)) {
                printHelp();
                return;
            }
            if ("--console".equals(mode) || "-c".equals(mode)) {
                startView(new ConsoleView(new Scanner(System.in)));
                return;
            }
            if ("--menu".equals(mode) || "-m".equals(mode)) {
                GameView selected = promptMode();
                if (selected != null) {
                    startView(selected);
                }
                return;
            }
        }

        startView(new GuiView());
    }

    private static void startView(GameView view) {
        GameController controller = new GameController(view);
        controller.start();
    }

    private static GameView promptMode() {
        Scanner scanner = new Scanner(System.in);
        System.out.println("Iniciando aplicación...");
        while (true) {
            System.out.println("¿Deseas jugar por consola o por interfaz gráfica?");
            System.out.println("1. Consola");
            System.out.println("2. Interfaz gráfica");
            System.out.println("0. Salir");
            String option = scanner.hasNextLine() ? scanner.nextLine().trim() : "0";
            if ("0".equals(option)) {
                System.out.println("Saliendo de la aplicación...");
                return null;
            }
            if ("1".equals(option)) {
                return new ConsoleView(scanner);
            }
            if ("2".equals(option)) {
                return new GuiView();
            }
            System.out.println("Opción inválida, por favor intenta de nuevo.");
        }
    }

    private static void printHelp() {
        System.out.println("Pokémon TCG Pocket - Versión Java");
        System.out.println("Uso: java -jar pokemon-tcg-java-1.0.0.jar [opción]");
        System.out.println();
        System.out.println("Opciones:");
        System.out.println("  (sin argumentos)   Inicia la interfaz gráfica (Swing)");
        System.out.println("  --console, -c      Inicia el juego en modo consola");
        System.out.println("  --menu, -m         Pregunta qué interfaz usar al iniciar");
        System.out.println("  --help, -h         Muestra esta ayuda");
    }
}
