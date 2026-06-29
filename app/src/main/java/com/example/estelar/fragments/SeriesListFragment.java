package com.example.estelar.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.RecyclerView;

import com.example.estelar.R;
import com.example.estelar.adapters.SeriesAdapter;
import com.example.estelar.models.Serie;
import com.example.estelar.repository.DataRepository;

import java.util.List;

public class SeriesListFragment extends Fragment {

    private RecyclerView rvSeries;
    private SeriesAdapter adapter;
    private DataRepository repository;

    public interface OnSerieSelectedListener {
        void onSerieSelected(String serieId, int seasonNumber);
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_series_list, container, false);
        rvSeries = view.findViewById(R.id.rvSeriesList);
        return view;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        repository = DataRepository.getInstance(requireContext());
        setupRecyclerView();
    }

    private void setupRecyclerView() {
        List<Serie> series = repository.getSeries();
        OnSerieSelectedListener listener = (OnSerieSelectedListener) requireActivity();
        adapter = new SeriesAdapter(series, listener);
        rvSeries.setAdapter(adapter);
        // LayoutManager ya está definido en XML
    }

    public void refreshList() {
        if (adapter != null) {
            adapter.updateData(repository.getSeries());
        }
    }
}