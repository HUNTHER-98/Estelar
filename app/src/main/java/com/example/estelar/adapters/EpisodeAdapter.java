package com.example.estelar.adapters;


/*import static android.os.Build.VERSION_CODES.R;*/

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.estelar.R;
import com.example.estelar.fragments.EpisodeListFragment;
import com.example.estelar.models.Episodio;

import java.util.List;

public class EpisodeAdapter extends RecyclerView.Adapter<EpisodeAdapter.EpisodeViewHolder> {

    private List<Episodio> episodios;
    private EpisodeListFragment.OnEpisodeSelectedListener listener;

    public EpisodeAdapter(List<Episodio> episodios, EpisodeListFragment.OnEpisodeSelectedListener listener) {
        this.episodios = episodios;
        this.listener = listener;
    }

    @NonNull
    @Override
    public EpisodeViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_episode,
                parent,
                false);
        return new EpisodeViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull EpisodeViewHolder holder, int position) {
        Episodio ep = episodios.get(position);
        holder.bind(ep, listener);
    }

    @Override
    public int getItemCount() {
        return episodios.size();
    }

    public void updateData(List<Episodio> newList) {
        this.episodios = newList;
        notifyDataSetChanged();
    }

    public Episodio getEpisodioAt(int position) {
        if (position >= 0 && position < episodios.size()) {
            return episodios.get(position);
        }
        return null;
    }

    static class EpisodeViewHolder extends RecyclerView.ViewHolder {
        private TextView tvEpisodeNumber, tvEpisodeTitle, tvEpisodeStatus, tvEpisodeDuration;

        public EpisodeViewHolder(@NonNull View itemView) {
            super(itemView);
            tvEpisodeNumber = itemView.findViewById(R.id.tvEpNumber);
            tvEpisodeTitle = itemView.findViewById(R.id.tvEpTitle);
            /*tvEpisodeStatus = itemView.findViewById(R.id.tvEpisodeStatus);*/
            tvEpisodeDuration = itemView.findViewById(R.id.tvEpDuration);
        }

        public void bind(Episodio ep, EpisodeListFragment.OnEpisodeSelectedListener listener) {
            tvEpisodeNumber.setText("EP " + ep.getNumero());
            tvEpisodeTitle.setText(ep.getTitulo() != null ? ep.getTitulo() : "Sin título");
            if (ep.isVisto()) {
                tvEpisodeStatus.setText("✓");
                tvEpisodeStatus.setTextColor(itemView.getContext().getColor(R.color.cv_green));
            } else {
                tvEpisodeStatus.setText("◌");
                tvEpisodeStatus.setTextColor(itemView.getContext().getColor(R.color.cv_muted));
            }
            // Duración (simulada)
            tvEpisodeDuration.setText(ep.getDuracion() > 0 ? "24:00" : "--:--");
            itemView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onEpisodeSelected(ep);
                }
            });
        }
    }
}