package com.dobroedelo.charity.ui.donation;

import android.content.Context;
import android.view.LayoutInflater;

import androidx.appcompat.app.AlertDialog;

import com.dobroedelo.charity.databinding.DialogDonationSuccessBinding;
import com.dobroedelo.charity.model.Donation;
import com.dobroedelo.charity.util.FormatUtils;

public final class DonationSuccessDialog {

    private DonationSuccessDialog() {
    }

    public static void show(Context context, Donation donation) {
        DialogDonationSuccessBinding binding = DialogDonationSuccessBinding.inflate(
                LayoutInflater.from(context));

        String typeText = donation.isRecurring() ? "Ежемесячная помощь" : "Разовое пожертвование";
        String receipt = "Чек № " + donation.getId()
                + "\nДата: " + FormatUtils.formatReceiptDate(donation.getCreatedAt())
                + "\nСбор: " + donation.getCampaignTitle()
                + "\nФонд: " + donation.getFundName()
                + "\nСумма: " + FormatUtils.formatRubles(donation.getAmount())
                + "\nФормат: " + typeText
                + "\nСпособ: " + donation.getPaymentMethod();

        binding.tvReceiptSummary.setText(receipt);

        AlertDialog dialog = new AlertDialog.Builder(context)
                .setView(binding.getRoot())
                .create();
        binding.btnCloseReceipt.setOnClickListener(v -> dialog.dismiss());
        dialog.show();
    }
}
