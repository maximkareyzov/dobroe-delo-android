package com.dobroedelo.charity.ui.donation;

import android.content.Context;
import android.content.Intent;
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

        binding.btnShareReceipt.setOnClickListener(v -> {
            Intent shareIntent = new Intent(Intent.ACTION_SEND);
            shareIntent.setType("text/plain");
            shareIntent.putExtra(Intent.EXTRA_SUBJECT, "Чек пожертвования — Доброе Дело");
            shareIntent.putExtra(Intent.EXTRA_TEXT, "Я поддержал(а) сбор в приложении «Доброе Дело»!\n\n" + receipt);
            context.startActivity(Intent.createChooser(shareIntent, "Поделиться чеком"));
        });

        binding.btnCloseReceipt.setOnClickListener(v -> dialog.dismiss());
        dialog.show();
    }
}
