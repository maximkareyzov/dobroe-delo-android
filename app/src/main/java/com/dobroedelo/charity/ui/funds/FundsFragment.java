package com.dobroedelo.charity.ui.funds;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.dobroedelo.charity.data.CharityRepository;
import com.dobroedelo.charity.data.DataCallback;
import com.dobroedelo.charity.databinding.FragmentFundsBinding;
import com.dobroedelo.charity.model.Fund;

import java.util.List;

public class FundsFragment extends Fragment {

    private FragmentFundsBinding binding;
    private FundAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentFundsBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        adapter = new FundAdapter(fund ->
                startActivity(FundDetailActivity.createIntent(requireContext(), fund.getId())));
        binding.rvFunds.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvFunds.setAdapter(adapter);

        CharityRepository.getInstance(requireContext()).loadFunds(new DataCallback<List<Fund>>() {
            @Override
            public void onSuccess(List<Fund> result) {
                if (binding == null) return;
                adapter.submitList(result);
            }

            @Override
            public void onError(String message) {
                if (binding == null) return;
                Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
