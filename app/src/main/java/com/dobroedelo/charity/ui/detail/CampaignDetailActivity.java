package com.dobroedelo.charity.ui.detail;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.dobroedelo.charity.R;
import com.dobroedelo.charity.data.AuthRepository;
import com.dobroedelo.charity.data.CharityRepository;
import com.dobroedelo.charity.data.DataCallback;
import com.dobroedelo.charity.databinding.ActivityCampaignDetailBinding;
import com.dobroedelo.charity.model.Campaign;
import com.dobroedelo.charity.model.Donation;
import com.dobroedelo.charity.model.Fund;
import com.dobroedelo.charity.model.UserProfile;
import com.dobroedelo.charity.ui.common.BannerStyleHelper;
import com.dobroedelo.charity.ui.donation.DonationBottomSheet;
import com.dobroedelo.charity.ui.funds.FundDetailActivity;
import com.dobroedelo.charity.util.FormatUtils;

import java.util.List;

public class CampaignDetailActivity extends AppCompatActivity {

    public static final String EXTRA_CAMPAIGN_ID = "extra_campaign_id";

    private ActivityCampaignDetailBinding binding;
    private CharityRepository repository;
    private AuthRepository authRepository;
    private RecentDonationAdapter donationAdapter;

    private String campaignId;
    private Campaign currentCampaign;

    public static Intent createIntent(Context context, String campaignId) {
        Intent intent = new Intent(context, CampaignDetailActivity.class);
        intent.putExtra(EXTRA_CAMPAIGN_ID, campaignId);
        return intent;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityCampaignDetailBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        repository = CharityRepository.getInstance(this);
        authRepository = new AuthRepository(this);
        campaignId = getIntent().getStringExtra(EXTRA_CAMPAIGN_ID);
        if (campaignId == null) {
            finish();
            return;
        }

        donationAdapter = new RecentDonationAdapter();
        binding.rvRecentDonations.setLayoutManager(new LinearLayoutManager(this));
        binding.rvRecentDonations.setAdapter(donationAdapter);

        binding.btnBack.setOnClickListener(v -> finish());
        binding.btnFavorite.setOnClickListener(v -> toggleFavorite());
        binding.btnReports.setOnClickListener(v -> showFundReportsDialog());
        binding.fundBadgeRow.setOnClickListener(v -> {
            if (currentCampaign != null && currentCampaign.getFundId() != null) {
                startActivity(FundDetailActivity.createIntent(this, currentCampaign.getFundId()));
            }
        });
        binding.btnDonateNow.setOnClickListener(v -> onDonateClicked());

        loadData();
    }

    protected void onDonateClicked() {
        if (currentCampaign == null) return;
        DonationBottomSheet sheet = DonationBottomSheet.newInstance(currentCampaign.getId());
        sheet.setOnDonationCompleteListener(donation -> loadData());
        sheet.show(getSupportFragmentManager(), "donation_sheet");
    }

    protected void loadData() {
        repository.loadCampaignById(campaignId, new DataCallback<Campaign>() {
            @Override
            public void onSuccess(Campaign campaign) {
                currentCampaign = campaign;
                renderCampaign(campaign);
                loadRecentDonations();
            }

            @Override
            public void onError(String message) {
                Toast.makeText(CampaignDetailActivity.this, message, Toast.LENGTH_SHORT).show();
                finish();
            }
        });
    }

    private void renderCampaign(Campaign c) {
        binding.heroBanner.setBackgroundResource(BannerStyleHelper.getBannerDrawable(c.getBannerKey()));
        binding.ivHeroIllustration.setImageResource(BannerStyleHelper.getIllustrationDrawable(c.getBannerKey()));
        binding.tvFundBadge.setText(c.getFundName() + " • Проверен");
        binding.tvTitle.setText(c.getTitle());
        binding.tvCollected.setText(FormatUtils.formatRubles(c.getCollectedAmount()));
        binding.tvTarget.setText("из " + FormatUtils.formatRubles(c.getTargetAmount()));
        binding.progressBar.setProgress(c.getProgressPercent());
        binding.tvMeta.setText(
                FormatUtils.formatDonorsCount(c.getDonorsCount()) + " • " + FormatUtils.formatDaysLeft(c.getDaysLeft())
        );
        binding.tvFullDescription.setText(c.getFullDescription());
        updateFavoriteIcon();
    }

    private void loadRecentDonations() {
        repository.loadDonationsForCampaign(campaignId, new DataCallback<List<Donation>>() {
            @Override
            public void onSuccess(List<Donation> result) {
                donationAdapter.submitList(result);
                binding.tvNoDonations.setVisibility(result.isEmpty() ? View.VISIBLE : View.GONE);
            }

            @Override
            public void onError(String message) {
                binding.tvNoDonations.setVisibility(View.VISIBLE);
            }
        });
    }

    private void toggleFavorite() {
        if (currentCampaign == null) return;
        UserProfile user = authRepository.getCurrentUser();
        boolean added = repository.toggleFavorite(currentCampaign.getId(), user != null ? user.getUid() : null);
        updateFavoriteIcon();
        Toast.makeText(this, added ? "Добавлено в избранное" : "Удалено из избранного", Toast.LENGTH_SHORT).show();
    }

    private void updateFavoriteIcon() {
        if (currentCampaign == null) return;
        boolean fav = repository.isFavorite(currentCampaign.getId());
        binding.btnFavorite.setImageResource(fav ? R.drawable.ic_heart_filled : R.drawable.ic_heart_outline);
    }

    private void showFundReportsDialog() {
        if (currentCampaign == null) return;
        Fund fund = repository.findFundById(currentCampaign.getFundId());
        String message = fund != null
                ? "Организация: " + fund.getName()
                + "\nГород: " + fund.getCity()
                + "\nИНН: " + fund.getInn()
                + "\n\nОтчётность:\n" + fund.getReportSummary()
                : "Фонд прошёл проверку документов и регулярно публикует финансовые отчёты.";

        new AlertDialog.Builder(this)
                .setTitle("Отчёты и документы фонда")
                .setMessage(message)
                .setPositiveButton("Закрыть", null)
                .show();
    }

    protected Campaign getCurrentCampaign() {
        return currentCampaign;
    }
}
