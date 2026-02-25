package com.yqn.pos;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import java.util.Locale;

public class PaymentMethodActivity extends AppCompatActivity {

    private String amount;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_payment_method);

        amount = getIntent().getStringExtra("amount");
        double n = 0;
        try { n = Double.parseDouble(amount); } catch (Exception ignored) {}
        ((TextView) findViewById(R.id.amount_label))
                .setText(String.format(Locale.getDefault(), "%,.2f MAD", n));

        findViewById(R.id.back_btn).setOnClickListener(v -> finish());
        findViewById(R.id.cancel_btn).setOnClickListener(v -> finish());

        findViewById(R.id.btn_card).setOnClickListener(v -> launch("card"));
        findViewById(R.id.btn_qr).setOnClickListener(v -> launch("qr"));
    }

    private void launch(String method) {
        Intent i = new Intent(this, ProcessingActivity.class);
        i.putExtra("amount", amount);
        i.putExtra("method", method);
        startActivity(i);
    }
}