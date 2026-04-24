package main;

import java.io.*;
import java.net.*;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Scanner;
import base.Credencial;

public class Cliente {
	public static void main(String[] args) {
		Socket cliente = null;
		BufferedReader entrada = null;
		PrintWriter salida = null;
		String IP;
		
		Scanner scanner = new Scanner(System.in);
		
		System.out.println("Dime la IP");
		IP = scanner.next();
		
		try {
			cliente = new Socket(IP, 4242);
			entrada = new BufferedReader(new InputStreamReader(cliente.getInputStream()));
			salida = new PrintWriter(new BufferedWriter(new OutputStreamWriter(cliente.getOutputStream())));
			
			Scanner stdin = new Scanner(System.in);
			System.out.println("CONECTADO");
			
			System.out.println("Introduce 0 para registrar 1 para logear");
			int opcion = stdin.nextInt();
			stdin.nextLine();
			
			salida.println(opcion);
			salida.flush();
			
			// Leemos el "Registrando/Logueando..." del servidor
			System.out.println(entrada.readLine());
			
			Credencial introducido = pedirCredencial(stdin);
			
			// Enviamos credenciales paso a paso
			salida.println(introducido.getNombreUsuario());
			salida.flush();
			System.out.println(entrada.readLine()); // Lee OK
			
			salida.println(introducido.getContrasenya());
			salida.flush();
			System.out.println(entrada.readLine()); // Lee OK
			
			String login = entrada.readLine();
			System.out.println(login);
			
			if (login.equals("Login OK")) {
				while (true) {
					System.out.println("Que le quieres escribir al servidor? (Escribe BYE para salir)");
					String respuesta = stdin.nextLine();
					salida.println(respuesta);
					salida.flush();
					
					if (respuesta.equals("BYE")) break;
					
					String servidorMsg = entrada.readLine();
					System.out.println("Servidor: " + servidorMsg);
					if (servidorMsg == null || servidorMsg.equals("BYE")) break;
				}
			}
		} catch (IOException e) {
			System.err.println("No se ha podido conectar...");
			System.exit(-1);
		} finally {
			try {
				if (salida != null) salida.close();
				if (entrada != null) entrada.close();
				if (cliente != null) cliente.close();
			} catch (IOException e) { }
		}
	}

	private static Credencial pedirCredencial(Scanner teclado) {
		System.out.println("Introduce nombre de usuario: ");
		String usuario = teclado.nextLine();
		System.out.println("Introduce contrasena: ");
		String pwd = teclado.nextLine();
		String pwdHash = null;
		try {
			pwdHash = calcularHash(pwd);
		} catch (NoSuchAlgorithmException e) { }
		return new Credencial(usuario, pwdHash);
	}

	private static String calcularHash(String pass) throws NoSuchAlgorithmException {
		MessageDigest md = MessageDigest.getInstance("SHA-256");
		byte[] hash = md.digest(pass.getBytes());
		StringBuilder hexString = new StringBuilder();
		for (byte b : hash) {
			String hex = Integer.toHexString(0xff & b);
			if (hex.length() == 1) hexString.append('0');
			hexString.append(hex);
		}
		return hexString.toString().toUpperCase();
	}
}