package cl.duoc.audionorte.dao;

import cl.duoc.audionorte.model.Artista;
import cl.duoc.audionorte.model.OrdenAudio;
import java.util.List;

public interface AudioNorteDAO {
    List<OrdenAudio> listar();
    OrdenAudio buscar(String codigo);
    void guardar(OrdenAudio item);
    void actualizar(OrdenAudio item);
    void eliminar(String codigo);

    List<Artista> listarArtistas();
    Artista buscarArtista(String codigo);
    void guardarArtista(Artista artista);
}

