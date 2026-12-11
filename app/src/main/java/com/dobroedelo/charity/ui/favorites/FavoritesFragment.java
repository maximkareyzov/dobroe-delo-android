package com.dobroedelo.charity.ui.favorites;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.dobroedelo.charity.data.AuthRepository;
import com.dobroedelo.charity.data.CharityRepository;
import com.dobroedelo.charity.data.DataCallback;
import com.dobroedelo.charity.databinding.FragmentFavoritesBinding;
import com.dobroedelo.charity.model.Campaign;
import com.dobroedelo.charity.model.UserProfile;
import com.dobroedelo.charity.ui.common.CampaignAdapter;
import com.dobroedelo.charity.ui.detail.CampaignDetailActivity;
import com.dobroedelo.charity.ui.donation.DonationBottomSheet;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public class FavoritesFragment extends Fragment {

    private FragmentFavoritesBinding binding;
    private CharityRepository repository;
    private AuthRepository authRepository;
    private CampaignAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentFavoritesBinding.inflate(inflater, container, false);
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
                sheet.setOnDonationCompleteListener(donation -> loadFavorites());
                sheet.show(getParentFragmentManager(), "donation_sheet");
            }

            @Override
            public void onFavoriteClick(Campaign campaign) {
                UserProfile user = authRepository.getCurrentUser();
                repository.toggleFavorite(campaign.getId(), user != null ? user.getUid() : null);
                loadFavorites();
            }
        });

        binding.rvFavorites.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvFavorites.setAdapter(adapter);
        loadFavorites();
    }

    @Override
    public void onResume() {
        super.onResume();
        if (repository != null) {
            loadFavorites();
        }
    }

    private void loadFavorites() {
        repository.loadCampaigns(new DataCallback<List<Campaign>>() {
            @Override
            public void onSuccess(List<Campaign> all) {
                if (binding == null) return;
                Set<String> favIds = repository.getFavoriteIds();
                List<Campaign> filtered = new ArrayList<>();
                for (Campaign c : all) {
                    if (favIds.contains(c.getId())) filtered.add(c);
                }
                adapter.submitList(filtered, favIds);
                binding.emptyFavorites.setVisibility(filtered.isEmpty() ? View.VISIBLE : View.GONE);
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
