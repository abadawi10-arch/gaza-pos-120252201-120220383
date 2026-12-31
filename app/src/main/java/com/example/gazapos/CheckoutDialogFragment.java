package com.example.gazapos;

import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;

import com.example.gazapos.databinding.DialogCheckoutBinding;
import com.google.android.material.button.MaterialButton;

import java.util.Locale;

public class CheckoutDialogFragment extends DialogFragment {

    private DialogCheckoutBinding binding;
    private double totalAmount = 65.00;
    private String selectedMethod = "SPLIT";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = DialogCheckoutBinding.inflate(inflater, container, false);
        if (getDialog() != null && getDialog().getWindow() != null) {
            getDialog().getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        }
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        binding.tvTotalRequired.setText(String.format(Locale.US, "الإجمالي المطلوب: %.2f ₪", totalAmount));
        binding.tvSplitHint.setText(String.format(Locale.US, "قسم المبلغ بحيث يساوي %.2f ₪:", totalAmount));

        binding.btnClose.setOnClickListener(v -> dismiss());

        binding.btnCash.setOnClickListener(v -> selectPaymentMethod("CASH", binding.btnCash));
        binding.btnBank.setOnClickListener(v -> selectPaymentMethod("BANK", binding.btnBank));
        binding.btnWallet.setOnClickListener(v -> selectPaymentMethod("WALLET", binding.btnWallet));
        binding.btnDebt.setOnClickListener(v -> selectPaymentMethod("DEBT", binding.btnDebt));
        binding.btnSplit.setOnClickListener(v -> selectPaymentMethod("SPLIT", binding.btnSplit));

        binding.cardCustomerSelector.setOnClickListener(v ->
                Toast.makeText(requireContext(), "اختيار الزبون", Toast.LENGTH_SHORT).show()
        );

        binding.btnSaveInvoice.setOnClickListener(v -> {
            Toast.makeText(requireContext(), "تم حفظ الفاتورة بنجاح", Toast.LENGTH_SHORT).show();
            dismiss();
        });
    }

    private void selectPaymentMethod(String method, MaterialButton selectedButton) {
        selectedMethod = method;
        MaterialButton[] buttons = {
                binding.btnCash,
                binding.btnBank,
                binding.btnWallet,
                binding.btnDebt,
                binding.btnSplit
        };

        for (MaterialButton btn : buttons) {
            if (btn == selectedButton) {
                btn.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#006D65")));
                btn.setTextColor(Color.WHITE);
            } else {
                btn.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#F1F5F9")));
                btn.setTextColor(Color.parseColor("#1A2426"));
            }
        }

        boolean showSplitBox = method.equals("SPLIT") || method.equals("DEBT");
        binding.cardSplitDetails.setVisibility(showSplitBox ? View.VISIBLE : View.GONE);
    }

    @Override
    public void onStart() {
        super.onStart();
        if (getDialog() != null && getDialog().getWindow() != null) {
            getDialog().getWindow().setLayout(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
            );
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}