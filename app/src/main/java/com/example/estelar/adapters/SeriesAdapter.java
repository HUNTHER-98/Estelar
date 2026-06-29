package com.example.estelar.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.estelar.R;
import com.example.estelar.fragments.SeriesListFragment;
import com.example.estelar.models.Serie;
import com.example.estelar.models.Temporada;

import java.util.List;

public class SeriesAdapter extends RecyclerView.Adapter<SeriesAdapter.SeriesViewHolder> {

    private List<Serie> series;
    private SeriesListFragment.OnSerieSelectedListener listener;

    public SeriesAdapter(List<Serie> series, SeriesListFragment.OnSerieSelectedListener listener) {
        this.series = series;
        this.listener = listener;
    }

    @NonNull
    @Override
    public SeriesViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_series_header, parent, false);
        return new SeriesViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull SeriesViewHolder holder, int position) {
        Serie serie = series.get(position);
        holder.bind(serie, listener);
    }

    @Override
    public int getItemCount() {
        return series.size();
    }

    public void updateData(List<Serie> newSeries) {
        this.series = newSeries;
        notifyDataSetChanged();
    }

    static class SeriesViewHolder extends RecyclerView.ViewHolder {
        private TextView tvSeriesName, tvSeriesMeta;
        private ImageView ivArrow;
        private LinearLayout llSeasonsContainer;
        private View seasonRowRoot;
        // <<< CAMBIO: declaramos el LinearLayout del header
        private LinearLayout llSeriesHeader;

        public SeriesViewHolder(@NonNull View itemView) {
            super(itemView);
            tvSeriesName = itemView.findViewById(R.id.tvSeriesName);
            tvSeriesMeta = itemView.findViewById(R.id.tvSeriesMeta);
            ivArrow = itemView.findViewById(R.id.ivArrow);
            llSeasonsContainer = itemView.findViewById(R.id.llSeasonsContainer);
            seasonRowRoot = itemView.findViewById(R.id.seriesHeaderRoot);
            // <<< CAMBIO: obtenemos la referencia del header
            llSeriesHeader = itemView.findViewById(R.id.llSeriesHeader);
        }

        public void bind(Serie serie, SeriesListFragment.OnSerieSelectedListener listener) {
            tvSeriesName.setText(serie.getNombre());
            tvSeriesMeta.setText(serie.getTotalTemporadas() + " temporadas · " + serie.getTotalEpisodios() + " ep");

            // <<< CAMBIO: asignamos el click al header en lugar del root
            llSeriesHeader.setOnClickListener(v -> {
                if (llSeasonsContainer.getVisibility() == View.GONE) {
                    llSeasonsContainer.setVisibility(View.VISIBLE);
                    ivArrow.setRotation(90);
                    // Inflar las temporadas
                    populateSeasons(serie, listener);
                } else {
                    llSeasonsContainer.setVisibility(View.GONE);
                    ivArrow.setRotation(0);
                }
            });

            // Si ya hay temporadas infladas, solo actualizar
            if (llSeasonsContainer.getChildCount() == 0 && serie.getTotalTemporadas() > 0) {
                populateSeasons(serie, listener);
            }
        }

        private void populateSeasons(Serie serie, SeriesListFragment.OnSerieSelectedListener listener) {
            llSeasonsContainer.removeAllViews();
            for (Temporada temp : serie.getTemporadas()) {
                View seasonView = LayoutInflater.from(llSeasonsContainer.getContext())
                        .inflate(R.layout.item_season_row, llSeasonsContainer, false);
                TextView tvSeasonLabel = seasonView.findViewById(R.id.tvSeasonLabel);
                TextView tvEpCount = seasonView.findViewById(R.id.tvEpCount);
                TextView tvSeasonProgress = seasonView.findViewById(R.id.tvSeasonProgress);
                View viewDot = seasonView.findViewById(R.id.viewSeasonDot);

                tvSeasonLabel.setText("TEMPORADA " + temp.getNumero());
                tvEpCount.setText(temp.getTotalEpisodios() + " ep");
                int visto = temp.getEpisodiosVistos();
                int total = temp.getTotalEpisodios();
                if (visto == total && total > 0) {
                    tvSeasonProgress.setText("✓");
                    tvSeasonProgress.setTextColor(seasonView.getContext().getColor(R.color.cv_green));
                } else {
                    tvSeasonProgress.setText(visto + "/" + total);
                }
                // Estado del punto (si algún episodio visto)
                if (visto > 0) {
                    viewDot.setBackgroundResource(R.drawable.bg_dot_cyan);
                } else {
                    viewDot.setBackgroundResource(R.drawable.bg_dot_inactive);
                }

                seasonView.setOnClickListener(v -> {
                    if (listener != null) {
                        listener.onSerieSelected(serie.getId(), temp.getNumero());
                    }
                });

                llSeasonsContainer.addView(seasonView);
            }
        }
    }
}