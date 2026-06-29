package com.example.estelar.models;

public class Episodio {
    private String id;
    private int numero;
    private String titulo;
    private String url;
    private boolean visto;
    private long progreso; // en milisegundos
    private long duracion; // en milisegundos

    public Episodio(String id, int numero, String titulo) {
        this.id = id;
        this.numero = numero;
        this.titulo = titulo;
        this.url = null;
        this.visto = false;
        this.progreso = 0;
        this.duracion = 0;
    }

    // Getters y setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public int getNumero() { return numero; }
    public void setNumero(int numero) { this.numero = numero; }

    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }

    public String getUrl() { return url; }
    public void setUrl(String url) { this.url = url; }

    public boolean isVisto() { return visto; }
    public void setVisto(boolean visto) { this.visto = visto; }

    public long getProgreso() { return progreso; }
    public void setProgreso(long progreso) { this.progreso = progreso; }

    public long getDuracion() { return duracion; }
    public void setDuracion(long duracion) { this.duracion = duracion; }
}