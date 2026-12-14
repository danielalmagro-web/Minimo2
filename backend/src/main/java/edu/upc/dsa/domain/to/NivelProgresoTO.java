package edu.upc.dsa.domain.to;

import edu.upc.dsa.domain.models.Nivel;

/** Un nivel en el mapa de niveles de un jugador: si está desbloqueado y cuántas estrellas tiene. */
public class NivelProgresoTO {
    private int numero;
    private String codigo;
    private String nombre;
    private String escenario;
    private double mejorNota;
    private int estrellas;
    private boolean aprobado;
    private boolean desbloqueado;

    public NivelProgresoTO() {
    }

    public NivelProgresoTO(Nivel nivel, double mejorNota, int estrellas, boolean aprobado, boolean desbloqueado) {
        this.numero = nivel.getNumero();
        this.codigo = nivel.getCodigo();
        this.nombre = nivel.getNombre();
        this.escenario = nivel.getEscenario();
        this.mejorNota = mejorNota;
        this.estrellas = estrellas;
        this.aprobado = aprobado;
        this.desbloqueado = desbloqueado;
    }

    public int getNumero() { return numero; }
    public void setNumero(int numero) { this.numero = numero; }

    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getEscenario() { return escenario; }
    public void setEscenario(String escenario) { this.escenario = escenario; }

    public double getMejorNota() { return mejorNota; }
    public void setMejorNota(double mejorNota) { this.mejorNota = mejorNota; }

    public int getEstrellas() { return estrellas; }
    public void setEstrellas(int estrellas) { this.estrellas = estrellas; }

    public boolean isAprobado() { return aprobado; }
    public void setAprobado(boolean aprobado) { this.aprobado = aprobado; }

    public boolean isDesbloqueado() { return desbloqueado; }
    public void setDesbloqueado(boolean desbloqueado) { this.desbloqueado = desbloqueado; }
}
