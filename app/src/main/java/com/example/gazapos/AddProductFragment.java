package com.example.gazapos;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.gazapos.db.Product;
import com.google.android.material.button.MaterialButton;

public class AddProductFragment extends Fragment {

    private ImageButton btnBack;
    private EditText etProductName, etProductCode, etCategory;
    private EditText etBuyPrice, etSellPrice, etQuantity, etUnit, etMinStock;
    private MaterialButton btnSaveProduct;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.activity_add_product_fragment, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        btnBack = view.findViewById(R.id.btnBack);
        etProductName = view.findViewById(R.id.etProductName);
        etProductCode = view.findViewById(R.id.etProductCode);
        etCategory = view.findViewById(R.id.etCategory);
        etBuyPrice = view.findViewById(R.id.etBuyPrice);
        etSellPrice = view.findViewById(R.id.etSellPrice);
        etQuantity = view.findViewById(R.id.etQuantity);
        etUnit = view.findViewById(R.id.etUnit);
        etMinStock = view.findViewById(R.id.etMinStock);
        btnSaveProduct = view.findViewById(R.id.btnSaveProduct);

        btnBack.setOnClickListener(v -> {
            if (getParentFragmentManager().getBackStackEntryCount() > 0) {
                getParentFragmentManager().popBackStack();
            }
        });

        btnSaveProduct.setOnClickListener(v -> saveProduct());
    }

    private void saveProduct() {
        String name = etProductName.getText().toString().trim();
        String code = etProductCode.getText().toString().trim();
        String unit = etUnit.getText().toString().trim();

        if (name.isEmpty()) {
            etProductName.setError("الرجاء إدخال اسم المنتج");
            etProductName.requestFocus();
            return;
        }

        if (unit.isEmpty()) {
            unit = "قطعة";
        }

        double buyPrice = parseDoubleSafe(etBuyPrice.getText().toString());
        double sellPrice = parseDoubleSafe(etSellPrice.getText().toString());
        double quantity = parseDoubleSafe(etQuantity.getText().toString());
        double minStock = parseDoubleSafe(etMinStock.getText().toString());

        int categoryId = 1;

        Product newProduct = new Product(
                categoryId,
                name,
                code,
                buyPrice,
                sellPrice,
                quantity,
                unit,
                minStock,
                true
        );

        Toast.makeText(requireContext(), "تم تجهيز المنتج للحفظ: " + newProduct.name, Toast.LENGTH_SHORT).show();

        if (getParentFragmentManager().getBackStackEntryCount() > 0) {
            getParentFragmentManager().popBackStack();
        }
    }

    private double parseDoubleSafe(String value) {
        try {
            return Double.parseDouble(value.trim());
        } catch (NumberFormatException e) {
            return 0.0;
        }
    }
}