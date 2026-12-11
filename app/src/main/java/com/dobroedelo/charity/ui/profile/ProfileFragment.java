package com.dobroedelo.charity.ui.profile;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.dobroedelo.charity.data.AuthRepository;
import com.dobroedelo.charity.data.CharityRepository;
import com.dobroedelo.charity.data.DataCallback;
import com.dobroedelo.charity.data.ThemePrefs;
import com.dobroedelo.charity.databinding.FragmentProfileBinding;
import com.dobroedelo.charity.model.Donation;
import com.dobroedelo.charity.model.UserProfile;
import com.dobroedelo.charity.ui.auth.AuthActivity;
import com.dobroedelo.charity.ui.detail.CampaignDetailActivity;
import com.dobroedelo.charity.util.FormatUtils;

import java.util.List;

public class ProfileFragment extends Fragment {

    private FragmentProfileBinding binding;
    private AuthRepository authRepository;
    private CharityRepository repository;
    private DonationHistoryAdapter historyAdapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentProfileBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        authRepository = new AuthRepository(requireContext());
        repository = CharityRepository.getInstance(requireContext());

        historyAdapter = new DonationHistoryAdapter(donation -> {
            if (donation.getCampaignId() != null) {
                startActivity(CampaignDetailActivity.createIntent(requireContext(), donation.getCampaignId()));
            }
        });
        binding.rvHistory.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvHistory.setAdapter(historyAdapter);

        binding.switchDarkTheme.setChecked(ThemePrefs.isDarkMode(requireContext()));
        binding.switchDarkTheme.setOnCheckedChangeListener((buttonView, isChecked) ->
                ThemePrefs.setDarkMode(requireContext(), isChecked));

        binding.btnOpenAuth.setOnClickListener(v ->
                startActivity(new Intent(requireContext(), AuthActivity.class)));

        binding.btnLogout.setOnClickListener(v -> {
            authRepository.signOut();
            renderState();
        });

        renderState();
    }

    @Override
    public void onResume() {
        super.onResume();
        if (binding != null) {
            renderState();
        }
    }

    private void renderState() {
        UserProfile user = authRepository.getCurrentUser();
        boolean signedIn = (user != null);

        binding.cardGuest.setVisibility(signedIn ? View.GONE : View.VISIBLE);
        binding.layoutSignedIn.setVisibility(signedIn ? View.VISIBLE : View.GONE);
        binding.btnLogout.setVisibility(signedIn ? View.VISIBLE : View.GONE);
        binding.logoutDivider.setVisibility(signedIn ? View.VISIBLE : View.GONE);

        if (!signedIn) return;

        binding.tvInitials.setText(user.getInitials());
        binding.tvUserName.setText(user.getName());
        binding.tvUserEmail.setText(user.getEmail());

        repository.loadDonationsForUser(user.getUid(), new DataCallback<List<Donation>>() {
            @Override
            public void onSuccess(List<Donation> donations) {
                if (binding == null) return;
                long total = CharityRepository.calculateTotalDonated(donations);
                int deeds = CharityRepository.countUniqueCampaigns(donations);
                binding.tvTotalDonated.setText(FormatUtils.formatRubles(total));
                binding.tvDeedsCount.setText(String.valueOf(deeds));
                historyAdapter.submitList(donations);
                binding.tvEmptyHistory.setVisibility(donations.isEmpty() ? View.VISIBLE : View.GONE);
            }

            @Override
            public void onError(String message) {
                if (binding == null) return;
                binding.tvEmptyHistory.setVisibility(View.VISIBLE);
            }
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
