package com.example.estelar.dialogs;

import android.app.Dialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;

import com.example.estelar.R;
import com.example.estelar.fragments.EpisodeListFragment;
import com.example.estelar.models.Episodio;
import com.example.estelar.models.Serie;
import com.example.estelar.models.Temporada;
import com.example.estelar.repository.DataRepository;

import java.util.ArrayList;
import java.util.List;

public class AssignUrlDialog extends DialogFragment {

    private static final String ARG_EPISODE_ID = "episodeId";
    private static final String ARG_CURRENT_URL = "currentUrl";

    private String episodeId;
    private String currentUrl;
    private TextView tvUrlPreview;
    private Spinner spinnerSeason, spinnerEpisode;
    private Button btnCancelAssign, btnConfirmAssign;
    private DataRepository repository;
    private List<Serie> series;
    private List<String> seasonLabels;
    private List<Episodio> episodiosList;
    private Episodio selectedEpisodio;

    public static AssignUrlDialog newInstance(String episodeId, String currentUrl) {
        AssignUrlDialog dialog = new AssignUrlDialog();
        Bundle args = new Bundle();
        args.putString(ARG_EPISODE_ID, episodeId);
        args.putString(ARG_CURRENT_URL, currentUrl);
        dialog.setArguments(args);
        return dialog;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            episodeId = getArguments().getString(ARG_EPISODE_ID);
            currentUrl = getArguments().getString(ARG_CURRENT_URL);
        }
        repository = DataRepository.getInstance(requireContext());
        series = repository.getSeries();
        seasonLabels = new ArrayList<>();
        episodiosList = new ArrayList<>();
    }

    @NonNull
    @Override
    public Dialog onCreateDialog(@Nullable Bundle savedInstanceState) {
        View view = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_assign_url, null);
        tvUrlPreview = view.findViewById(R.id.tvUrlPreview);
        spinnerSeason = view.findViewById(R.id.spinnerSeason);
        spinnerEpisode = view.findViewById(R.id.spinnerEpisode);
        btnCancelAssign = view.findViewById(R.id.btnCancelAssign);
        btnConfirmAssign = view.findViewById(R.id.btnConfirmAssign);

        // Previsualizar URL
        tvUrlPreview.setText(currentUrl != null ? currentUrl : "Sin URL asignada");

        // Cargar spinners
        loadSeasonSpinner();

        spinnerSeason.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                // Obtener temporada seleccionada
                Serie selectedSerie = series.get(position);
                loadEpisodeSpinner(selectedSerie);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        // También cargar episodios al seleccionar temporada
        // ... (similar)

        btnCancelAssign.setOnClickListener(v -> dismiss());

        btnConfirmAssign.setOnClickListener(v -> {
            if (selectedEpisodio != null && tvUrlPreview.getText() != null) {
                String url = tvUrlPreview.getText().toString();
                repository.assignUrlToEpisodio(selectedEpisodio.getId(), url);
                dismiss();
            }
        });

        Dialog dialog = new Dialog(requireContext());
        dialog.setContentView(view);
        dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        return dialog;
    }

    private void loadSeasonSpinner() {
        List<String> seasonTitles = new ArrayList<>();
        for (Serie s : series) {
            seasonTitles.add(s.getNombre() + " - Temporada " + s.getTemporadas().size());
        }
        ArrayAdapter<String> adapter = new ArrayAdapter<>(requireContext(), android.R.layout.simple_spinner_item, seasonTitles);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerSeason.setAdapter(adapter);
        if (!series.isEmpty()) {
            loadEpisodeSpinner(series.get(0));
        }
    }

    private void loadEpisodeSpinner(Serie serie) {
        List<String> epTitles = new ArrayList<>();
        episodiosList.clear();
        for (Temporada t : serie.getTemporadas()) {
            for (Episodio e : t.getEpisodios()) {
                epTitles.add("T" + t.getNumero() + " EP" + e.getNumero() + " - " + e.getTitulo());
                episodiosList.add(e);
            }
        }
        ArrayAdapter<String> adapter = new ArrayAdapter<>(requireContext(), android.R.layout.simple_spinner_item, epTitles);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerEpisode.setAdapter(adapter);

        // Buscar el episodio actual para preseleccionarlo
        for (int i = 0; i < episodiosList.size(); i++) {
            if (episodiosList.get(i).getId().equals(episodeId)) {
                spinnerEpisode.setSelection(i);
                selectedEpisodio = episodiosList.get(i);
                break;
            }
        }

        spinnerEpisode.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                selectedEpisodio = episodiosList.get(position);
                tvUrlPreview.setText(selectedEpisodio.getUrl() != null ? selectedEpisodio.getUrl() : "Sin URL");
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });
    }
}
