package com.example.estelar.activities;


import android.os.Bundle;
import android.widget.Button;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;

import com.example.estelar.R;
import com.example.estelar.dialogs.AddSeriesDialog;
import com.example.estelar.dialogs.AssignUrlDialog;
import com.example.estelar.fragments.EpisodeListFragment;
import com.example.estelar.fragments.PlayerFragment;
import com.example.estelar.fragments.SeriesListFragment;
import com.example.estelar.models.Episodio;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class MainActivity extends AppCompatActivity implements
        SeriesListFragment.OnSerieSelectedListener,
        EpisodeListFragment.OnEpisodeSelectedListener,
        EpisodeListFragment.OnAssignUrlListener,
        AddSeriesDialog.OnSeriesCreatedListener {

    private BottomNavigationView bottomNav;
    private Fragment currentFragment;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        bottomNav = findViewById(R.id.bottomNav);
        Button btnNewSeries = findViewById(R.id.btnNewSeries);

        // Cargar fragmento inicial (lista de series)
        if (savedInstanceState == null) {
            loadFragment(new SeriesListFragment(), false);
        }

        bottomNav.setOnItemSelectedListener(item -> {
            Fragment fragment = null;
            if (item.getItemId() == R.id.nav_series) {
                fragment = new SeriesListFragment();
            } else if (item.getItemId() == R.id.nav_player) {
                // Player vacío o con último episodio; por ahora mostramos SeriesList
                fragment = new SeriesListFragment();
            }
            if (fragment != null) {
                loadFragment(fragment, false);
                return true;
            }
            return false;
        });

        btnNewSeries.setOnClickListener(v -> {
            AddSeriesDialog dialog = new AddSeriesDialog();
            dialog.show(getSupportFragmentManager(), "AddSeriesDialog");
        });
    }

    private void loadFragment(Fragment fragment, boolean addToBackStack) {
        FragmentTransaction transaction = getSupportFragmentManager().beginTransaction()
                .replace(R.id.fragmentContainer, fragment);
        if (addToBackStack) {
            transaction.addToBackStack(null);
        }
        transaction.commit();
        currentFragment = fragment;
    }

    // Implementación de OnSerieSelectedListener
    @Override
    public void onSerieSelected(String serieId, int seasonNumber) {
        // Navegar a EpisodeListFragment
        EpisodeListFragment fragment = EpisodeListFragment.newInstance(serieId, seasonNumber);
        loadFragment(fragment, true);
    }

    // Implementación de OnEpisodeSelectedListener
    @Override
    public void onEpisodeSelected(Episodio episodio) {
        // Navegar a PlayerFragment
        PlayerFragment fragment = PlayerFragment.newInstance(episodio.getId());
        loadFragment(fragment, true);
    }

    // Implementación de OnAssignUrlListener
    @Override
    public void onAssignUrl(Episodio episodio) {
        // Mostrar diálogo AssignUrlDialog
        AssignUrlDialog dialog = AssignUrlDialog.newInstance(episodio.getId(), episodio.getUrl());
        dialog.show(getSupportFragmentManager(), "AssignUrlDialog");
    }

    // Implementación de OnSeriesCreatedListener
    @Override
    public void onSeriesCreated(String nombre, int year, int numSeasons) {
        // Aquí se añade la serie al repositorio y se refresca la lista
        // (Se puede implementar en el fragmento)
        // Por ahora, simplemente notificamos al fragmento actual si es SeriesListFragment
        if (currentFragment instanceof SeriesListFragment) {
            ((SeriesListFragment) currentFragment).refreshList();
        }
    }
}