/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.ibanvalidator;

/**
 *
 * @author user
 */
import java.util.Scanner;

/**
 * Clase principal (Main) que proporciona una interfaz de consola para que el usuario
 * pueda introducir y validar números IBAN de España utilizando la lógica implementada
 * en la clase {@link IBANValidator}.
 */
public class Main {
    
    /**
    * Constructor por defecto de la clase Main.
    * Esta clase contiene solo el método principal (main) y métodos auxiliares.
    */
   public Main() {
       // Constructor por defecto.
   }

    /**
     * El punto de entrada principal del programa.
     * Inicializa el validador, gestiona la interacción con el usuario mediante
     * un bucle de validación y muestra los resultados.
     *
     * @param args Argumentos de la línea de comandos (no utilizados).
     */
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        IBANValidator validador = new IBANValidator();
        boolean continuarValidacion = true;

        System.out.println("**********************************");
        System.out.println("VALIDADOR DE NÚMEROS IBAN (ESPAÑA)");
        System.out.println("**********************************");

        // Bucle principal para permitir múltiples validaciones sin reiniciar el programa.
        while (continuarValidacion) {
            System.out.print("Introduce el número IBAN a validar (Ej: ESXX XXXX...): ");
            String entradaIBAN = scanner.nextLine();

            // Llama al método de validación.
            boolean esValido = validador.esIBANValido(entradaIBAN);

            // Mostrar el resultado
            if (esValido) {
                // El mensaje de éxito ya se mostró en ValidadorIBAN.
                
                // Se extraen y muestran los 4 dígitos de control de interés en español.
                try {
                    String ibanNormalizado = entradaIBAN.replaceAll("\\s+", "").toUpperCase();

                    // Dígitos 3 y 4: Dígitos de Control IBAN (kk) : índices 2 y 3
                    String digitosControlIBAN = ibanNormalizado.substring(2, 4);

                    // Dígitos 11 y 12: Dígitos de Control de Cuenta (DD) : índices 10 y 11 
                    String digitosControlCuenta = ibanNormalizado.substring(10, 12);

                    System.out.println("Dígitos de Control IBAN (kk): " + digitosControlIBAN);
                    System.out.println("Dígitos de Control de Cuenta (DD): " + digitosControlCuenta);
                    System.out.println("Los 4 dígitos han sido verificados por el algoritmo Módulo 97.");

                } catch (Exception e) {
                    System.out.println("Error al mostrar los dígitos de control, pero el IBAN es válido.");
                }
                
            } else {
                // El mensaje de error específico
                System.out.println("El IBAN introducido es: ¡INCORRECTO!");
            }
            
            System.out.println("---");
            // Preguntar al usuario si desea continuar.
            continuarValidacion = preguntarContinuar(scanner);
        }

        System.out.println("Programa finalizado.");
        scanner.close();
    }

    /**
     * Método auxiliar estático para interactuar con el usuario y determinar si
     * se debe continuar con otra validación. Solicita una entrada ('s' o 'n')
     * hasta que se proporciona una respuesta válida.
     *
     * @param scanner El objeto {@code Scanner} utilizado para leer la entrada del usuario.
     * @return {@code true} si el usuario desea continuar ('s' o 'si'), {@code false} si desea terminar ('n' o 'no').
     */
    private static boolean preguntarContinuar(Scanner scanner) {
        String entrada;
        while (true) {
            System.out.print("¿Deseas validar otro IBAN? (s/n): ");
            entrada = scanner.nextLine().trim().toLowerCase();
            if (entrada.equals("s") || entrada.equals("si")) {
                return true;
            } else if (entrada.equals("n") || entrada.equals("no")) {
                return false;
            } else {
                System.out.println("Por favor, introduce 's' para sí o 'n' para no.");
            }
        }
    }
}