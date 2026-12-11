package com.dobroedelo.charity.ui.funds;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.dobroedelo.charity.data.AuthRepository;
import com.dobroedelo.charity.data.CharityRepository;
import com.dobroedelo.charity.data.DataCallback;
import com.dobroedelo.charity.databinding.ActivityFundDetailBinding;
import com.dobroedelo.charity.model.Campaign;
import com.dobroedelo.charity.model.Fund;
import com.dobroedelo.charity.model.UserProfile;
import com.dobroedelo.charity.ui.common.CampaignAdapter;
import com.dobroedelo.charity.ui.detail.CampaignDetailActivity;
import com.dobroedelo.charity.ui.donation.DonationBottomSheet;
import com.dobroedelo.charity.util.FormatUtils;

import java.util.ArrayList;
import java.util.List;

public class FundDetailActivity extends AppCompatActivity {

    public static final String EXTRA_FUND_ID = "extra_fund_id";

    private ActivityFundDetailBinding binding;
    private CharityRepository repository;
    private AuthRepository authRepository;
    private CampaignAdapter adapter;
    private String fundId;

    public static Intent createIntent(Context context, String fundId) {
        Intent intent = new Intent(context, FundDetailActivity.class);
        intent.putExtra(EXTRA_FUND_ID, fundId);
        return intent;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityFundDetailBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        repository = CharityRepository.getInstance(this);
        authRepository = new AuthRepository(this);
        fundId = getIntent().getStringExtra(EXTRA_FUND_ID);
        if (fundId == null) {
            finish();
            return;
        }

        binding.btnBack.setOnClickListener(v -> finish());

        Fund fund = repository.findFundById(fundId);
        if (fund != null) {
            binding.tvToolbarTitle.setText(fund.getName());
            binding.tvFundMeta.setText(fund.getCity() + " • ИНН " + fund.getInn()
                    + " • Собрано " + FormatUtils.formatRubles(fund.getTotalRaised()));
            binding.tvFundDescription.setText(fund.getDescription());
            binding.tvFundReport.setText("Отчётность: " + fund.getReportSummary());
        }

        adapter = new CampaignAdapter(new CampaignAdapter.Listener() {
            @Override
            public void onCampaignClick(Campaign campaign) {
                startActivity(CampaignDetailActivity.createIntent(FundDetailActivity.this, campaign.getId()));
            }

            @Override
            public void onHelpClick(Campaign campaign) {
                DonationBottomSheet sheet = DonationBottomSheet.newInstance(campaign.getId());
                sheet.setOnDonationCompleteListener(donation -> loadFundCampaigns());
                sheet.show(getSupportFragmentManager(), "donation_sheet");
            }

            @Override
            public void onFavoriteClick(Campaign campaign) {
                UserProfile user = authRepository.getCurrentUser();
                boolean added = repository.toggleFavorite(campaign.getId(), user != null ? user.getUid() : null);
                loadFundCampaigns();
                Toast.makeText(FundDetailActivity.this,
                        added ? "Добавлено в избранное" : "Удалено из избранного",
                        Toast.LENGTH_SHORT).show();
            }
        });

        binding.rvFundCampaigns.setLayoutManager(new LinearLayoutManager(this));
        binding.rvFundCampaigns.setAdapter(adapter);

        loadFundCampaigns();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (repository != null) {
            loadFundCampaigns();
        }
    }

    private void loadFundCampaigns() {
        repository.loadCampaigns(new DataCallback<List<Campaign>>() {
            @Override
            public void onSuccess(List<Campaign> result) {
                List<Campaign> own = new ArrayList<>();
                for (Campaign c : result) {
                    if (fundId.equals(c.getFundId())) own.add(c);
                }
                adapter.submitList(own, repository.getFavoriteIds());
            }

            @Override
            public void onError(String message) {
                Toast.makeText(FundDetailActivity.this, message, Toast.LENGTH_SHORT).show();
            }
        });
    }
}
