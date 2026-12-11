package com.dobroedelo.charity.ui.donation;

import android.content.res.ColorStateList;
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

import com.dobroedelo.charity.R;
import com.dobroedelo.charity.data.AuthRepository;
import com.dobroedelo.charity.data.CharityRepository;
import com.dobroedelo.charity.data.DataCallback;
import com.dobroedelo.charity.databinding.BottomSheetDonationBinding;
import com.dobroedelo.charity.model.Campaign;
import com.dobroedelo.charity.model.Donation;
import com.dobroedelo.charity.model.UserProfile;
import com.dobroedelo.charity.util.FormatUtils;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.google.android.material.button.MaterialButton;

public class DonationBottomSheet extends BottomSheetDialogFragment {

    public interface OnDonationCompleteListener {
        void onDonationCompleted(Donation donation);
    }

    private static final String ARG_CAMPAIGN_ID = "arg_campaign_id";

    private BottomSheetDonationBinding binding;
    private CharityRepository repository;
    private AuthRepository authRepository;
    private Campaign campaign;
    private long selectedAmount = 500L;
    private OnDonationCompleteListener listener;

    public static DonationBottomSheet newInstance(String campaignId) {
        DonationBottomSheet sheet = new DonationBottomSheet();
        Bundle args = new Bundle();
        args.putString(ARG_CAMPAIGN_ID, campaignId);
        sheet.setArguments(args);
        return sheet;
    }

    public void setOnDonationCompleteListener(OnDonationCompleteListener listener) {
        this.listener = listener;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = BottomSheetDonationBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        repository = CharityRepository.getInstance(requireContext());
        authRepository = new AuthRepository(requireContext());

        String campaignId = getArguments() != null ? getArguments().getString(ARG_CAMPAIGN_ID) : null;
        if (campaignId == null) {
            dismiss();
            return;
        }

        repository.loadCampaignById(campaignId, new DataCallback<Campaign>() {
            @Override
            public void onSuccess(Campaign result) {
                if (binding == null) return;
                campaign = result;
                binding.tvCampaignSubtitle.setText(result.getTitle());
            }

            @Override
            public void onError(String message) {
                dismiss();
            }
        });

        setupPresetButton(binding.btnAmount100, 100L);
        setupPresetButton(binding.btnAmount300, 300L);
        setupPresetButton(binding.btnAmount500, 500L);
        setupPresetButton(binding.btnAmount1000, 1000L);
        highlightSelectedPreset();

        binding.etAmount.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                binding.tilAmount.setError(null);
                selectedAmount = parseAmount(s == null ? "" : s.toString());
                highlightSelectedPreset();
                updateSubmitButtonText();
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        updateSubmitButtonText();
        binding.btnSubmitDonation.setOnClickListener(v -> submitDonation());
    }

    private void setupPresetButton(MaterialButton button, long amount) {
        button.setOnClickListener(v -> {
            selectedAmount = amount;
            binding.etAmount.setText(String.valueOf(amount));
            binding.etAmount.setSelection(binding.etAmount.length());
        });
    }

    private void highlightSelectedPreset() {
        applyPresetStyle(binding.btnAmount100, selectedAmount == 100L);
        applyPresetStyle(binding.btnAmount300, selectedAmount == 300L);
        applyPresetStyle(binding.btnAmount500, selectedAmount == 500L);
        applyPresetStyle(binding.btnAmount1000, selectedAmount == 1000L);
    }

    private void applyPresetStyle(MaterialButton button, boolean selected) {
        int bgColor = ContextCompat.getColor(requireContext(),
                selected ? R.color.brand_primary_soft : android.R.color.transparent);
        int strokeColor = ContextCompat.getColor(requireContext(),
                selected ? R.color.brand_primary : R.color.stroke_subtle);
        button.setBackgroundTintList(ColorStateList.valueOf(bgColor));
        button.setStrokeColor(ColorStateList.valueOf(strokeColor));
    }

    private void updateSubmitButtonText() {
        if (selectedAmount > 0) {
            binding.btnSubmitDonation.setText("Перевести " + FormatUtils.formatRubles(selectedAmount));
        } else {
            binding.btnSubmitDonation.setText("Перевести");
        }
    }

    private void submitDonation() {
        if (campaign == null) return;

        String error = CharityRepository.validateDonationAmount(selectedAmount);
        if (error != null) {
            binding.tilAmount.setError(error);
            return;
        }

        boolean recurring = binding.toggleFrequency.getCheckedButtonId() == R.id.btnMonthly;
        boolean anonymous = binding.switchAnonymous.isChecked();
        String paymentMethod = binding.togglePayment.getCheckedButtonId() == R.id.btnCard
                ? "Банковская карта" : "СБП";
        String comment = binding.etComment.getText() != null
                ? binding.etComment.getText().toString() : "";

        UserProfile user = authRepository.getCurrentUser();
        String userId = user != null ? user.getUid() : "guest";
        String donorName = user != null ? user.getName() : "Гость";

        binding.btnSubmitDonation.setEnabled(false);

        repository.makeDonation(campaign, userId, donorName, selectedAmount, recurring, anonymous,
                paymentMethod, comment, new DataCallback<Donation>() {
                    @Override
                    public void onSuccess(Donation donation) {
                        if (getContext() != null) {
                            DonationSuccessDialog.show(requireContext(), donation);
                        }
                        if (listener != null) {
                            listener.onDonationCompleted(donation);
                        }
                        dismissAllowingStateLoss();
                    }

                    @Override
                    public void onError(String message) {
                        if (binding == null) return;
                        binding.btnSubmitDonation.setEnabled(true);
                        Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private long parseAmount(String text) {
        try {
            String digits = text.replaceAll("\\s+", "");
            return digits.isEmpty() ? 0L : Long.parseLong(digits);
        } catch (NumberFormatException e) {
            return 0L;
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
