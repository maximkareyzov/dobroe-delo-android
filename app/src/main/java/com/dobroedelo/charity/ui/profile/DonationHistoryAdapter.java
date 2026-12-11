package com.dobroedelo.charity.ui.profile;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.dobroedelo.charity.databinding.ItemDonationHistoryBinding;
import com.dobroedelo.charity.model.Donation;
import com.dobroedelo.charity.util.FormatUtils;

import java.util.ArrayList;
import java.util.List;

public class DonationHistoryAdapter extends RecyclerView.Adapter<DonationHistoryAdapter.ViewHolder> {

    public interface Listener {
        void onDonationClick(Donation donation);
    }

    private final List<Donation> items = new ArrayList<>();
    private final Listener listener;

    public DonationHistoryAdapter(Listener listener) {
        this.listener = listener;
    }

    public void submitList(List<Donation> donations) {
        items.clear();
        items.addAll(donations);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemDonationHistoryBinding binding = ItemDonationHistoryBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new ViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        holder.bind(items.get(position), position == items.size() - 1);
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    class ViewHolder extends RecyclerView.ViewHolder {
        private final ItemDonationHistoryBinding b;

        ViewHolder(ItemDonationHistoryBinding binding) {
            super(binding.getRoot());
            this.b = binding;
        }

        void bind(Donation d, boolean isLast) {
            b.tvHistoryTitle.setText(d.getCampaignTitle());
            String freq = d.isRecurring() ? "Ежемесячно" : "Разово";
            b.tvHistoryMeta.setText(FormatUtils.formatShortDate(d.getCreatedAt()) + " • " + freq);
            b.tvHistoryAmount.setText("+" + FormatUtils.formatRubles(d.getAmount()));
            b.divider.setVisibility(isLast ? View.GONE : View.VISIBLE);
            b.getRoot().setOnClickListener(v -> listener.onDonationClick(d));
        }
    }
}
