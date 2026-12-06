package cl.duoc.audionorte.model;

public class Grabacion extends OrdenAudio{
    private int pista;
    private String formato;

    public Grabacion(String codigo, String descripcion, int cantidadSesiones, String estado, Artista artista, int pista, String formato) {
        super(codigo, descripcion, cantidadSesiones, estado, artista);
        this.pista = pista;
        this.formato = formato;
    }

    public int getPista() {
        return pista;
    }

    public void setPista(int pista) {
        if (pista < 1 || pista > 500){
            throw new IllegalArgumentException("Las pistas deben estar entre 1 y 500.");
        }
        this.pista = pista;
    }

    public String getFormato() {
        return formato;
    }

    public void setFormato(String formato) {
        if (formato == null || formato.isBlank()) {
            throw new IllegalArgumentException("Seleccione formato");
        }
        String limpio = formato.trim();
        if (limpio.equalsIgnoreCase("mono")) {
            this.formato = "mono";
        } else if (limpio.equalsIgnoreCase("estereo")) {
            this.formato = "estereo";
        } else {
            throw new IllegalArgumentException("Formato debe ser mono o estereo");
        }
    }

    @Override
    public int calcularValor() {
        if ("mono".equals(formato)) {
            return getCantidadSesiones() * pista * 50;
        }
        return getCantidadSesiones() * pista * 150;
    }

    @Override
    public String getTipo() {
        return "Grabacion";
    }

    @Override
    public String obtenerResumen() {
        return getCodigo() + " Grabacion: " + pista + " pistas (" + formato + ")";
    }


}
