package com.yqn.pos;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import java.text.SimpleDateFormat;
import java.util.*;

public class ReceiptActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_receipt);

        String txId = getIntent().getStringExtra("tx_id");
        Transaction tx = TransactionStore.get(this).findById(txId);
        if (tx == null) { finish(); return; }

        boolean ok = tx.status == Transaction.Status.success;

        // status icon & title
        TextView icon = findViewById(R.id.status_icon);
        icon.setText(ok ? "✓" : "✕");
        icon.setBackgroundColor(ok
                ? Color.parseColor("#F0FDF4") : Color.parseColor("#FEF2F2"));
        icon.setTextColor(ok
                ? Color.parseColor("#16A34A") : Color.parseColor("#DC2626"));

        ((TextView) findViewById(R.id.status_title)).setText(
                ok ? "Payment Successful"
                        : tx.failureReason != null ? tx.failureReason.label : "Payment Failed");
        ((TextView) findViewById(R.id.status_desc)).setText(
                ok ? "The transaction has been processed"
                        : tx.failureReason != null ? tx.failureReason.description
                        : "The transaction could not be completed.");

        // error banner
        if (!ok && tx.failureReason != null) {
            LinearLayout banner = findViewById(R.id.error_banner);
            banner.setVisibility(View.VISIBLE);
            ((TextView) findViewById(R.id.error_title)).setText(tx.failureReason.label);
            ((TextView) findViewById(R.id.error_desc)).setText(tx.failureReason.description);
        }

        // receipt rows
        LinearLayout card = findViewById(R.id.receipt_card);
        addRow(card, "Amount",    MainActivity.fmt(tx.amount) + " MAD");
        addRow(card, "Method",    tx.method == Transaction.Method.card ? "Debit Card" : "QR Code");
        if (tx.cardLast4 != null) addRow(card, "Card", "**** " + tx.cardLast4);
        addRow(card, "Reference", tx.reference);
        addRow(card, "Date",      new SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
                .format(new Date(tx.timestamp)));
        addRow(card, "Time",      new SimpleDateFormat("HH:mm:ss", Locale.getDefault())
                .format(new Date(tx.timestamp)));

        // status badge
        TextView badge = new TextView(this);
        badge.setText(ok ? "Approved" : "Declined");
        badge.setTextColor(ok ? Color.parseColor("#16A34A") : Color.parseColor("#DC2626"));
        badge.setBackgroundColor(ok ? Color.parseColor("#F0FDF4") : Color.parseColor("#FEF2F2"));
        badge.setPadding(24, 8, 24, 8);
        badge.setTextSize(12);
        badge.setTypeface(null, android.graphics.Typeface.BOLD);
        LinearLayout statusRow = buildRow("Status");
        statusRow.addView(badge);
        card.addView(statusRow);

        // buttons
        if (!ok) {
            Button retry = findViewById(R.id.retry_btn);
            retry.setVisibility(View.VISIBLE);
            retry.setOnClickListener(v -> {
                Intent i = new Intent(this, PaymentMethodActivity.class);
                i.putExtra("amount", String.valueOf(tx.amount));
                i.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                startActivity(i);
                finish();
            });
        }
        findViewById(R.id.new_payment_btn).setOnClickListener(v -> {
            Intent i = new Intent(this, AmountActivity.class);
            i.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
            startActivity(i);
            finish();
        });
        findViewById(R.id.home_btn).setOnClickListener(v -> {
            Intent i = new Intent(this, MainActivity.class);
            i.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
            startActivity(i);
            finish();
        });
    }

    private void addRow(LinearLayout parent, String label, String value) {
        LinearLayout row = buildRow(label);
        TextView val = new TextView(this);
        val.setText(value);
        val.setTextColor(Color.parseColor("#111827"));
        val.setTextSize(14);
        val.setTypeface(null, android.graphics.Typeface.BOLD);
        row.addView(val);
        parent.addView(row);
        addDivider(parent);
    }

    private LinearLayout buildRow(String label) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        int pad = dpToPx(9);
        row.setPadding(0, pad, 0, pad);

        TextView lbl = new TextView(this);
        lbl.setText(label);
        lbl.setTextColor(Color.parseColor("#6B7280"));
        lbl.setTextSize(14);
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0,
                LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        lbl.setLayoutParams(p);
        row.addView(lbl);
        return row;
    }

    private void addDivider(LinearLayout parent) {
        View div = new View(this);
        div.setBackgroundColor(Color.parseColor("#E5E7EB"));
        div.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 1));
        parent.addView(div);
    }

    private int dpToPx(int dp) {
        return (int)(dp * getResources().getDisplayMetrics().density);
    }
}