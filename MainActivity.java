package com.example.fairnessanalyzer;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import java.security.MessageDigest;
import java.util.Locale;

public class MainActivity extends Activity {
    DB db;
    LinearLayout root, content;
    EditText roundId, multiplier, serverSeed, clientSeed, hash;
    TextView status, stats, records;
    int bg = Color.rgb(8, 10, 29), purple = Color.rgb(154, 91, 255), cyan = Color.rgb(55, 220, 255);

    class DB extends SQLiteOpenHelper {
        DB() { super(MainActivity.this, "fairness_records.db", null, 1); }
        public void onCreate(SQLiteDatabase d) {
            d.execSQL("CREATE TABLE rounds(id INTEGER PRIMARY KEY AUTOINCREMENT, round_id TEXT, multiplier REAL, server_seed TEXT, client_seed TEXT, supplied_hash TEXT, created_at DATETIME DEFAULT CURRENT_TIMESTAMP)");
        }
        public void onUpgrade(SQLiteDatabase d, int a, int b) {}
    }

    TextView text(String s, int size, int color, boolean bold) {
        TextView t = new TextView(this); t.setText(s); t.setTextSize(size); t.setTextColor(color);
        t.setGravity(Gravity.CENTER_VERTICAL); t.setPadding(8, 9, 8, 9);
        if (bold) t.setTypeface(null, 1);
        return t;
    }
    EditText field(String hint) {
        EditText e = new EditText(this); e.setSingleLine(true); e.setHint(hint);
        e.setHintTextColor(Color.GRAY); e.setTextColor(Color.WHITE); e.setTextSize(14);
        e.setPadding(14, 8, 14, 8); e.setBackgroundColor(Color.rgb(26, 28, 55));
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2); p.setMargins(0, 5, 0, 5);
        content.addView(e, p); return e;
    }
    Button button(String label, Runnable action) {
        Button b = new Button(this); b.setText(label); b.setTextColor(Color.WHITE);
        b.setBackgroundTintList(android.content.res.ColorStateList.valueOf(Color.rgb(75, 42, 145)));
        b.setOnClickListener(v -> action.run());
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2); p.setMargins(0, 6, 0, 6);
        content.addView(b, p); return b;
    }
    void section(String title) { content.addView(text(title, 17, cyan, true)); }
    String val(EditText e) { return e.getText().toString().trim(); }

    @Override public void onCreate(Bundle b) {
        super.onCreate(b); db = new DB();
        getWindow().setStatusBarColor(bg); getWindow().setNavigationBarColor(bg);
        root = new LinearLayout(this); root.setOrientation(1); root.setBackgroundColor(bg);
        ScrollView scroll = new ScrollView(this);
        content = new LinearLayout(this); content.setOrientation(1); content.setPadding(18, 18, 18, 22);
        scroll.addView(content); root.addView(scroll); setContentView(root);

        content.addView(text("✦ FAIRNESS DATA ANALYZER ✦", 23, Color.WHITE, true));
        content.addView(text("ROUND RECORDS • SHA-512 TOOL • STATISTICS", 11, cyan, true));
        content.addView(text("Completed-round research tool. No live game connection or next-round prediction.", 12, Color.LTGRAY, false));

        section("ADD COMPLETED ROUND");
        roundId = field("Round ID");
        multiplier = field("Final multiplier (e.g. 3.77)");
        serverSeed = field("Server seed (optional)");
        clientSeed = field("Client seed(s), as published (optional)");
        hash = field("Published SHA-512 hash (optional)");
        button("SAVE ROUND", () -> saveRound());
        status = text("", 12, Color.GREEN, false); content.addView(status);

        section("SHA-512 TEXT CHECK");
        EditText hashInput = field("Text to hash (exact input string)");
        TextView hashOutput = text("Computed SHA-512 will appear here.", 11, Color.LTGRAY, false);
        content.addView(hashOutput);
        button("COMPUTE SHA-512", () -> {
            try { hashOutput.setText(sha512(hashInput.getText().toString())); }
            catch(Exception ex) { hashOutput.setText("Unable to compute hash."); }
        });
        content.addView(text("Note: this computes SHA-512 of the exact text entered. It does not assume the game's undisclosed seed-combination or crash formula.", 11, Color.LTGRAY, false));

        section("HISTORICAL STATISTICS");
        stats = text("", 14, Color.WHITE, false); content.addView(stats);
        button("REFRESH STATISTICS", () -> refresh());
        section("SAVED ROUND RECORDS");
        records = text("", 12, Color.WHITE, false); content.addView(records);
        button("EXPORT CSV", () -> exportCsv());
        refresh();
    }

    String sha512(String s) throws Exception {
        byte[] bytes = MessageDigest.getInstance("SHA-512").digest(s.getBytes("UTF-8"));
        StringBuilder out = new StringBuilder();
        for (byte x : bytes) out.append(String.format(Locale.US, "%02x", x));
        return out.toString();
    }

    void saveRound() {
        String id = val(roundId), m = val(multiplier);
        if (id.isEmpty() || m.isEmpty()) { status.setText("Round ID and multiplier are required."); return; }
        try {
            double v = Double.parseDouble(m);
            if (v < 1.0) { status.setText("Multiplier must be at least 1.00."); return; }
            android.content.ContentValues cv = new android.content.ContentValues();
            cv.put("round_id", id); cv.put("multiplier", v);
            cv.put("server_seed", val(serverSeed)); cv.put("client_seed", val(clientSeed)); cv.put("supplied_hash", val(hash));
            long result = db.getWritableDatabase().insert("rounds", null, cv);
            status.setText(result > 0 ? "Saved locally on this device." : "Could not save record.");
            roundId.setText(""); multiplier.setText(""); serverSeed.setText(""); clientSeed.setText(""); hash.setText("");
            refresh();
        } catch(Exception ex) { status.setText("Please enter a valid multiplier."); }
    }

    void refresh() {
        Cursor c = db.getReadableDatabase().rawQuery("SELECT COUNT(*), AVG(multiplier), MIN(multiplier), MAX(multiplier) FROM rounds", null);
        if (c.moveToFirst()) {
            stats.setText(String.format(Locale.US, "Total rounds: %d\\nAverage: %.3fx\\nMinimum: %.2fx\\nMaximum: %.2fx",
                c.getInt(0), c.isNull(1) ? 0 : c.getDouble(1), c.isNull(2) ? 0 : c.getDouble(2), c.isNull(3) ? 0 : c.getDouble(3)));
        } c.close();
        Cursor r = db.getReadableDatabase().rawQuery("SELECT round_id, multiplier, created_at FROM rounds ORDER BY id DESC LIMIT 30", null);
        StringBuilder s = new StringBuilder();
        while (r.moveToNext()) s.append(r.getString(0)).append("  •  ")
            .append(String.format(Locale.US, "%.2fx", r.getDouble(1))).append("  •  ").append(r.getString(2)).append("\\n");
        r.close(); records.setText(s.length() == 0 ? "No records saved yet." : s.toString());
    }

    void exportCsv() {
        Cursor c = db.getReadableDatabase().rawQuery("SELECT round_id,multiplier,server_seed,client_seed,supplied_hash,created_at FROM rounds ORDER BY id", null);
        StringBuilder csv = new StringBuilder("round_id,multiplier,server_seed,client_seed,supplied_hash,created_at\\n");
        while(c.moveToNext()) {
            for(int i=0;i<6;i++) {
                if(i>0) csv.append(",");
                String x = c.getString(i); if(x==null) x="";
                csv.append("\"").append(x.replace("\"","\"\"")).append("\"");
            } csv.append("\\n");
        } c.close();
        android.content.Intent intent = new android.content.Intent(android.content.Intent.ACTION_SEND);
        intent.setType("text/csv"); intent.putExtra(android.content.Intent.EXTRA_TEXT, csv.toString());
        startActivity(android.content.Intent.createChooser(intent, "Share CSV export"));
    }
}
