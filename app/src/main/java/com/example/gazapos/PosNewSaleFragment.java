package com.example.gazapos;

import android.content.res.ColorStateList;
import android.graphics.Color;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.gazapos.databinding.PosNewSaleFragmentBinding;
import com.example.gazapos.db.Product;
import com.google.android.material.chip.Chip;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class PosNewSaleFragment extends Fragment {

    private PosNewSaleFragmentBinding binding;
    private PosProductAdapter adapter;
    private final List<Product> allProducts = new ArrayList<>();
    private final List<Product> filteredProducts = new ArrayList<>();
    private double cartTotal = 0.0;
    private int cartItemsCount = 0;
    private String selectedCategory = "الكل";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = PosNewSaleFragmentBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        adapter = new PosProductAdapter(filteredProducts, product -> {
            cartTotal += product.sellPrice;
            cartItemsCount++;
            updateCartSummary();
            Toast.makeText(requireContext(), "تمت إضافة: " + product.name, Toast.LENGTH_SHORT).show();
        });
        binding.rvPosProducts.setAdapter(adapter);

        binding.btnMenu.setOnClickListener(v ->
                Toast.makeText(requireContext(), "فتح القائمة الجانبية", Toast.LENGTH_SHORT).show()
        );

        binding.btnCart.setOnClickListener(v -> openCheckout());
        binding.btnCartSummary.setOnClickListener(v -> openCheckout());

        binding.etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                applyFilters();
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        binding.chipGroupFilters.setOnCheckedStateChangeListener((group, checkedIds) -> {
            updateChipStyles();
            if (checkedIds.contains(R.id.chipFood)) {
                selectedCategory = "غذائية";
            } else if (checkedIds.contains(R.id.chipDrinks)) {
                selectedCategory = "مشروبات";
            } else if (checkedIds.contains(R.id.chipDairy)) {
                selectedCategory = "ألبان";
            } else {
                selectedCategory = "الكل";
            }
            applyFilters();
        });

        updateCartSummary();
        applyFilters();
    }

    private void openCheckout() {
        if (cartItemsCount == 0) {
            Toast.makeText(requireContext(), "السلة فارغة", Toast.LENGTH_SHORT).show();
            return;
        }
        CheckoutDialogFragment dialog = new CheckoutDialogFragment();
        dialog.show(getParentFragmentManager(), "CheckoutDialog");
    }

    private void updateChipStyles() {
        Chip[] chips = {
                binding.chipAll,
                binding.chipFood,
                binding.chipDrinks,
                binding.chipDairy
        };
        for (Chip chip : chips) {
            if (chip.isChecked()) {
                chip.setChipBackgroundColor(ColorStateList.valueOf(Color.parseColor("#006D65")));
                chip.setTextColor(Color.WHITE);
                chip.setChipStrokeWidth(0f);
            } else {
                chip.setChipBackgroundColor(ColorStateList.valueOf(Color.WHITE));
                chip.setTextColor(Color.parseColor("#1A2426"));
                chip.setChipStrokeColor(ColorStateList.valueOf(Color.parseColor("#E2E8EA")));
                chip.setChipStrokeWidth(1f);
            }
        }
    }

    private void applyFilters() {
        String query = binding.etSearch.getText().toString().trim().toLowerCase(Locale.ROOT);
        filteredProducts.clear();

        for (Product product : allProducts) {
            boolean matchesQuery = query.isEmpty() ||
                    (product.name != null && product.name.toLowerCase(Locale.ROOT).contains(query));
            if (matchesQuery) {
                filteredProducts.add(product);
            }
        }

        adapter.updateList(filteredProducts);
        boolean isEmpty = filteredProducts.isEmpty();
        binding.tvEmptyState.setVisibility(isEmpty ? View.VISIBLE : View.GONE);
        binding.rvPosProducts.setVisibility(isEmpty ? View.GONE : View.VISIBLE);
    }

    private void updateCartSummary() {
        binding.tvCartCountLabel.setText("السلة (" + cartItemsCount + " أصناف) - متابعة");
        binding.tvCartTotal.setText(String.format(Locale.US, "%.2f ₪", cartTotal));
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}