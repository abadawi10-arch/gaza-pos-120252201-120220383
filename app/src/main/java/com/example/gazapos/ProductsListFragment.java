package com.example.gazapos;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.RecyclerView;

import com.example.gazapos.db.Product;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;

import java.util.ArrayList;
import java.util.List;

public class ProductsListFragment extends Fragment {

    private RecyclerView rvProducts;
    private TextView tvEmptyState;
    private EditText etSearch;
    private ImageButton btnMenu, btnAddProduct;
    private ChipGroup chipGroupFilters;
    private Chip chipAll, chipLowStock, chipCategorySample;

    private ProductAdapter adapter;
    private final List<Product> allProducts = new ArrayList<>();
    private final List<Product> filteredProducts = new ArrayList<>();

    private String currentSearchQuery = "";
    private String currentFilter = "ALL"; // ALL, LOW_STOCK

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.activity_products_list_fragment, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        rvProducts = view.findViewById(R.id.rvProducts);
        tvEmptyState = view.findViewById(R.id.tvEmptyState);
        etSearch = view.findViewById(R.id.etSearch);
        btnMenu = view.findViewById(R.id.btnMenu);
        btnAddProduct = view.findViewById(R.id.btnAddProduct);
        chipGroupFilters = view.findViewById(R.id.chipGroupFilters);
        chipAll = view.findViewById(R.id.chipAll);
        chipLowStock = view.findViewById(R.id.chipLowStock);
        chipCategorySample = view.findViewById(R.id.chipCategorySample);

        // القائمة فارغة مبدئياً لحين إضافة منتجات من شاشة إضافة منتج
        updateFilterChipsCount();

        adapter = new ProductAdapter(requireContext(), filteredProducts, product ->
                Toast.makeText(requireContext(), "تم اختيار: " + product.name, Toast.LENGTH_SHORT).show()
        );
        rvProducts.setAdapter(adapter);
        applyFilters();

        btnMenu.setOnClickListener(v ->
                Toast.makeText(requireContext(), "فتح القائمة الجانبية", Toast.LENGTH_SHORT).show()
        );

        btnAddProduct.setOnClickListener(v ->
                Toast.makeText(requireContext(), "فتح شاشة إضافة منتج", Toast.LENGTH_SHORT).show()
        );

        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                currentSearchQuery = s.toString().trim().toLowerCase();
                applyFilters();
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        chipGroupFilters.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (checkedIds.isEmpty()) {
                currentFilter = "ALL";
                chipAll.setChecked(true);
            } else {
                int id = checkedIds.get(0);
                if (id == R.id.chipLowStock) {
                    currentFilter = "LOW_STOCK";
                } else {
                    currentFilter = "ALL";
                }
            }
            applyFilters();
        });
    }

    private void updateFilterChipsCount() {
        int lowStockCount = 0;
        for (Product p : allProducts) {
            if (p.quantity <= p.minStock) lowStockCount++;
        }
        chipAll.setText("الكل (" + allProducts.size() + ")");
        chipLowStock.setText("نواقص (" + lowStockCount + ")");
    }

    private void applyFilters() {
        filteredProducts.clear();
        for (Product p : allProducts) {
            boolean matchesFilter = currentFilter.equals("ALL")
                    || (currentFilter.equals("LOW_STOCK") && p.quantity <= p.minStock);

            boolean matchesCode = p.code != null && p.code.toLowerCase().contains(currentSearchQuery);
            boolean matchesSearch = currentSearchQuery.isEmpty()
                    || p.name.toLowerCase().contains(currentSearchQuery)
                    || matchesCode;

            if (matchesFilter && matchesSearch) {
                filteredProducts.add(p);
            }
        }

        adapter.updateList(filteredProducts);
        tvEmptyState.setVisibility(filteredProducts.isEmpty() ? View.VISIBLE : View.GONE);
        rvProducts.setVisibility(filteredProducts.isEmpty() ? View.GONE : View.VISIBLE);
    }
}