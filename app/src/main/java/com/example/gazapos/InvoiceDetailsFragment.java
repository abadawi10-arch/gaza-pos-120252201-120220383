package com.example.gazapos;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.gazapos.databinding.FragmentInvoiceDetailsBinding;

public class InvoiceDetailsFragment extends Fragment {

    private FragmentInvoiceDetailsBinding binding;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentInvoiceDetailsBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        binding.btnBack.setOnClickListener(v -> {
            if (getActivity() != null) {
                getActivity().getSupportFragmentManager().popBackStack();
            }
        });

        binding.btnShareText.setOnClickListener(v -> {
            String text = "فاتورة: " + binding.tvInvoiceNumber.getText().toString()
                    + "\nالتاريخ: " + binding.tvInvoiceDate.getText().toString()
                    + "\nالإجمالي: " + binding.tvInvoiceTotal.getText().toString();
            Intent shareIntent = new Intent(Intent.ACTION_SEND);
            shareIntent.setType("text/plain");
            shareIntent.putExtra(Intent.EXTRA_TEXT, text);
            startActivity(Intent.createChooser(shareIntent, "مشاركة الفاتورة"));
        });

        binding.btnReturnInvoice.setOnClickListener(v ->
                Toast.makeText(requireContext(), "تم طلب إرجاع الفاتورة", Toast.LENGTH_SHORT).show()
        );
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}