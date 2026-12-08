package cl.duoc.audionorte.dao;

import cl.duoc.audionorte.conexion.ConexionBD;
import cl.duoc.audionorte.model.*;
import java.util.ArrayList;
import java.util.List;
import java.sql.*;

public class AudioNorteMySQLDAO implements AudioNorteDAO {

    @Override
    public List<OrdenAudio> listar() {
        List<OrdenAudio> lista = new ArrayList<>();
        try {
            Connection conexion = ConexionBD.getConnection();
            String query = "SELECT o.*, a.nombre, a.correo, g.pistas, g.formato, m.genero, m.entrega " +
                    "FROM orden_audio o " +
                    "JOIN artista a ON o.artista_codigo = a.codigo " +
                    "LEFT JOIN grabacion g ON o.codigo = g.orden_codigo " +
                    "LEFT JOIN mezcla m ON o.codigo = m.orden_codigo " +
                    "ORDER BY o.codigo";
            PreparedStatement bus = conexion.prepareStatement(query);
            ResultSet rs = bus.executeQuery();
            while (rs.next()) {
                String tipo = rs.getString("tipo_orden");
                Artista artista = new Artista(
                        rs.getString("artista_codigo"),
                        rs.getString("nombre"),
                        rs.getString("correo"));

                OrdenAudio m;
                if ("GRABACION".equals(tipo)) {
                    m = new Grabacion(rs.getString("codigo"),
                            rs.getString("descripcion"),
                            rs.getInt("cantidad_sesiones"),
                            rs.getString("estado"),
                            artista,
                            rs.getInt("pistas"),
                            rs.getString("formato"));
                } else if ("MEZCLA".equals(tipo)) {
                    m = new Mezcla(rs.getString("codigo"),
                            rs.getString("descripcion"),
                            rs.getInt("cantidad_sesiones"),
                            rs.getString("estado"),
                            artista,
                            rs.getString("genero"),
                            rs.getString("entrega"));
                } else {
                    throw new IllegalArgumentException("Tipo de orden desconocido en la base de datos.");
                }
                lista.add(m);
            }
        } catch (Exception e) {
            System.out.println("Error al listar " + e.getMessage());
        }
        return lista;
    }

    private String tipoOrden(OrdenAudio o) {
        if (o instanceof Grabacion) return "GRABACION";
        if (o instanceof Mezcla) return "MEZCLA";

        System.out.println("No está definido el model");
        return "";
    }

    @Override
    public void guardar(OrdenAudio item) {
        try {
            Connection conexion = ConexionBD.getConnection();
            String query = "INSERT INTO orden_audio(codigo, descripcion, cantidad_sesiones, " +
                    "estado, tipo_orden, artista_codigo) VALUES(?,?,?,?,?,?)";
            PreparedStatement ins = conexion.prepareStatement(query);
            ins.setString(1, item.getCodigo());
            ins.setString(2, item.getDescripcion());
            ins.setInt(3, item.getCantidadSesiones());
            ins.setString(4, item.getEstado());
            ins.setString(5, tipoOrden(item));
            ins.setString(6, item.getArtista().getCodigo());
            ins.executeUpdate();

            if (item instanceof Grabacion) {
                Grabacion g = (Grabacion) item;
                String queryGrab = "INSERT INTO grabacion(orden_codigo, pistas, formato) VALUES(?,?,?)";
                PreparedStatement insG = conexion.prepareStatement(queryGrab);
                insG.setString(1, g.getCodigo());
                insG.setInt(2, g.getPista());
                insG.setString(3, g.getFormato());
                insG.executeUpdate();
            } else {
                Mezcla m = (Mezcla) item;
                String queryMez = "INSERT INTO mezcla(orden_codigo, genero, entrega) VALUES(?,?,?)";
                PreparedStatement insM = conexion.prepareStatement(queryMez);
                insM.setString(1, m.getCodigo());
                insM.setString(2, m.getGenero());
                insM.setString(3, m.getEntrega());
                insM.executeUpdate();
            }
        } catch (SQLException p) {
            System.out.println("Error de SQL al agregar " + p.getMessage());
        } catch (Exception e) {
            System.out.println("Error al agregar " + e.getMessage());
        }
    }

    @Override
    public void actualizar(OrdenAudio item) {
        try {
            Connection conexion = ConexionBD.getConnection();
            String query = "UPDATE orden_audio SET descripcion=?, cantidad_sesiones=?, " +
                    "estado=?, tipo_orden=?, artista_codigo=? WHERE codigo=?";
            PreparedStatement up = conexion.prepareStatement(query);
            up.setString(1, item.getDescripcion());
            up.setInt(2, item.getCantidadSesiones());
            up.setString(3, item.getEstado());
            up.setString(4, tipoOrden(item));
            up.setString(5, item.getArtista().getCodigo());
            up.setString(6, item.getCodigo());
            up.executeUpdate();

            if (item instanceof Grabacion) {
                Grabacion g = (Grabacion) item;
                String queryGrab = "UPDATE grabacion SET pistas=?, formato=? WHERE orden_codigo=?";
                PreparedStatement upG = conexion.prepareStatement(queryGrab);
                upG.setInt(1, g.getPista());
                upG.setString(2, g.getFormato());
                upG.setString(3, g.getCodigo());
                upG.executeUpdate();
            } else {
                Mezcla m = (Mezcla) item;
                String queryMez = "UPDATE mezcla SET genero=?, entrega=? WHERE orden_codigo=?";
                PreparedStatement upM = conexion.prepareStatement(queryMez);
                upM.setString(1, m.getGenero());
                upM.setString(2, m.getEntrega());
                upM.setString(3, m.getCodigo());
                upM.executeUpdate();
            }
        } catch (SQLException p) {
            System.out.println("Error de SQL al actualizar " + p.getMessage());
        } catch (Exception e) {
            System.out.println("Error al actualizar " + e.getMessage());
        }
    }

    @Override
    public void eliminar(String codigo) {
        try {
            Connection conexion = ConexionBD.getConnection();
            String query = "DELETE FROM orden_audio WHERE codigo=?";
            PreparedStatement del = conexion.prepareStatement(query);
            del.setString(1, codigo);
            del.executeUpdate();
        } catch (SQLException p) {
            System.out.println("Error de SQL al eliminar " + p.getMessage());
        } catch (Exception e) {
            System.out.println("Error al eliminar " + e.getMessage());
        }
    }

    @Override
    public OrdenAudio buscar(String codigo) {
        try {
            Connection conexion = ConexionBD.getConnection();
            String query = "SELECT o.*, a.nombre, a.correo, g.pistas, g.formato, m.genero, m.entrega " +
                    "FROM orden_audio o " +
                    "JOIN artista a ON o.artista_codigo = a.codigo " +
                    "LEFT JOIN grabacion g ON o.codigo = g.orden_codigo " +
                    "LEFT JOIN mezcla m ON o.codigo = m.orden_codigo " +
                    "WHERE o.codigo=?";
            PreparedStatement bus = conexion.prepareStatement(query);
            bus.setString(1, codigo);
            ResultSet rs = bus.executeQuery();
            if (rs.next()) {
                String tipo = rs.getString("tipo_orden");
                Artista artista = new Artista(
                        rs.getString("artista_codigo"),
                        rs.getString("nombre"),
                        rs.getString("correo"));
                if ("GRABACION".equals(tipo)) {
                    return new Grabacion(rs.getString("codigo"), rs.getString("descripcion"),
                            rs.getInt("cantidad_sesiones"), rs.getString("estado"),
                            artista, rs.getInt("pistas"), rs.getString("formato"));
                } else {
                    return new Mezcla(rs.getString("codigo"), rs.getString("descripcion"),
                            rs.getInt("cantidad_sesiones"), rs.getString("estado"),
                            artista, rs.getString("genero"), rs.getString("entrega"));
                }
            }
        } catch (Exception e) {
            System.out.println("Error al buscar " + e.getMessage());
        }
        return null;
    }

    @Override
    public List<Artista> listarArtistas() {
        List<Artista> lista = new ArrayList<>();
        try {
            Connection conexion = ConexionBD.getConnection();
            String query = "SELECT * FROM artista ORDER BY codigo";
            PreparedStatement bus = conexion.prepareStatement(query);
            ResultSet rs = bus.executeQuery();
            while (rs.next()) {
                lista.add(new Artista(rs.getString("codigo"),
                        rs.getString("nombre"),
                        rs.getString("correo")));
            }
        } catch (Exception e) {
            System.out.println("Error al listar artistas " + e.getMessage());
        }
        return lista;
    }

    @Override
    public Artista buscarArtista(String codigo) {
        try {
            Connection conexion = ConexionBD.getConnection();
            String query = "SELECT * FROM artista WHERE codigo=?";
            PreparedStatement bus = conexion.prepareStatement(query);
            bus.setString(1, codigo);
            ResultSet rs = bus.executeQuery();
            if (rs.next()) {
                return new Artista(rs.getString("codigo"),
                        rs.getString("nombre"),
                        rs.getString("correo"));
            }
        } catch (Exception e) {
            System.out.println("Error al buscar artista " + e.getMessage());
        }
        return null;
    }

    @Override
    public void guardarArtista(Artista item) {
        try {
            Connection conexion = ConexionBD.getConnection();
            String query = "INSERT INTO artista(codigo, nombre, correo) VALUES(?,?,?)";
            PreparedStatement ins = conexion.prepareStatement(query);
            ins.setString(1, item.getCodigo());
            ins.setString(2, item.getNombre());
            ins.setString(3, item.getCorreo());
            ins.executeUpdate();
        } catch (SQLException p) {
            System.out.println("Error de SQL al agregar artista " + p.getMessage());
        } catch (Exception e) {
            System.out.println("Error al agregar artista " + e.getMessage());
        }
    }
}
