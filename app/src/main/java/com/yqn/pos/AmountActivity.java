package com.yqn.pos;

import android.content.Intent;
import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import java.util.Locale;

public class AmountActivity extends AppCompatActivity {

    private String amount = "0";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_amount);

        findViewById(R.id.back_btn).setOnClickListener(v -> finish());

        int[] keyIds = {
                R.id.key_1, R.id.key_2, R.id.key_3,
                R.id.key_4, R.id.key_5, R.id.key_6,
                R.id.key_7, R.id.key_8, R.id.key_9,
                R.id.key_dot, R.id.key_0, R.id.key_del
        };
        String[] keys = {"1","2","3","4","5","6","7","8","9",".","0","⌫"};

        for (int i = 0; i < keyIds.length; i++) {
            final String key = keys[i];
            findViewById(keyIds[i]).setOnClickListener(v -> onKey(key));
        }

        findViewById(R.id.continue_btn).setOnClickListener(v -> {
            Intent intent = new Intent(this, PaymentMethodActivity.class);
            intent.putExtra("amount", amount);
            startActivity(intent);
        });

        refresh();
    }

    private void onKey(String key) {
        if (key.equals("⌫")) {
            amount = amount.length() <= 1 ? "0" : amount.substring(0, amount.length() - 1);
        } else if (key.equals(".")) {
            if (!amount.contains(".")) amount += ".";
        } else {
            if (amount.equals("0")) {
                amount = key;
            } else {
                String[] parts = amount.split("\\.");
                if (parts.length == 2 && parts[1].length() >= 2) return;
                if (amount.replace(".", "").length() >= 8) return;
                amount += key;
            }
        }
        refresh();
    }

    private void refresh() {
        double n = 0;
        try { n = Double.parseDouble(amount); } catch (Exception ignored) {}
        boolean valid = n >= 1;

        // format display with comma separators
        String[] parts = amount.split("\\.");
        String intFormatted = parts[0].replaceAll("\\B(?=(\\d{3})+(?!\\d))", ",");
        String display = parts.length == 2 ? intFormatted + "." + parts[1] : intFormatted;

        ((TextView) findViewById(R.id.amount_display)).setText(display);
        ((TextView) findViewById(R.id.amount_display))
                .setTextColor(getColor(!valid && !amount.equals("0")
                        ? R.color.error : R.color.text));
        ((TextView) findViewById(R.id.min_label))
                .setText(!valid && !amount.equals("0") ? "Minimum 1.00 MAD" : "");
        findViewById(R.id.continue_btn).setEnabled(valid);
    }
}