package com.pokemonJavaTCG;

import com.pokemonJavaTCG.controller.GameController;
import com.pokemonJavaTCG.view.GameView;
import com.pokemonJavaTCG.view.GuiView;
import com.pokemonJavaTCG.view.console.ConsoleView;
import java.util.Scanner;

public class App {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        System.out.println("Iniciando aplicación...");

        GameView view = null;
        while (view == null) {
            System.out.println("Deseas jugar por consola o por interfaz gráfica?");
            System.out.println("1. Consola");
            System.out.println("2. Interfaz gráfica");
            System.out.println("0. Salir");
            String option = "0";
            if (scanner.hasNextLine()) {
                option = scanner.nextLine().trim();
            }

            if (option.equals("0")) {
                System.out.println("Saliendo de la aplicación...");
                return;
            } else if (option.equals("1")) {
                view = new ConsoleView(scanner);
            } else if (option.equals("2")) {
                view = new GuiView();
            } else {
                System.out.println("Opción inválida porfavor intente de nuevo.");
            }
        }

        // Solo cambia la vista
        GameController controller = new GameController(view);
        controller.start();
    }
}
