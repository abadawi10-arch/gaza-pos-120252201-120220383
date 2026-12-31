package com.example.gazapos;

import android.app.DatePickerDialog;
import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.gazapos.databinding.FragmentInvoicesListBinding;
import com.google.android.material.chip.Chip;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class InvoicesListFragment extends Fragment {

    private FragmentInvoicesListBinding binding;
    private InvoiceAdapter adapter;
    private final List<InvoiceAdapter.InvoiceItem> allInvoices = new ArrayList<>();
    private final List<InvoiceAdapter.InvoiceItem> filteredInvoices = new ArrayList<>();
    private String selectedDate = "";
    private String selectedType = "الكل";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentInvoicesListBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        adapter = new InvoiceAdapter(filteredInvoices, item ->
                Toast.makeText(requireContext(), "فتح تفاصيل " + item.number, Toast.LENGTH_SHORT).show()
        );
        binding.rvInvoices.setAdapter(adapter);

        binding.btnMenu.setOnClickListener(v ->
                Toast.makeText(requireContext(), "فتح القائمة الجانبية", Toast.LENGTH_SHORT).show()
        );

        binding.cardDateFilter.setOnClickListener(v -> showDatePicker());

        binding.chipGroupFilters.setOnCheckedStateChangeListener((group, checkedIds) -> {
            updateChipStyles();
            if (checkedIds.contains(R.id.chipCash)) {
                selectedType = "كاش";
            } else if (checkedIds.contains(R.id.chipBank)) {
                selectedType = "بنكي";
            } else if (checkedIds.contains(R.id.chipWallet)) {
                selectedType = "محفظة";
            } else if (checkedIds.contains(R.id.chipDebt)) {
                selectedType = "دين";
            } else {
                selectedType = "الكل";
            }
            applyFilters();
        });

        applyFilters();
    }

    private void showDatePicker() {
        Calendar calendar = Calendar.getInstance();
        DatePickerDialog dialog = new DatePickerDialog(
                requireContext(),
                (view, year, month, dayOfMonth) -> {
                    selectedDate = String.format(Locale.US, "%04d-%02d-%02d", year, month + 1, dayOfMonth);
                    binding.tvDateFilter.setText(selectedDate);
                    applyFilters();
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
        );
        dialog.show();
    }

    private void updateChipStyles() {
        Chip[] chips = {
                binding.chipAll,
                binding.chipCash,
                binding.chipBank,
                binding.chipWallet,
                binding.chipDebt
        };
        for (Chip chip : chips) {
            if (chip.isChecked()) {
                chip.setChipBackgroundColorResource(android.R.color.transparent);
                chip.setChipBackgroundColor(android.content.res.ColorStateList.valueOf(Color.parseColor("#006D65")));
                chip.setTextColor(Color.WHITE);
                chip.setChipStrokeWidth(0f);
            } else {
                chip.setChipBackgroundColor(android.content.res.ColorStateList.valueOf(Color.WHITE));
                chip.setTextColor(Color.parseColor("#1A2426"));
                chip.setChipStrokeColor(android.content.res.ColorStateList.valueOf(Color.parseColor("#E2E8EA")));
                chip.setChipStrokeWidth(1f);
            }
        }
    }

    private void applyFilters() {
        filteredInvoices.clear();
        for (InvoiceAdapter.InvoiceItem item : allInvoices) {
            boolean matchesType = selectedType.equals("الكل") || item.paymentType.equals(selectedType);
            boolean matchesDate = selectedDate.isEmpty() || item.dateTime.startsWith(selectedDate);
            if (matchesType && matchesDate) {
                filteredInvoices.add(item);
            }
        }
        adapter.updateList(filteredInvoices);
        boolean isEmpty = filteredInvoices.isEmpty();
        binding.tvEmptyState.setVisibility(isEmpty ? View.VISIBLE : View.GONE);
        binding.rvInvoices.setVisibility(isEmpty ? View.GONE : View.VISIBLE);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}