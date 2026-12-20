package com.dobroedelo.charity.ui.common;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.dobroedelo.charity.R;
import com.dobroedelo.charity.databinding.ItemCampaignBinding;
import com.dobroedelo.charity.model.Campaign;
import com.dobroedelo.charity.util.FormatUtils;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class CampaignAdapter extends RecyclerView.Adapter<CampaignAdapter.ViewHolder> {

    public interface Listener {
        void onCampaignClick(Campaign campaign);
        void onHelpClick(Campaign campaign);
        void onFavoriteClick(Campaign campaign);
    }

    private final List<Campaign> items = new ArrayList<>();
    private final Set<String> favoriteIds = new HashSet<>();
    private final Listener listener;

    public CampaignAdapter(Listener listener) {
        this.listener = listener;
    }

    public void submitList(List<Campaign> campaigns, Set<String> favorites) {
        items.clear();
        items.addAll(campaigns);
        favoriteIds.clear();
        favoriteIds.addAll(favorites);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemCampaignBinding binding = ItemCampaignBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new ViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        holder.bind(items.get(position));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    class ViewHolder extends RecyclerView.ViewHolder {
        private final ItemCampaignBinding b;

        ViewHolder(ItemCampaignBinding binding) {
            super(binding.getRoot());
            this.b = binding;
        }

        void bind(Campaign campaign) {
            b.bannerContainer.setBackgroundResource(BannerStyleHelper.getBannerDrawable(campaign.getBannerKey()));
            b.ivBannerIllustration.setImageResource(BannerStyleHelper.getIllustrationDrawable(campaign.getBannerKey()));
            b.tvCategoryBadge.setText(campaign.getCategory());
            b.tvUrgentBadge.setVisibility(campaign.isUrgent() ? View.VISIBLE : View.GONE);
            b.tvFundName.setText(campaign.getFundName());
            b.tvTitle.setText(campaign.getTitle());
            b.tvShortDesc.setText(campaign.getShortDescription());

            int pct = campaign.getProgressPercent();
            b.progressBar.setProgress(pct);
            b.tvCollected.setText(FormatUtils.formatRubles(campaign.getCollectedAmount()));
            b.tvTarget.setText("из " + FormatUtils.formatRubles(campaign.getTargetAmount()));
            b.tvPercent.setText(pct + "%");

            boolean fav = favoriteIds.contains(campaign.getId());
            b.btnFavorite.setIconResource(fav ? R.drawable.ic_heart_filled : R.drawable.ic_heart_outline);

            b.getRoot().setOnClickListener(v -> listener.onCampaignClick(campaign));
            b.btnHelp.setOnClickListener(v -> listener.onHelpClick(campaign));
            b.btnFavorite.setOnClickListener(v -> listener.onFavoriteClick(campaign));
        }
    }
}
