package controlador;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class controladorBase {
    private Connection conexion;

    public void conectar() throws SQLException {
        conexion=null;
        DriverManager.getConnection("jdbc:mysql://localhost:3306/login_system", "YOUR_USER", "YOUR_PASSWORD");
    }
    public int insertarUsuario(String nombre, String password) throws SQLException {
        if (conexion==null) {
            return -1;
        }
        if (conexion.isClosed()) {
            return -2;
        }

        String consulta="INSERT INTO usuario(nombre, password_hash) " +
                "VALUES (?,?)";
        PreparedStatement sentencia=null;
        sentencia=conexion.prepareStatement(consulta);
        sentencia.setString(1, nombre);
        sentencia.setString(2, password);

        int numeroRegistros=sentencia.executeUpdate();

        if (sentencia!=null) {
            sentencia.close();
        }
        return numeroRegistros;
    }

    public Boolean buscarUsuario(String nombre, String password) throws SQLException {
        if (conexion==null) {
            return false;
        }
        if (conexion.isClosed()) {
            return false;
        }
        String consulta="SELECT * FROM usuario WHERE nombre = ? AND password_hash = ?";
        PreparedStatement sentencia=null;

        sentencia=conexion.prepareStatement(consulta);
        sentencia.setString(1,nombre);
        sentencia.setString(2, password);
        try (ResultSet resultado = sentencia.executeQuery()) {
            return resultado.next();
        }
    }
}