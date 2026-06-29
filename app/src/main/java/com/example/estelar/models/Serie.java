package com.example.estelar.models;
import java.util.ArrayList;
import java.util.List;

public class Serie {
    private String id;
    private String nombre;
    private int año;
    private List<Temporada> temporadas;
    private String icono; // Puede ser emoji o URL de imagen

    public Serie(String id, String nombre, int año) {
        this.id = id;
        this.nombre = nombre;
        this.año = año;
        this.temporadas = new ArrayList<>();
        this.icono = "📺"; // default
    }

    // Getters y setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public int getAño() { return año; }
    public void setAño(int año) { this.año = año; }

    public List<Temporada> getTemporadas() { return temporadas; }
    public void setTemporadas(List<Temporada> temporadas) { this.temporadas = temporadas; }

    public String getIcono() { return icono; }
    public void setIcono(String icono) { this.icono = icono; }

    public int getTotalEpisodios() {
        int total = 0;
        for (Temporada t : temporadas) {
            total += t.getEpisodios().size();
        }
        return total;
    }

    public int getTotalTemporadas() {
        return temporadas.size();
    }
}