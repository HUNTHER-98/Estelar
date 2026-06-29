package com.example.estelar.fragments;


import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.RecyclerView;

import com.example.estelar.R;
import com.example.estelar.adapters.EpisodeAdapter;
import com.example.estelar.models.Episodio;
import com.example.estelar.models.Serie;
import com.example.estelar.models.Temporada;
import com.example.estelar.repository.DataRepository;
import com.google.android.material.tabs.TabLayout;

import java.util.List;

public class EpisodeListFragment extends Fragment {

    private static final String ARG_SERIE_ID = "serieId";
    private static final String ARG_SEASON_NUM = "seasonNum";

    private String serieId;
    private int seasonNum;

    private TextView tvSeriesNameBar, tvYear, tvTotalSeasons, tvTotalEps, tvAvgDuration, tvProgressLabel;
    private ProgressBar pbOverallProgress;
    private RecyclerView rvEpisodes;
    private TabLayout tabLayoutSeasons;
    private EpisodeAdapter adapter;
    private DataRepository repository;
    private Serie currentSerie;
    private Temporada currentTemporada;

    private EditText etEpisodeUrl;
    private Button btnPlayUrl, btnAssignUrl;

    public interface OnEpisodeSelectedListener {
        void onEpisodeSelected(Episodio episodio);
    }

    public interface OnAssignUrlListener {
        void onAssignUrl(Episodio episodio);
    }

    public static EpisodeListFragment newInstance(String serieId, int seasonNum) {
        EpisodeListFragment fragment = new EpisodeListFragment();
        Bundle args = new Bundle();
        args.putString(ARG_SERIE_ID, serieId);
        args.putInt(ARG_SEASON_NUM, seasonNum);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            serieId = getArguments().getString(ARG_SERIE_ID);
            seasonNum = getArguments().getInt(ARG_SEASON_NUM);
        }
        repository = DataRepository.getInstance(requireContext());
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_episode_list, container, false);
        // Referencias
        tvSeriesNameBar = view.findViewById(R.id.tvSeriesNameBar);
        tvYear = view.findViewById(R.id.tvYear);
        tvTotalSeasons = view.findViewById(R.id.tvTotalSeasons);
        tvTotalEps = view.findViewById(R.id.tvTotalEps);
        tvAvgDuration = view.findViewById(R.id.tvAvgDuration);
        pbOverallProgress = view.findViewById(R.id.pbOverallProgress);
        tvProgressLabel = view.findViewById(R.id.tvProgressLabel);
        rvEpisodes = view.findViewById(R.id.rvEpisodes);
        tabLayoutSeasons = view.findViewById(R.id.tabLayoutSeasons);
        etEpisodeUrl = view.findViewById(R.id.etEpisodeUrl);
        btnPlayUrl = view.findViewById(R.id.btnPlayUrl);
        btnAssignUrl = view.findViewById(R.id.btnAssignUrl);

        // Cargar datos
        loadData();

        // Configurar tabs de temporadas
        setupTabs();

        // Configurar episodios
        setupEpisodeList();

        // Evento PLAY
        btnPlayUrl.setOnClickListener(v -> {
            String url = etEpisodeUrl.getText().toString().trim();
            if (!url.isEmpty()) {
                // Reproducir URL directamente (sin asignar)
                // Crear episodio temporal o usar el seleccionado
                // Por simplicidad, lanzamos PlayerFragment con URL
                // Necesitamos un episodio actual. Si hay seleccionado, usamos ese.
                Episodio selected = getSelectedEpisode();
                if (selected != null) {
                    selected.setUrl(url);
                    repository.updateEpisodio(selected);
                    OnEpisodeSelectedListener listener = (OnEpisodeSelectedListener) requireActivity();
                    listener.onEpisodeSelected(selected);
                } else {
                    // Si no hay seleccionado, creamos uno ficticio
                    // (No implementado por brevedad)
                }
            }
        });

        // Evento ASIGNAR
        btnAssignUrl.setOnClickListener(v -> {// Obtener episodio seleccionado
            Episodio selected = getSelectedEpisode();// Lanzar AssignUrlDialog
            if (selected != null) {// Lanzar AssignUrlDialog con episodio seleccionado y URL actual
                OnAssignUrlListener listener = (OnAssignUrlListener) requireActivity();//
                listener.onAssignUrl(selected);// Actualizar lista de episodios
            }
        });

        return view;
    }
//
    private void loadData() {// Cargar datos de la serie
        currentSerie = null;
        for (Serie s : repository.getSeries()) {
            if (s.getId().equals(serieId)) {
                currentSerie = s;
                break;
            }
        }
        if (currentSerie != null) {// Cargar datos de la temporada
            for (Temporada t : currentSerie.getTemporadas()) {
                if (t.getNumero() == seasonNum) {
                    currentTemporada = t;
                    break;
                }
            }
        }
        updateUI();
    }

    private void updateUI() {// Actualizar UI con los datos de la serie
        if (currentSerie == null) return;
        tvSeriesNameBar.setText(currentSerie.getNombre());
        tvYear.setText(String.valueOf(currentSerie.getAño()));
        tvTotalSeasons.setText(currentSerie.getTotalTemporadas() + " TEMPORADA" + (currentSerie.getTotalTemporadas() > 1 ? "S" : ""));
        tvTotalEps.setText(currentSerie.getTotalEpisodios() + " EP");
        // Duración promedio (simulada)
        tvAvgDuration.setText("~24 MIN");

        // Progreso general
        int total = currentSerie.getTotalEpisodios();
        int vistos = 0;
        for (Temporada t : currentSerie.getTemporadas()) {
            vistos += t.getEpisodiosVistos();
        }
        pbOverallProgress.setMax(total);
        pbOverallProgress.setProgress(vistos);
        tvProgressLabel.setText(vistos + " / " + total);
    }

    private void setupTabs() {// Configurar tabs de temporadas
        tabLayoutSeasons.removeAllTabs();
        for (Temporada t : currentSerie.getTemporadas()) {// Agregar pestañas para cada temporada
            tabLayoutSeasons.addTab(tabLayoutSeasons.newTab().setText("T" + t.getNumero()));
        }
        // Seleccionar la temporada actual
        int index = seasonNum - 1;
        if (index >= 0 && index < tabLayoutSeasons.getTabCount()) {// Seleccionar pestaña
            tabLayoutSeasons.selectTab(tabLayoutSeasons.getTabAt(index));
        }

        tabLayoutSeasons.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() { // Actualizar episodios al cambiar temporada
            @Override
            public void onTabSelected(TabLayout.Tab tab) {// Actualizar episodios al cambiar temporada
                int pos = tab.getPosition();
                // Buscar temporada por índice
                Temporada temp = currentSerie.getTemporadas().get(pos);
                if (temp != null) {// Actualizar datos de la temporada
                    seasonNum = temp.getNumero();
                    currentTemporada = temp;
                    setupEpisodeList();
                }
                updateUI();
            }

            @Override
            public void onTabUnselected(TabLayout.Tab tab) {
            }
            @Override
            public void onTabReselected(TabLayout.Tab tab) {
            }
        });
    }

    private void setupEpisodeList() {// Configurar lista de episodios
        if (currentTemporada == null) return;
        List<Episodio> episodios = currentTemporada.getEpisodios();
        OnEpisodeSelectedListener listener = (OnEpisodeSelectedListener) requireActivity();
        adapter = new EpisodeAdapter(episodios, listener);
        rvEpisodes.setAdapter(adapter);
        // También manejar filtros (chips) más adelante
    }

    private Episodio getSelectedEpisode() {// Obtener episodio seleccionado
        // Por ahora, retornamos el primero de la lista (o mantener selección)
        if (adapter != null && adapter.getItemCount() > 0) {
            return adapter.getEpisodioAt(0);
        }
        return null;
    }

    public void refreshList() {// Actualizar lista de episodios
        for (Serie s : repository.getSeries()) {// Actualizar datos de la serie
            if (s.getId().equals(serieId)) {
                currentSerie = s;
                break;
            }
        }
        loadData();
        if (currentTemporada != null) {// Actualizar lista de episodios
            adapter.updateData(currentTemporada.getEpisodios());
        }
    }
}
