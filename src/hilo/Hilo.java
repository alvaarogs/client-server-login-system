package hilo;

import java.io.*;
import java.net.Socket;
import java.util.Scanner;
import base.Credencial;
import servidor.Servidor;

public class Hilo extends Thread {
	private Socket conexion;
	static Scanner stdin = new Scanner(System.in);

	public Hilo(Socket conexion) {
		this.conexion = conexion;
	}

	@Override
	public void run() {
		// Gestionamos la entrada/salida de este hilo concreto
		try (
			BufferedReader entrada = new BufferedReader(new InputStreamReader(conexion.getInputStream()));
			PrintWriter salida = new PrintWriter(new BufferedWriter(new OutputStreamWriter(conexion.getOutputStream())))
		) {
			System.out.println("CONEXIÓN ACEPTADA: " + conexion);

			while (true) {
				String opcion = entrada.readLine();
				if (opcion == null) break;

				if (opcion.equals("0")) {
					// Proceso de registro
					salida.println("Registrando Usuario");
					salida.flush();
					String user = entrada.readLine();
					salida.println("OK");
					salida.flush();
					String pass = entrada.readLine();
					salida.println("OK");
					salida.flush();

					Servidor.registrarCredencial(new Credencial(user, pass));
					System.out.println("Registro completado");
					salida.println("Registro OK");
					salida.flush();
				} else {
					// Proceso de login
					salida.println("Logueando Usuario");
					salida.flush();
					String user = entrada.readLine();
					salida.println("OK");
					salida.flush();
					String pass = entrada.readLine();
					salida.println("OK");
					salida.flush();

					if (Servidor.verificarCredencial(new Credencial(user, pass))) {
						System.out.println("Login OK");
						salida.println("Login OK");
						salida.flush();

						// Chat activo tras login correcto
						while (true) {
							String texto = entrada.readLine();
							if (texto == null || texto.equals("BYE")) break;

							System.out.println("Cliente:" + texto);
							System.out.println("Que le quieres escribir al cliente? (Escribe BYE para salir)");
							String respuesta = stdin.nextLine();

							salida.println(respuesta);
							salida.flush();
							if (respuesta.equals("BYE")) break;
						}
					} else {
						salida.println("Login KO");
						salida.flush();
					}
				}
			}
		} catch (Exception e) {
			// Captura desconexiones
		} finally {
			try { conexion.close(); } catch (IOException e) { }
		}
	}
}