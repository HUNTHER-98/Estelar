package com.example.estelar.models;
import java.util.ArrayList;
import java.util.List;

public class Temporada {
    private int numero;
    private List<Episodio> episodios;

    public Temporada(int numero) {
        this.numero = numero;
        this.episodios = new ArrayList<>();
    }

    public int getNumero() { return numero; }
    public void setNumero(int numero) { this.numero = numero; }

    public List<Episodio> getEpisodios() { return episodios; }
    public void setEpisodios(List<Episodio> episodios) { this.episodios = episodios; }

    public int getEpisodiosVistos() {
        int count = 0;
        for (Episodio e : episodios) {
            if (e.isVisto()) count++;
        }
        return count;
    }

    public int getTotalEpisodios() {
        return episodios.size();
    }
}
