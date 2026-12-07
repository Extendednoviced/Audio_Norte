package cl.duoc.audionorte.conexion;


import java.sql.*;

public class ConexionBD {

    private static final String URL = "jdbc:mysql://localhost:3306/audionorte_db";
    private static final String USUARIO = "alumno_java";
    private static final String CLAVE = "Examen2026";

    private ConexionBD() {
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USUARIO, CLAVE);
    }
}

