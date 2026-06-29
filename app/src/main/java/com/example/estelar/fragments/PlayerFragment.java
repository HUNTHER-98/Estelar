package com.example.estelar.fragments;


import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.SeekBar;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.media3.common.MediaItem;
import androidx.media3.common.Player;
import androidx.media3.exoplayer.ExoPlayer;
import androidx.media3.ui.PlayerView;

import com.example.estelar.R;
import com.example.estelar.models.Episodio;
import com.example.estelar.repository.DataRepository;

public class PlayerFragment extends Fragment {

    private static final String ARG_EPISODE_ID = "episodeId";

    private String episodeId;
    private Episodio episodio;

    private PlayerView playerView;
    private ExoPlayer player;
    private SeekBar seekBar;
    private ImageButton btnPlayPause, btnRewind, btnForward, btnPrevEp, btnNextEp;
    private TextView tvCurrentTime, tvTotalTime;

    public static PlayerFragment newInstance(String episodeId) {
        PlayerFragment fragment = new PlayerFragment();
        Bundle args = new Bundle();
        args.putString(ARG_EPISODE_ID, episodeId);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            episodeId = getArguments().getString(ARG_EPISODE_ID);
        }
        DataRepository repository = DataRepository.getInstance(requireContext());
        episodio = repository.findEpisodioById(episodeId);
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_player, container, false);
        playerView = view.findViewById(R.id.playerView);
        seekBar = view.findViewById(R.id.seekBar);
        btnPlayPause = view.findViewById(R.id.btnPlayPause);
        btnRewind = view.findViewById(R.id.btnRewind);
        btnForward = view.findViewById(R.id.btnForward);
        btnPrevEp = view.findViewById(R.id.btnPrevEp);
        btnNextEp = view.findViewById(R.id.btnNextEp);
        tvCurrentTime = view.findViewById(R.id.tvCurrentTime);
        tvTotalTime = view.findViewById(R.id.tvTotalTime);
        // Otros controles...

        if (episodio != null && episodio.getUrl() != null) {
            initializePlayer(episodio.getUrl());
        } else {
            // Mostrar mensaje de que no hay URL
        }

        setupControls();
        return view;
    }

    private void initializePlayer(String url) {
        player = new ExoPlayer.Builder(requireContext()).build();
        playerView.setPlayer(player);
        MediaItem mediaItem = MediaItem.fromUri(Uri.parse(url));
        player.setMediaItem(mediaItem);
        player.prepare();
        player.setPlayWhenReady(true);

        // Sincronizar seekBar
        player.addListener(new Player.Listener() {
            @Override
            public void onPlaybackStateChanged(int playbackState) {
                if (playbackState == Player.STATE_READY) {
                    // Actualizar duración
                    tvTotalTime.setText(formatTime(player.getDuration()));
                }
            }
        });

        seekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                if (fromUser && player != null) {
                    long duration = player.getDuration();
                    long newPosition = (duration * progress) / 100;
                    player.seekTo(newPosition);
                }
            }
            @Override public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override public void onStopTrackingTouch(SeekBar seekBar) {}
        });

        // Actualizar progreso periódicamente
        // (Se puede hacer con Handler)
    }

    private void setupControls() {
        btnPlayPause.setOnClickListener(v -> {
            if (player != null) {
                if (player.isPlaying()) {
                    player.pause();
                    btnPlayPause.setImageResource(R.drawable.ic_play);
                } else {
                    player.play();
                    btnPlayPause.setImageResource(R.drawable.ic_pause);
                }
            }
        });

        btnRewind.setOnClickListener(v -> {
            if (player != null) {
                long pos = player.getCurrentPosition() - 10000;
                player.seekTo(Math.max(pos, 0));
            }
        });

        btnForward.setOnClickListener(v -> {
            if (player != null) {
                long pos = player.getCurrentPosition() + 10000;
                long duration = player.getDuration();
                player.seekTo(Math.min(pos, duration));
            }
        });

        // btnPrevEp, btnNextEp - implementar navegación entre episodios
        // (requiere acceso a la lista de episodios de la temporada)
    }

    private String formatTime(long ms) {
        long seconds = ms / 1000;
        long minutes = seconds / 60;
        long hours = minutes / 60;
        seconds %= 60;
        minutes %= 60;
        if (hours > 0) {
            return String.format("%d:%02d:%02d", hours, minutes, seconds);
        } else {
            return String.format("%02d:%02d", minutes, seconds);
        }
    }

    @Override
    public void onStop() {
        super.onStop();
        if (player != null) {
            player.release();
            player = null;
        }
    }
}