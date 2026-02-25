package com.yqn.pos;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.*;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import java.text.SimpleDateFormat;
import java.util.*;

public class TransactionsActivity extends AppCompatActivity {

    private TransactionStore store;
    private String period = "today";
    private final int[] tabIds = {R.id.tab_today, R.id.tab_week, R.id.tab_month, R.id.tab_all};
    private final String[] periods = {"today", "week", "month", "all"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_transactions);
        store = TransactionStore.get(this);

        findViewById(R.id.back_btn).setOnClickListener(v -> finish());

        for (int i = 0; i < tabIds.length; i++) {
            final String p = periods[i];
            findViewById(tabIds[i]).setOnClickListener(v -> {
                period = p;
                refreshTabs();
                loadList();
            });
        }

        refreshTabs();
        loadList();
    }

    private void refreshTabs() {
        for (int i = 0; i < tabIds.length; i++) {
            Button b = findViewById(tabIds[i]);
            boolean active = periods[i].equals(period);
            b.setBackgroundTintList(android.content.res.ColorStateList.valueOf(
                    active ? Color.parseColor("#2563EB") : Color.parseColor("#F8F9FA")));
            b.setTextColor(active ? Color.WHITE : Color.parseColor("#6B7280"));
        }
    }

    private void loadList() {
        List<Transaction> all = store.getAll();
        long now = System.currentTimeMillis();
        long DAY = 86400000L;
        List<Transaction> filtered = new ArrayList<>();

        for (Transaction t : all) {
            boolean include = switch (period) {
                case "today" -> t.timestamp >= store.todayStart();
                case "week"  -> t.timestamp >= now - 7 * DAY;
                case "month" -> t.timestamp >= now - 30 * DAY;
                default      -> true;
            };
            if (include) filtered.add(t);
        }

        TransactionStore.Stats s = store.compute(filtered);
        ((TextView) findViewById(R.id.s_total)).setText(MainActivity.fmt(s.total));
        ((TextView) findViewById(R.id.s_count)).setText(String.valueOf(s.count));
        ((TextView) findViewById(R.id.s_success)).setText(String.valueOf(s.successCount));
        ((TextView) findViewById(R.id.s_failed)).setText(String.valueOf(s.failedCount));

        LinearLayout list = findViewById(R.id.tx_list);
        list.removeAllViews();

        if (filtered.isEmpty()) {
            TextView empty = new TextView(this);
            empty.setText("No transactions for this period");
            empty.setTextColor(Color.parseColor("#9CA3AF"));
            empty.setGravity(android.view.Gravity.CENTER);
            empty.setPadding(0, 80, 0, 0);
            list.addView(empty);
            return;
        }

        // group by date
        LinkedHashMap<String, List<Transaction>> groups = new LinkedHashMap<>();
        SimpleDateFormat dateFmt = new SimpleDateFormat("dd MMM yyyy", Locale.getDefault());
        for (Transaction t : filtered) {
            String d = dateFmt.format(new Date(t.timestamp));
            groups.computeIfAbsent(d, k -> new ArrayList<>()).add(t);
        }

        SimpleDateFormat timeFmt = new SimpleDateFormat("HH:mm", Locale.getDefault());

        for (Map.Entry<String, List<Transaction>> entry : groups.entrySet()) {
            // date label
            TextView dateLabel = new TextView(this);
            dateLabel.setText(entry.getKey());
            dateLabel.setTextColor(Color.parseColor("#9CA3AF"));
            dateLabel.setTextSize(11);
            dateLabel.setAllCaps(true);
            dateLabel.setLetterSpacing(0.05f);
            dateLabel.setPadding(0, 16, 0, 8);
            list.addView(dateLabel);

            // card
            LinearLayout card = new LinearLayout(this);
            card.setOrientation(LinearLayout.VERTICAL);
            card.setBackgroundColor(Color.WHITE);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT);
            lp.bottomMargin = 16;
            card.setLayoutParams(lp);

            for (Transaction tx : entry.getValue()) {
                View row = LayoutInflater.from(this).inflate(R.layout.item_transaction, card, false);
                boolean ok = tx.status == Transaction.Status.success;

                ((TextView) row.findViewById(R.id.tx_icon)).setText(
                        tx.method == Transaction.Method.card ? "💳" : "📱");
                row.findViewById(R.id.tx_icon).setBackgroundColor(
                        ok ? Color.parseColor("#F0FDF4") : Color.parseColor("#FEF2F2"));
                ((TextView) row.findViewById(R.id.tx_method)).setText(
                        tx.method == Transaction.Method.card ? "Card Payment" : "QR Payment");
                ((TextView) row.findViewById(R.id.tx_time)).setText(
                        timeFmt.format(new Date(tx.timestamp)));
                ((TextView) row.findViewById(R.id.tx_amount)).setText(
                        MainActivity.fmt(tx.amount) + " MAD");
                ((TextView) row.findViewById(R.id.tx_amount)).setTextColor(
                        ok ? Color.parseColor("#111827") : Color.parseColor("#DC2626"));
                ((TextView) row.findViewById(R.id.tx_status)).setText(ok ? "Completed" : "Failed");
                ((TextView) row.findViewById(R.id.tx_status)).setTextColor(
                        ok ? Color.parseColor("#16A34A") : Color.parseColor("#DC2626"));

                row.setOnClickListener(v -> {
                    Intent i = new Intent(this, ReceiptActivity.class);
                    i.putExtra("tx_id", tx.id);
                    startActivity(i);
                });
                card.addView(row);
            }
            list.addView(card);
        }
    }
}
