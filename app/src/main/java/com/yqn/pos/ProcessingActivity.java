package com.yqn.pos;

import android.content.Intent;
import android.graphics.*;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import java.util.Locale;

public class ProcessingActivity extends AppCompatActivity {

    private String method;
    private double amount;
    private final Handler handler = new Handler();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_processing);

        method = getIntent().getStringExtra("method");
        try { amount = Double.parseDouble(getIntent().getStringExtra("amount")); }
        catch (Exception e) { amount = 0; }

        ((TextView) findViewById(R.id.proc_amount))
                .setText(String.format(Locale.getDefault(), "%,.2f MAD", amount));

        if ("qr".equals(method)) {
            showQR();
            setText("Scan to Pay", "Ask the customer to scan this QR code with their banking app");
        } else {
            showCard();
            setText("Ready for Card", "Tap, insert or swipe the customer's debit card");
        }

        int waitMs = "qr".equals(method) ? 5000 : 3000;

        handler.postDelayed(() -> {
            showSpinner();
            setText("Processing Payment", "Please wait…");
            handler.postDelayed(this::processPayment, 2000);
        }, waitMs);
    }

    private void processPayment() {
        Transaction tx = TransactionStore.get(this)
                .pay(this, amount,
                        "card".equals(method)
                                ? Transaction.Method.card
                                : Transaction.Method.qr);

        Intent i = new Intent(this, ReceiptActivity.class);
        i.putExtra("tx_id", tx.id);
        i.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
        startActivity(i);
        finish();
    }

    // ── QR drawing  ──────────────────────────────────────────────────────────

    private void showQR() {
        ImageView qr = findViewById(R.id.qr_image);
        qr.setVisibility(View.VISIBLE);
        qr.setImageBitmap(generateQR(200));
    }

    private Bitmap generateQR(int px) {
        Bitmap bmp = Bitmap.createBitmap(px, px, Bitmap.Config.ARGB_8888);
        int SIZE = 21, cell = px / SIZE;
        int dark = Color.parseColor("#0F2040"), light = Color.WHITE;
        long seed = (long)(amount * 31) + System.currentTimeMillis() % 1000;

        for (int r = 0; r < SIZE; r++) {
            for (int c = 0; c < SIZE; c++) {
                boolean on;
                if (isFinderZone(r, c, SIZE)) {
                    on = finderBit(r, c, SIZE);
                } else {
                    on = ((seed * 1103515245L + (long)(r * SIZE + c) * 12345) & 0x7fffffffL) % 2 == 1;
                }
                int color = on ? dark : light;
                for (int dy = 0; dy < cell; dy++)
                    for (int dx = 0; dx < cell; dx++)
                        if (r*cell+dy < px && c*cell+dx < px)
                            bmp.setPixel(c*cell+dx, r*cell+dy, color);
            }
        }
        return bmp;
    }

    private boolean isFinderZone(int r, int c, int S) {
        return (r < 7 && c < 7) || (r < 7 && c >= S-7) || (r >= S-7 && c < 7);
    }
    private boolean finderBit(int r, int c, int S) {
        if (r < 7 && c < 7)       return squareBit(r, c);
        if (r < 7)                 return squareBit(r, c-(S-7));
        return squareBit(r-(S-7), c);
    }
    private boolean squareBit(int r, int c) {
        return r==0||r==6||c==0||c==6||(r>=2&&r<=4&&c>=2&&c<=4);
    }

    // ── helpers ───────────────────────────────────────────────────────────────

    private void showCard()    { findViewById(R.id.card_icon).setVisibility(View.VISIBLE); }
    private void showSpinner() {
        findViewById(R.id.qr_image).setVisibility(View.GONE);
        findViewById(R.id.card_icon).setVisibility(View.GONE);
        findViewById(R.id.spinner).setVisibility(View.VISIBLE);
    }
    private void setText(String title, String desc) {
        ((TextView) findViewById(R.id.proc_title)).setText(title);
        ((TextView) findViewById(R.id.proc_desc)).setText(desc);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        handler.removeCallbacksAndMessages(null);
    }
}