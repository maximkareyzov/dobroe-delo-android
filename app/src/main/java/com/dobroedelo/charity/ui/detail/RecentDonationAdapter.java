package com.dobroedelo.charity.ui.detail;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.dobroedelo.charity.databinding.ItemRecentDonationBinding;
import com.dobroedelo.charity.model.Donation;
import com.dobroedelo.charity.util.FormatUtils;

import java.util.ArrayList;
import java.util.List;

public class RecentDonationAdapter extends RecyclerView.Adapter<RecentDonationAdapter.ViewHolder> {

    private final List<Donation> items = new ArrayList<>();

    public void submitList(List<Donation> donations) {
        items.clear();
        items.addAll(donations);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemRecentDonationBinding binding = ItemRecentDonationBinding.inflate(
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

    static class ViewHolder extends RecyclerView.ViewHolder {
        private final ItemRecentDonationBinding b;

        ViewHolder(ItemRecentDonationBinding binding) {
            super(binding.getRoot());
            this.b = binding;
        }

        void bind(Donation donation) {
            String name = donation.getDisplayDonorName();
            b.tvAvatar.setText(name.substring(0, 1).toUpperCase());

            String time = FormatUtils.formatRelativeTime(donation.getCreatedAt(), System.currentTimeMillis());
            b.tvDonorLine.setText(name + " • " + time);
            b.tvAmount.setText("+" + FormatUtils.formatRubles(donation.getAmount()));

            String comment = donation.getComment();
            if (comment != null && !comment.trim().isEmpty()) {
                b.tvComment.setText(comment.trim());
                b.tvComment.setVisibility(View.VISIBLE);
            } else {
                b.tvComment.setVisibility(View.GONE);
            }
        }
    }
}
