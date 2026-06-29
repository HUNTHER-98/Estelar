package com.example.estelar.repository;

import android.content.Context;
import android.content.SharedPreferences;
import com.example.estelar.models.Episodio;
import com.example.estelar.models.Serie;
import com.example.estelar.models.Temporada;
import com.google.firebase.crashlytics.buildtools.reloc.com.google.common.reflect.TypeToken;
import com.google.gson.Gson;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class DataRepository {
    private static DataRepository instance;
    private Context context;
    private SharedPreferences prefs;
    private Gson gson;
    private List<Serie> series;

    private static final String PREF_NAME = "cybervault_data";
    private static final String KEY_SERIES = "series";

    private DataRepository(Context context) {
        this.context = context.getApplicationContext();
        prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        gson = new Gson();
        loadData();
    }

    public static synchronized DataRepository getInstance(Context context) {
        if (instance == null) {
            instance = new DataRepository(context);
        }
        return instance;
    }

    private void loadData() {
        String json = prefs.getString(KEY_SERIES, null);
        if (json != null) {
            Type type = new TypeToken<List<Serie>>(){}.getType();
            series = gson.fromJson(json, type);
        } else {
            // Datos de ejemplo
            series = createSampleData();
            saveData();
        }
    }

    private void saveData() {
        String json = gson.toJson(series);
        prefs.edit().putString(KEY_SERIES, json).apply();
    }

    public List<Serie> getSeries() {
        return series;
    }

    public void addSerie(Serie serie) {
        series.add(serie);
        saveData();
    }

    public void updateEpisodio(Episodio episodio) {
        // Buscar la serie que contiene este episodio y actualizar
        for (Serie s : series) {
            for (Temporada t : s.getTemporadas()) {
                for (Episodio e : t.getEpisodios()) {
                    if (e.getId().equals(episodio.getId())) {
                        e.setVisto(episodio.isVisto());
                        e.setProgreso(episodio.getProgreso());
                        e.setDuracion(episodio.getDuracion());
                        e.setUrl(episodio.getUrl());
                        saveData();
                        return;
                    }
                }
            }
        }
    }

    public void assignUrlToEpisodio(String episodioId, String url) {
        for (Serie s : series) {
            for (Temporada t : s.getTemporadas()) {
                for (Episodio e : t.getEpisodios()) {
                    if (e.getId().equals(episodioId)) {
                        e.setUrl(url);
                        saveData();
                        return;
                    }
                }
            }
        }
    }

    public Episodio findEpisodioById(String id) {
        for (Serie s : series) {
            for (Temporada t : s.getTemporadas()) {
                for (Episodio e : t.getEpisodios()) {
                    if (e.getId().equals(id)) return e;
                }
            }
        }
        return null;
    }

    // Método para crear datos de ejemplo
    private List<Serie> createSampleData() {
        List<Serie> sample = new ArrayList<>();

        Serie s1 = new Serie(UUID.randomUUID().toString(), "Cyberpunk Edgerunners", 2022);
        s1.setIcono("🤖");
        Temporada t1 = new Temporada(1);
        for (int i = 1; i <= 10; i++) {
            Episodio ep = new Episodio(UUID.randomUUID().toString(), i, "Episodio " + i);
            ep.setUrl(i == 1 ? "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/BigBuckBunny.mp4" : null);
            t1.getEpisodios().add(ep);
        }
        s1.getTemporadas().add(t1);
        sample.add(s1);

        Serie s2 = new Serie(UUID.randomUUID().toString(), "Arcane", 2021);
        s2.setIcono("🔮");
        Temporada t2a = new Temporada(1);
        for (int i = 1; i <= 9; i++) {
            Episodio ep = new Episodio(UUID.randomUUID().toString(), i, "Episodio " + i);
            t2a.getEpisodios().add(ep);
        }
        s2.getTemporadas().add(t2a);
        sample.add(s2);

        return sample;
    }
}