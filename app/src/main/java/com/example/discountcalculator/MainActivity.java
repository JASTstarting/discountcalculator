package com.example.discountcalculator;

import android.content.Context;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private EditText amountInput;
    private TextView purchaseAmountText;
    private TextView discountPercentText;
    private TextView discountAmountText;
    private TextView totalAmountText;

    private final DecimalFormat moneyFormat;

    public MainActivity() {
        DecimalFormatSymbols symbols = new DecimalFormatSymbols(new Locale("ru", "RU"));
        symbols.setGroupingSeparator(' ');
        symbols.setDecimalSeparator(',');
        moneyFormat = new DecimalFormat("#,##0.00", symbols);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        amountInput = findViewById(R.id.amountInput);
        Button calculateButton = findViewById(R.id.calculateButton);
        purchaseAmountText = findViewById(R.id.purchaseAmountText);
        discountPercentText = findViewById(R.id.discountPercentText);
        discountAmountText = findViewById(R.id.discountAmountText);
        totalAmountText = findViewById(R.id.totalAmountText);

        calculateButton.setOnClickListener(v -> calculateDiscount());
    }

    private void calculateDiscount() {
        String input = amountInput.getText().toString().trim();

        if (TextUtils.isEmpty(input)) {
            showToast(R.string.error_empty);
            return;
        }

        double purchaseAmount;
        try {
            String normalizedInput = input.replace(',', '.');
            purchaseAmount = Double.parseDouble(normalizedInput);
        } catch (NumberFormatException e) {
            showToast(R.string.error_invalid);
            return;
        }

        if (purchaseAmount < 0) {
            showToast(R.string.error_negative);
            return;
        }

        int discountPercent = getDiscountPercent(purchaseAmount);
        double discountAmount = purchaseAmount * discountPercent / 100.0;
        double totalAmount = purchaseAmount - discountAmount;

        purchaseAmountText.setText(getString(R.string.format_amount, moneyFormat.format(purchaseAmount)));
        discountPercentText.setText(getString(R.string.format_percent, discountPercent));
        discountAmountText.setText(getString(R.string.format_amount, moneyFormat.format(discountAmount)));
        totalAmountText.setText(getString(R.string.format_amount, moneyFormat.format(totalAmount)));

        hideKeyboard();
    }

    private int getDiscountPercent(double amount) {
        if (amount > 1000) {
            return 5;
        } else if (amount > 500) {
            return 3;
        } else {
            return 0;
        }
    }

    private void showToast(int messageId) {
        Toast.makeText(this, messageId, Toast.LENGTH_SHORT).show();
    }

    private void hideKeyboard() {
        InputMethodManager imm = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
        View view = getCurrentFocus();
        if (view != null && imm != null) {
            imm.hideSoftInputFromWindow(view.getWindowToken(), 0);
            view.clearFocus();
        }
    }
}