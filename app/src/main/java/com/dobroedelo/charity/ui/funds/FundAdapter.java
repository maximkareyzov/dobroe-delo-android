package com.dobroedelo.charity.ui.funds;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.dobroedelo.charity.databinding.ItemFundBinding;
import com.dobroedelo.charity.model.Fund;
import com.dobroedelo.charity.util.FormatUtils;

import java.util.ArrayList;
import java.util.List;

public class FundAdapter extends RecyclerView.Adapter<FundAdapter.ViewHolder> {

    public interface Listener {
        void onFundClick(Fund fund);
    }

    private final List<Fund> items = new ArrayList<>();
    private final Listener listener;

    public FundAdapter(Listener listener) {
        this.listener = listener;
    }

    public void submitList(List<Fund> funds) {
        items.clear();
        items.addAll(funds);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemFundBinding binding = ItemFundBinding.inflate(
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
        private final ItemFundBinding b;

        ViewHolder(ItemFundBinding binding) {
            super(binding.getRoot());
            this.b = binding;
        }

        void bind(Fund fund) {
            b.tvFundName.setText(fund.getName());
            b.tvFundCityInn.setText(fund.getCity() + " • ИНН " + fund.getInn() + " • Проверен");
            b.tvFundDesc.setText(fund.getDescription());
            b.tvFundTotal.setText("Собрано через платформу: " + FormatUtils.formatRubles(fund.getTotalRaised()));
            b.getRoot().setOnClickListener(v -> listener.onFundClick(fund));
        }
    }
}
