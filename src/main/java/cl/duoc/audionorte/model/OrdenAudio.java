package cl.duoc.audionorte.model;

public abstract class OrdenAudio implements Resumible{
    private String codigo;
    private String descripcion;
    private int cantidadSesiones;
    private String estado;
    private Artista artista;

    public OrdenAudio(String codigo, String descripcion, int cantidadSesiones, String estado, Artista artista) {
        this.codigo = codigo;
        this.descripcion = descripcion;
        this.cantidadSesiones = cantidadSesiones;
        this.estado = estado;
        this.artista = artista;
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        if (codigo == null || codigo.isBlank()) {
            throw new IllegalArgumentException("El código no puede estar vacio.");
        }
        this.codigo = codigo.trim();
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        if (descripcion == null || descripcion.isBlank()) {
            throw new IllegalArgumentException("Ingrese descripción.");
        }
        this.descripcion = descripcion.trim();;
    }

    public int getCantidadSesiones() {
        return cantidadSesiones;
    }

    public void setCantidadSesiones(int cantidadSesiones) {
        if (cantidadSesiones < 1 || cantidadSesiones > 100){
            throw new IllegalArgumentException("Las sesiones deben estar entre 1 y 100.");
        }
        this.cantidadSesiones = cantidadSesiones;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        if (estado == null) {
            this.estado = "Pendiente";
            return;
        }
        String e = estado.trim();
        if (e.equals("")) {
            this.estado = "Pendiente";
            return;
        }
        boolean valido = false;
        if (e.equals("Pendiente")) {
            valido = true;
        }
        if (e.equals("En proceso")) {
            valido = true;
        }
        if (e.equals("Finalizada")) {
            valido = true;
        }
        if (valido == false) {
            throw new IllegalArgumentException("Estado no válido.");
        }
        this.estado = e;
    }

    public void avanzarEstado() {
        if ("Pendiente".equals(estado)) {
            estado = "En proceso";
        }else if ("En proceso".equals(estado)) {
            estado = "Finalizada";
        }else {
            throw new IllegalArgumentException("Una solicitud Finalizada no puede avanzar.");
        }
    }

    public Artista getArtista() {
        return artista;
    }

    public void setArtista(Artista artista) {
            if (artista == null) throw new IllegalArgumentException("Seleccione o registre un artista.");
            this.artista = artista;
    }

    public boolean esFinalizada() {
        return "Finalizada".equals(estado);
    }

    public abstract int calcularValor();
    public abstract String getTipo();
}
