package com.dobroedelo.charity.ui.home;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.dobroedelo.charity.R;
import com.dobroedelo.charity.data.AuthRepository;
import com.dobroedelo.charity.data.CharityRepository;
import com.dobroedelo.charity.data.DataCallback;
import com.dobroedelo.charity.data.SeedData;
import com.dobroedelo.charity.databinding.FragmentHomeBinding;
import com.dobroedelo.charity.model.Campaign;
import com.dobroedelo.charity.model.UserProfile;
import com.dobroedelo.charity.ui.common.CampaignAdapter;
import com.dobroedelo.charity.ui.detail.CampaignDetailActivity;
import com.dobroedelo.charity.ui.donation.DonationBottomSheet;
import com.google.android.material.chip.Chip;

import java.util.ArrayList;
import java.util.List;

public class HomeFragment extends Fragment {

    private FragmentHomeBinding binding;
    private CharityRepository repository;
    private AuthRepository authRepository;
    private CampaignAdapter adapter;

    private final List<Campaign> allCampaigns = new ArrayList<>();
    private String selectedCategory = SeedData.CATEGORY_ALL;
    private String searchQuery = "";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentHomeBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        repository = CharityRepository.getInstance(requireContext());
        authRepository = new AuthRepository(requireContext());

        adapter = new CampaignAdapter(new CampaignAdapter.Listener() {
            @Override
            public void onCampaignClick(Campaign campaign) {
                startActivity(CampaignDetailActivity.createIntent(requireContext(), campaign.getId()));
            }

            @Override
            public void onHelpClick(Campaign campaign) {
                DonationBottomSheet sheet = DonationBottomSheet.newInstance(campaign.getId());
                sheet.setOnDonationCompleteListener(donation -> loadCampaigns());
                sheet.show(getParentFragmentManager(), "donation_sheet");
            }

            @Override
            public void onFavoriteClick(Campaign campaign) {
                UserProfile user = authRepository.getCurrentUser();
                boolean added = repository.toggleFavorite(campaign.getId(), user != null ? user.getUid() : null);
                applyFilter();
                Toast.makeText(requireContext(),
                        added ? "Добавлено в избранное" : "Удалено из избранного",
                        Toast.LENGTH_SHORT).show();
            }
        });

        binding.rvCampaigns.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvCampaigns.setAdapter(adapter);

        setupCategoryChips();
        setupSearch();

        binding.swipeRefresh.setColorSchemeColors(
                ContextCompat.getColor(requireContext(), R.color.brand_primary));
        binding.swipeRefresh.setOnRefreshListener(this::loadCampaigns);

        binding.btnNotifications.setOnClickListener(v -> {
            String mode = repository.isCloudMode() ? "Firebase Cloud Firestore" : "Локальный демо-режим";
            Toast.makeText(requireContext(), "Режим данных: " + mode, Toast.LENGTH_SHORT).show();
        });

        loadCampaigns();
    }

    @Override
    public void onResume() {
        super.onResume();
        if (repository != null) {
            loadCampaigns();
        }
    }

    private void setupCategoryChips() {
        binding.chipGroupCategories.removeAllViews();
        for (String category : SeedData.CATEGORIES) {
            Chip chip = new Chip(requireContext());
            chip.setText(category);
            chip.setCheckable(true);
            chip.setCheckedIconVisible(false);
            chip.setChecked(category.equals(selectedCategory));
            chip.setOnClickListener(v -> {
                selectedCategory = category;
                applyFilter();
            });
            binding.chipGroupCategories.addView(chip);
        }
    }

    private void setupSearch() {
        binding.etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                searchQuery = s == null ? "" : s.toString();
                applyFilter();
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });
    }

    private void loadCampaigns() {
        binding.swipeRefresh.setRefreshing(true);
        repository.loadCampaigns(new DataCallback<List<Campaign>>() {
            @Override
            public void onSuccess(List<Campaign> result) {
                if (binding == null) return;
                binding.swipeRefresh.setRefreshing(false);
                allCampaigns.clear();
                allCampaigns.addAll(result);
                applyFilter();
            }

            @Override
            public void onError(String message) {
                if (binding == null) return;
                binding.swipeRefresh.setRefreshing(false);
                Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void applyFilter() {
        List<Campaign> filtered = CharityRepository.filterCampaigns(allCampaigns, selectedCategory, searchQuery);
        adapter.submitList(filtered, repository.getFavoriteIds());
        binding.tvEmpty.setVisibility(filtered.isEmpty() ? View.VISIBLE : View.GONE);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
