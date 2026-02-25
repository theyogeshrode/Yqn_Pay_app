package com.yqn.pos;

import android.content.Context;
import android.content.SharedPreferences;
import org.json.JSONArray;
import org.json.JSONObject;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class TransactionStore {

    private static final String PREFS    = "yqnpay";
    private static final String KEY      = "transactions";
    private static TransactionStore instance;
    private final List<Transaction> list = new ArrayList<>();
    private final Random rng             = new Random();

    private static final Transaction.FailureReason[] REASONS =
            Transaction.FailureReason.values();

    // singleton
    public static TransactionStore get(Context ctx) {
        if (instance == null) {
            instance = new TransactionStore();
            instance.load(ctx);
        }
        return instance;
    }

    // ── public API ────────────────────────────────────────────────────────────

    public List<Transaction> getAll() { return list; }

    public Transaction pay(Context ctx, double amount, Transaction.Method method) {
        boolean ok = rng.nextDouble() > 0.2;   // 80% success

        String cardLast4 = method == Transaction.Method.card
                ? String.format("%04d", rng.nextInt(10000)) : null;

        Transaction.FailureReason reason = ok ? null
                : REASONS[rng.nextInt(REASONS.length)];

        Transaction tx = new Transaction(amount, method,
                ok ? Transaction.Status.success : Transaction.Status.failed,
                cardLast4, reason);

        list.add(0, tx);
        save(ctx);
        return tx;
    }

    public Transaction findById(String id) {
        for (Transaction t : list) if (t.id.equals(id)) return t;
        return null;
    }

    // ── stats ─────────────────────────────────────────────────────────────────

    public static class Stats {
        public double total;
        public int count, successCount, failedCount;
        public double avgAmount;
    }

    public Stats compute(List<Transaction> txs) {
        Stats s = new Stats();
        s.count = txs.size();
        for (Transaction t : txs) {
            if (t.status == Transaction.Status.success) {
                s.total += t.amount;
                s.successCount++;
            } else {
                s.failedCount++;
            }
        }
        s.avgAmount = s.successCount > 0 ? s.total / s.successCount : 0;
        return s;
    }

    public Stats todayStats() {
        long sod = todayStart();
        List<Transaction> today = new ArrayList<>();
        for (Transaction t : list) if (t.timestamp >= sod) today.add(t);
        return compute(today);
    }

    public long todayStart() {
        java.util.Calendar c = java.util.Calendar.getInstance();
        c.set(java.util.Calendar.HOUR_OF_DAY, 0);
        c.set(java.util.Calendar.MINUTE, 0);
        c.set(java.util.Calendar.SECOND, 0);
        c.set(java.util.Calendar.MILLISECOND, 0);
        return c.getTimeInMillis();
    }

    // ── persistence (SharedPreferences + JSON) ────────────────────────────────

    private void save(Context ctx) {
        try {
            JSONArray arr = new JSONArray();
            for (Transaction t : list) {
                JSONObject o = new JSONObject();
                o.put("id",        t.id);
                o.put("amount",    t.amount);
                o.put("method",    t.method.name());
                o.put("status",    t.status.name());
                o.put("timestamp", t.timestamp);
                o.put("reference", t.reference);
                if (t.cardLast4    != null) o.put("cardLast4",     t.cardLast4);
                if (t.failureReason != null) o.put("failureReason", t.failureReason.name());
                arr.put(o);
            }
            prefs(ctx).edit().putString(KEY, arr.toString()).apply();
        } catch (Exception e) { e.printStackTrace(); }
    }

    private void load(Context ctx) {
        try {
            String raw = prefs(ctx).getString(KEY, "[]");
            JSONArray arr = new JSONArray(raw);
            for (int i = 0; i < arr.length(); i++) {
                JSONObject o = arr.getJSONObject(i);
                Transaction.FailureReason fr = o.has("failureReason")
                        ? Transaction.FailureReason.valueOf(o.getString("failureReason")) : null;
                Transaction t = new Transaction(
                        o.getDouble("amount"),
                        Transaction.Method.valueOf(o.getString("method")),
                        Transaction.Status.valueOf(o.getString("status")),
                        o.optString("cardLast4", null),
                        fr);
                t.id        = o.getString("id");
                t.timestamp = o.getLong("timestamp");
                t.reference = o.getString("reference");
                list.add(t);
            }
        } catch (Exception e) { e.printStackTrace(); }
    }

    private SharedPreferences prefs(Context ctx) {
        return ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }
}