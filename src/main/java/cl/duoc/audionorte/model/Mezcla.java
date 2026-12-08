package cl.duoc.audionorte.model;

public class Mezcla extends OrdenAudio{
    private String genero;
    private String entrega;


    public Mezcla(String codigo, String descripcion, int cantidadSesiones, String estado, Artista artista, String genero, String entrega) {
        super(codigo, descripcion, cantidadSesiones, estado, artista);
        this.genero = genero;
        this.entrega = entrega;
    }

    public String getGenero() {
        return genero;
    }

    public void setGenero(String genero) {
        if (genero.equals("voz") || genero.equals("instrumental")) {
            this.genero = genero;
        } else {
            throw new IllegalArgumentException("El genero debe ser voz o instrumental");
        }
    }

    public String getEntrega() {
        return entrega;
    }

    public void setEntrega(String entrega) {
        if (entrega.equals("digital") || entrega.equals("masterizada")) {
            this.entrega = entrega;
        } else {
            throw new IllegalArgumentException("La entrega debe ser digital o masterizada");    }
    }

    @Override
    public int calcularValor() {
        int base = genero.equals("voz") ? 2000 : 3500;
        int extra = entrega.equals("masterizada") ? 500 : 0;
        return getCantidadSesiones() * (base + extra);
    }

    @Override
    public String getTipo() {
        return "Mezcla";
    }

    @Override
    public String obtenerResumen() {
        return getCodigo() + " Mezcla: " + genero + " (" + entrega + ") | $" + calcularValor();
    }
}
