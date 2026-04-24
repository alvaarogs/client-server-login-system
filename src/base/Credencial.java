package base;

public class Credencial {
	private String nombreUsuario;
	private String contrasenya;
	
	public Credencial(String nombreUsuario, String contrasenya) {
		this.nombreUsuario = nombreUsuario;
		this.contrasenya = contrasenya;
	}

	public String getNombreUsuario() {
		return nombreUsuario;
	}

	public void setNombreUsuario(String nombreUsuario) {
		this.nombreUsuario = nombreUsuario;
	}

	public String getContrasenya() {
		return contrasenya;
	}

	public void setContrasenya(String contrasenya) {
		this.contrasenya = contrasenya;
	}
}
