package com.yqn.pos;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import java.text.SimpleDateFormat;
import java.util.*;

public class MainActivity extends AppCompatActivity {

    private TransactionStore store;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        store = TransactionStore.get(this);

        findViewById(R.id.btn_new_payment).setOnClickListener(v ->
                startActivity(new Intent(this, AmountActivity.class)));

        findViewById(R.id.btn_history).setOnClickListener(v ->
                startActivity(new Intent(this, TransactionsActivity.class)));

        findViewById(R.id.see_all).setOnClickListener(v ->
                startActivity(new Intent(this, TransactionsActivity.class)));
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshDashboard();
    }

    private void refreshDashboard() {
        TransactionStore.Stats stats = store.todayStats();
        ((TextView) findViewById(R.id.stats_total)).setText(fmt(stats.total) + " MAD");
        ((TextView) findViewById(R.id.stats_count)).setText(String.valueOf(stats.count));
        ((TextView) findViewById(R.id.stats_avg)).setText(fmt(stats.avgAmount));

        List<Transaction> recent = store.getAll().subList(0,
                Math.min(3, store.getAll().size()));

        LinearLayout list  = findViewById(R.id.recent_list);
        LinearLayout empty = findViewById(R.id.empty_state);
        TextView seeAll    = findViewById(R.id.see_all);

        list.removeAllViews();

        if (recent.isEmpty()) {
            list.setVisibility(View.GONE);
            empty.setVisibility(View.VISIBLE);
            seeAll.setVisibility(View.GONE);
        } else {
            list.setVisibility(View.VISIBLE);
            empty.setVisibility(View.GONE);
            seeAll.setVisibility(View.VISIBLE);
            for (Transaction tx : recent) list.addView(buildTxRow(tx));
        }
    }

    private View buildTxRow(Transaction tx) {
        View row = LayoutInflater.from(this).inflate(R.layout.item_transaction, null);
        boolean ok = tx.status == Transaction.Status.success;

        TextView icon   = row.findViewById(R.id.tx_icon);
        TextView method = row.findViewById(R.id.tx_method);
        TextView time   = row.findViewById(R.id.tx_time);
        TextView amount = row.findViewById(R.id.tx_amount);
        TextView status = row.findViewById(R.id.tx_status);

        icon.setText(tx.method == Transaction.Method.card ? "💳" : "📱");
        icon.setBackgroundColor(ok
                ? Color.parseColor("#F0FDF4") : Color.parseColor("#FEF2F2"));

        method.setText(tx.method == Transaction.Method.card ? "Card Payment" : "QR Payment");
        time.setText(new SimpleDateFormat("HH:mm", Locale.getDefault())
                .format(new Date(tx.timestamp)));
        amount.setText(fmt(tx.amount) + " MAD");
        amount.setTextColor(ok ? Color.parseColor("#111827") : Color.parseColor("#DC2626"));
        status.setText(ok ? "Completed" : "Failed");
        status.setTextColor(ok ? Color.parseColor("#16A34A") : Color.parseColor("#DC2626"));

        row.setOnClickListener(v -> {
            Intent i = new Intent(this, ReceiptActivity.class);
            i.putExtra("tx_id", tx.id);
            startActivity(i);
        });
        return row;
    }

    public static String fmt(double n) {
        return String.format(Locale.getDefault(), "%,.2f", n);
    }
}