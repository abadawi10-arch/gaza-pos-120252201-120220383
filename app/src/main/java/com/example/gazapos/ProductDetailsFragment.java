package com.example.gazapos;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;

import java.util.Locale;

public class ProductDetailsFragment extends Fragment {

    private ImageButton btnBack;
    private TextView tvDetailName, tvDetailMeta, tvBuyPrice, tvSellPrice, tvProfit;
    private TextView tvCurrentQty, tvMinStock, tvEmptyMovements;
    private MaterialButton btnEditProduct, btnRestock, btnAdjust;
    private RecyclerView rvStockMovements;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.product_details_fragment, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        btnBack = view.findViewById(R.id.btnBack);
        tvDetailName = view.findViewById(R.id.tvDetailName);
        tvDetailMeta = view.findViewById(R.id.tvDetailMeta);
        tvBuyPrice = view.findViewById(R.id.tvBuyPrice);
        tvSellPrice = view.findViewById(R.id.tvSellPrice);
        tvProfit = view.findViewById(R.id.tvProfit);
        tvCurrentQty = view.findViewById(R.id.tvCurrentQty);
        tvMinStock = view.findViewById(R.id.tvMinStock);
        btnEditProduct = view.findViewById(R.id.btnEditProduct);
        btnRestock = view.findViewById(R.id.btnRestock);
        btnAdjust = view.findViewById(R.id.btnAdjust);
        rvStockMovements = view.findViewById(R.id.rvStockMovements);
        tvEmptyMovements = view.findViewById(R.id.tvEmptyMovements);

        tvEmptyMovements.setVisibility(View.VISIBLE);

        btnBack.setOnClickListener(v -> {
            if (getParentFragmentManager().getBackStackEntryCount() > 0) {
                getParentFragmentManager().popBackStack();
            }
        });

        btnEditProduct.setOnClickListener(v ->
                Toast.makeText(requireContext(), "فتح شاشة تعديل المنتج", Toast.LENGTH_SHORT).show()
        );

        btnRestock.setOnClickListener(v ->
                Toast.makeText(requireContext(), "فتح نافذة إعادة التخزين (Restock)", Toast.LENGTH_SHORT).show()
        );

        btnAdjust.setOnClickListener(v ->
                Toast.makeText(requireContext(), "فتح نافذة تعديل الجرد (Adjust)", Toast.LENGTH_SHORT).show()
        );
    }

    public void bindProductData(String name, String category, String code,
                                double buyPrice, double sellPrice,
                                double quantity, String unit, double minStock) {
        double profit = sellPrice - buyPrice;
        tvDetailName.setText(name);
        tvDetailMeta.setText(category + " • " + code);
        tvBuyPrice.setText(String.format(Locale.US, "%.2f ₪", buyPrice));
        tvSellPrice.setText(String.format(Locale.US, "%.2f ₪", sellPrice));
        tvProfit.setText(String.format(Locale.US, "%.2f ₪", profit));
        tvCurrentQty.setText(String.format(Locale.US, "المتوفر حالياً: %.0f %s", quantity, unit));
        tvMinStock.setText(String.format(Locale.US, "الحد الأدنى: %.0f", minStock));
    }
}