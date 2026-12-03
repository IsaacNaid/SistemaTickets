package mx.edu.utez.sistematickets;

import mx.edu.utez.sistematickets.security.PasswordHash;

public class GenerarHash {

    public static void main(String[] args) {
        java.util.Scanner sc = new java.util.Scanner(System.in);
        System.out.print("Contraseña a convertir: ");
        String password = sc.nextLine();

        String hash = PasswordHash.generar(password);
        System.out.println();
        System.out.println("PASSWORD_HASH");
        System.out.println(hash);
        System.out.println();
        System.out.println("Verificacion: " + (PasswordHash.verificar(password, hash) ? "OK" : "FALLO"));
    }
}
