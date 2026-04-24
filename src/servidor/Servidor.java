package servidor;

import java.io.*;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.sql.SQLException;

import base.Credencial;
import controlador.controladorBase;
import hilo.Hilo;

public class Servidor {
    private static controladorBase bases;
    public static final int PORT = 4242;
    
    public Servidor () {
        try {
            this.bases = new controladorBase();
            this.bases.conectar();
        } catch (SQLException e) {
            System.err.println("Error al conectar con la base de datos: " + e.getMessage());
        }
    }

    public static void main(String[] args) throws IOException {
        ServerSocket servidor = null;
        
        // Inicializamos la instancia para conectar a la base de datos
        new Servidor();

        try {
            servidor = new ServerSocket(PORT, 1000, InetAddress.getLocalHost());
            System.out.println("Servidor SQL escuchando en: " + servidor);

            while (true) {
                Socket conexion = servidor.accept();
                // Delegamos la conexión al hilo
                Hilo h = new Hilo(conexion);
                h.start();
            }
        } catch (IOException e) {
            System.err.println("Error en el servidor: " + e.getMessage());
        } finally {
            if (servidor != null) servidor.close();
        }
    }

    /**
     * Verifica si el usuario y contraseña coinciden en la BD.
     */
    public static synchronized boolean verificarCredencial(Credencial aVerificar) {
        try {
            // El método buscarUsuario debe hacer un: SELECT * FROM usuarios WHERE user=? AND pass=?
            return bases.buscarUsuario(aVerificar.getNombreUsuario(), aVerificar.getContrasenya());
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Registra un nuevo usuario solo si no existe previamente en la BD.
     */
    public static synchronized boolean registrarCredencial(Credencial aRegistrar) {
        try {
            // 1. Verificamos si el usuario ya existe en la base de datos
            // Nota: Asegúrate de que buscarUsuario o un método similar devuelva false si no existe.
            if (!bases.buscarUsuario(aRegistrar.getNombreUsuario(), null)) { 
                // 2. Si no existe, lo insertamos
                bases.insertarUsuario(aRegistrar.getNombreUsuario(), aRegistrar.getContrasenya());
                System.out.println("Usuario registrado con éxito: " + aRegistrar.getNombreUsuario());
                return true;
            } else {
                System.out.println("El usuario ya existe en la base de datos.");
            }
        } catch (SQLException e) {
            System.err.println("Error SQL al registrar: " + e.getMessage());
        }
        return false;
    }
}