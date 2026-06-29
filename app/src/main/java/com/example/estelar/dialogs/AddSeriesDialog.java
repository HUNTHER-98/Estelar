package com.example.estelar.dialogs;


import android.app.Dialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;

import com.example.estelar.R;
import com.example.estelar.models.Serie;
import com.example.estelar.models.Temporada;
import com.example.estelar.repository.DataRepository;

import java.util.UUID;

public class AddSeriesDialog extends DialogFragment {

    private EditText etSeriesName, etSeriesYear;
    private TextView tvSeasonsCount;
    private ImageButton btnDecSeasons, btnIncSeasons;
    private Button btnCancel, btnCreateSeries;
    private int seasonsCount = 1;

    public interface OnSeriesCreatedListener {
        void onSeriesCreated(String nombre, int year, int numSeasons);
    }

    @NonNull
    @Override
    public Dialog onCreateDialog(@Nullable Bundle savedInstanceState) {
        View view = getLayoutInflater().inflate(R.layout.dialog_add_series, null);
        etSeriesName = view.findViewById(R.id.etSeriesName);
        etSeriesYear = view.findViewById(R.id.etSeriesYear);
        tvSeasonsCount = view.findViewById(R.id.tvSeasonsCount);
        btnDecSeasons = view.findViewById(R.id.btnDecSeasons);
        btnIncSeasons = view.findViewById(R.id.btnIncSeasons);
        btnCancel = view.findViewById(R.id.btnCancel);
        btnCreateSeries = view.findViewById(R.id.btnCreateSeries);

        tvSeasonsCount.setText(String.valueOf(seasonsCount));

        btnDecSeasons.setOnClickListener(v -> {
            if (seasonsCount > 1) {
                seasonsCount--;
                tvSeasonsCount.setText(String.valueOf(seasonsCount));
            }
        });

        btnIncSeasons.setOnClickListener(v -> {
            seasonsCount++;
            tvSeasonsCount.setText(String.valueOf(seasonsCount));
        });

        btnCancel.setOnClickListener(v -> dismiss());

        btnCreateSeries.setOnClickListener(v -> {
            String name = etSeriesName.getText().toString().trim();
            if (name.isEmpty()) {
                etSeriesName.setError("Nombre requerido");
                return;
            }
            int year = 0;
            try {
                year = Integer.parseInt(etSeriesYear.getText().toString().trim());
            } catch (NumberFormatException ignored) {}

            // Crear serie con temporadas
            DataRepository repository = DataRepository.getInstance(requireContext());
            Serie serie = new Serie(UUID.randomUUID().toString(), name, year);
            for (int i = 1; i <= seasonsCount; i++) {
                Temporada temp = new Temporada(i);
                // Agregar episodios por defecto (ej. 10 por temporada)
                for (int j = 1; j <= 10; j++) {
                    // Crear episodio
                    com.example.estelar.models.Episodio ep = new com.example.estelar.models.Episodio(
                            UUID.randomUUID().toString(), j, "Episodio " + j);
                    temp.getEpisodios().add(ep);
                }
                serie.getTemporadas().add(temp);
            }
            repository.addSerie(serie);

            // Notificar al activity
            if (getActivity() instanceof OnSeriesCreatedListener) {
                ((OnSeriesCreatedListener) getActivity()).onSeriesCreated(name, year, seasonsCount);
            }
            dismiss();
        });

        Dialog dialog = new Dialog(requireContext());
        dialog.setContentView(view);
        dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        return dialog;
    }
}
