/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */

package com.mycompany.ibanvalidator;

/**
 *
 * @author user
 */
import java.math.BigInteger;

/**
 * Clase encargada de la validación de un número IBAN (International Bank Account Number).
 * Implementa el algoritmo de verificación estándar internacional (ISO 13616) para determinar
 * si el formato y los dígitos de control son correctos.
 */
public class IBANValidator {
    
    /**
    * Constructor por defecto de la clase IBANValidator.
    */
   public IBANValidator() {
   }
    /**
     * Longitud fija de un IBAN para España (ES + 22 caracteres alfanuméricos).
     */
    private static final int LONGITUD_IBAN_ESPANOL = 24;
    
    /**
     * Número constante utilizado en el cálculo final: el módulo debe ser 97.
     */
    private static final BigInteger MODULO_VALIDACION = new BigInteger("97");

    /**
     * Valida si un número IBAN es correcto aplicando el algoritmo del Módulo 97.
     * Este proceso verifica que los 2 dígitos de control (posiciones 3 y 4) y el resto de
     * los caracteres (código de cuenta) sean coherentes.
     *
     * @param iban El número IBAN a validar, puede incluir espacios.
     * @return {@code true} si el IBAN es válido, {@code false} en caso contrario.
     */
    public boolean esIBANValido(String iban) {
        if (iban == null || iban.trim().isEmpty()) {
            System.out.println("Error: El IBAN no puede ser nulo o estar vacío.");
            return false;
        }

        // Eliminar espacios y convertir a mayúsculas
        String ibanNormalizado = iban.replaceAll("\\s+", "").toUpperCase();

        if (!validarFormatoBasico(ibanNormalizado)) {
            return false;
        }

        // Aplicar el algoritmo principal de verificación (Módulo 97)
        return comprobarModulo97(ibanNormalizado);
    }

    /**
     * Realiza una comprobación inicial del formato: longitud y código de país.
     * Se enfoca únicamente en el estándar español ('ES').
     *
     * @param iban El IBAN ya normalizado (sin espacios y en mayúsculas).
     * @return {@code true} si cumple el formato básico, {@code false} en caso contrario.
     */
    private boolean validarFormatoBasico(String iban) {
        // Validación del Código de País
        if (!iban.startsWith("ES")) {
            System.out.println("Error de formato: El IBAN debe comenzar con 'ES' para ser considerado español.");
            return false;
        }
        
        // Validación de Longitud
        if (iban.length() != LONGITUD_IBAN_ESPANOL) {
            System.out.println("Error de longitud: Un IBAN español debe tener " + LONGITUD_IBAN_ESPANOL + " caracteres.");
            return false;
        }
        
        // Validación de Caracteres (Letras A-Z y Números 0-9)
        // Se valida el resto del IBAN tras el 'ES'
        if (!iban.substring(2).matches("^[A-Z0-9]+$")) {
            System.out.println("Error de caracteres: El IBAN solo debe contener letras mayúsculas y números.");
            return false;
        }

        return true;
    }

    /**
     * Implementa el algoritmo de validación IBAN: el cálculo del Módulo 97.
     * Los pasos son:
     * 1. Reordenar: Mover los 4 caracteres iniciales (Código de País + Dígitos de Control IBAN) al final.
     * 2. Convertir: Reemplazar cada letra por su valor numérico (A=10, B=11, ..., Z=35).
     * 3. Módulo 97: Calcular el resto de la división entre 97. El resultado esperado es 1.
     *
     * @param iban El IBAN normalizado.
     * @return {@code true} si el resultado de (Número_IBAN mod 97) es 1, {@code false} en caso contrario.
     */
    private boolean comprobarModulo97(String iban) {
        // Paso 1: Mover los 4 caracteres iniciales (ESkk) al final de la cadena.
        String ibanReordenado = iban.substring(4) + iban.substring(0, 4);

        // Paso 2: Convertir letras a su valor numérico.
        StringBuilder cadenaNumerica = new StringBuilder();
        for (char caracter : ibanReordenado.toCharArray()) {
            if (Character.isLetter(caracter)) {
                // Conversión: A=10, B=11, etc. 
                int valorNumerico = Character.getNumericValue(caracter);
                cadenaNumerica.append(valorNumerico);
            } else {
                cadenaNumerica.append(caracter);
            }
        }

        // Paso 3: Cálculo del Módulo 97 por partes.
        // Se calcula el módulo 97 de forma iterativa, ya que el número es demasiado largo para BigInteger
        String numeroCompleto = cadenaNumerica.toString();
        BigInteger resto = BigInteger.ZERO; // Resto inicial
        int longitudPaso = 9; // Tamaño de la subcadena para cada iteración

        try {
            for (int i = 0; i < numeroCompleto.length(); i += longitudPaso) {
                
                int fin = Math.min(i + longitudPaso, numeroCompleto.length());
                String subcadenaActual = numeroCompleto.substring(i, fin);
                
                // Combina el resto anterior con la nueva porción: [resto_anterior][subcadena_actual]
                String cadenaAModular = resto.toString() + subcadenaActual;
                
                // Calcula el nuevo resto y lo guarda para la siguiente iteración
                resto = new BigInteger(cadenaAModular).mod(MODULO_VALIDACION); 
            }

            // Si el resto es 1, el IBAN es correcto según el estándar ISO 13616.
            if (resto.intValue() == 1) {
                // El mensaje de éxito se mueve aquí para ser reportado por el validador
                System.out.println("Validación exitosa: El IBAN es correcto.");
                return true;
            } else {
                System.out.println("Fallo en la validación: El módulo 97 no es 1 (Resultado: " + resto + ").");
                return false;
            }

        } catch (NumberFormatException e) {
            // Error de seguridad por si la conversión fallara.
            System.out.println("Error interno: Fallo al convertir la cadena IBAN a un número grande para el cálculo.");
            return false;
        }
    }
}