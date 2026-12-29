package com.apkaja.jadwal;

import android.app.Activity;
import android.content.SharedPreferences;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/**
 * Jadwal Pelajaran - APK Aja (com.apkaja.jadwal)
 * Jadwal sekolah per hari (Senin-Sabtu): mapel, jam mulai-selesai, ruang. Long-press item untuk menghapus.
 * Data tersimpan lokal (SharedPreferences). Tanpa iklan, tanpa izin, offline.
 */
public class MainActivity extends Activity {

    private static final int BG = 0xFF0A1A2E;
    private static final int CARD = 0xFF12294A;
    private static final int ACCENT = 0xFF4FA8FF;
    private static final int GOLD = 0xFFFFD166;
    private static final int TEXT = 0xFFF2F7FD;
    private static final int MUTED = 0xFF93AECF;
    private static final int DARK = 0xFF06203C;

    private static final String[] DAYS = {"Senin", "Selasa", "Rabu", "Kamis", "Jumat", "Sabtu"};
    private static final String[] DAY_SHORT = {"Sen", "Sel", "Rab", "Kam", "Jum", "Sab"};

    private SharedPreferences prefs;
    private int day = 0; // 0=Senin .. 5=Sabtu
    private final TextView[] chips = new TextView[6];
    private EditText inSubject, inStart, inEnd, inRoom;
    private LinearLayout listBox;
    private TextView tvCount;

    private static class Item {
        int day; String subject, start, end, room;
    }

    private final List<Item> items = new ArrayList<Item>();

    private int dp(float v) {
        return Math.round(v * getResources().getDisplayMetrics().density);
    }

    private GradientDrawable round(int fill, int stroke, float r) {
        GradientDrawable g = new GradientDrawable();
        g.setShape(GradientDrawable.RECTANGLE);
        g.setColor(fill);
        g.setCornerRadius(dp(r));
        if (stroke != 0) g.setStroke(dp(1.2f), stroke);
        return g;
    }

    private TextView label(String s, int color, float size, boolean bold) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextColor(color);
        t.setTextSize(size);
        if (bold) t.setTypeface(Typeface.DEFAULT_BOLD);
        return t;
    }

    private EditText input(String hint, String value, int type, float weight) {
        EditText e = new EditText(this);
        e.setHint(hint);
        e.setText(value);
        e.setInputType(type);
        e.setTextColor(TEXT);
        e.setHintTextColor(0xFF6282A8);
        e.setTextSize(16);
        e.setGravity(Gravity.CENTER);
        e.setSingleLine(true);
        e.setBackground(round(0xFF0C2038, 0x554FA8FF, 12));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, dp(50), weight);
        lp.leftMargin = dp(3);
        lp.rightMargin = dp(3);
        e.setLayoutParams(lp);
        return e;
    }

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        prefs = getSharedPreferences("jadwal", MODE_PRIVATE);
        load();

        ScrollView sv = new ScrollView(this);
        sv.setBackgroundColor(BG);
        sv.setFillViewport(true);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(18), dp(28), dp(18), dp(24));
        sv.addView(root);

        root.addView(label("Jadwal Pelajaran", GOLD, 23, true));
        root.addView(label("Senin\u2013Sabtu \u2022 urut otomatis \u2022 long-press untuk hapus", MUTED, 12, false));

        // Pilih hari
        LinearLayout rowDay = new LinearLayout(this);
        rowDay.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams rdlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        rdlp.topMargin = dp(16);
        root.addView(rowDay, rdlp);
        for (int i = 0; i < 6; i++) {
            final int idx = i;
            chips[i] = label(DAY_SHORT[i], TEXT, 13, true);
            chips[i].setGravity(Gravity.CENTER);
            chips[i].setPadding(dp(1), dp(11), dp(1), dp(11));
            chips[i].setClickable(true);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1);
            lp.leftMargin = dp(2);
            lp.rightMargin = dp(2);
            rowDay.addView(chips[i], lp);
            chips[i].setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) { day = idx; paintChips(); render(); }
            });
        }

        // Form tambah
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackground(round(CARD, 0, 22));
        card.setPadding(dp(14), dp(16), dp(14), dp(18));
        LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        clp.topMargin = dp(12);
        root.addView(card, clp);

        TextView lSub = label("Mata pelajaran", MUTED, 12, false);
        card.addView(lSub);
        inSubject = input("Contoh: Matematika", "", InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES, 1f);
        LinearLayout rowSub = new LinearLayout(this);
        rowSub.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams rslp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        rslp.topMargin = dp(6);
        card.addView(rowSub, rslp);
        rowSub.addView(inSubject);

        TextView lTime = label("Jam mulai \u2013 selesai (format 24 jam HH:MM)", MUTED, 12, false);
        LinearLayout.LayoutParams ltlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        ltlp.topMargin = dp(12);
        card.addView(lTime, ltlp);
        LinearLayout rowTime = new LinearLayout(this);
        rowTime.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams rtlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        rtlp.topMargin = dp(6);
        card.addView(rowTime, rtlp);
        inStart = input("Mulai 07:30", "", InputType.TYPE_CLASS_TEXT, 1f);
        inEnd = input("Selesai 08:15", "", InputType.TYPE_CLASS_TEXT, 1f);
        rowTime.addView(inStart);
        rowTime.addView(inEnd);

        TextView lRoom = label("Ruang (opsional)", MUTED, 12, false);
        LinearLayout.LayoutParams lrlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lrlp.topMargin = dp(12);
        card.addView(lRoom, lrlp);
        inRoom = input("Contoh: R. 12", "", InputType.TYPE_CLASS_TEXT, 1f);
        LinearLayout rowRoom = new LinearLayout(this);
        rowRoom.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams rrlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        rrlp.topMargin = dp(6);
        card.addView(rowRoom, rrlp);
        rowRoom.addView(inRoom);

        TextView btn = label("Tambah Pelajaran", DARK, 17, true);
        btn.setGravity(Gravity.CENTER);
        btn.setBackground(round(ACCENT, 0, 16));
        LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(52));
        blp.topMargin = dp(16);
        card.addView(btn, blp);
        btn.setOnClickListener(new View.OnClickListener() { public void onClick(View v) { tambah(); } });

        // Daftar
        LinearLayout card2 = new LinearLayout(this);
        card2.setOrientation(LinearLayout.VERTICAL);
        card2.setBackground(round(CARD, 0, 22));
        card2.setPadding(dp(14), dp(14), dp(14), dp(14));
        LinearLayout.LayoutParams c2lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        c2lp.topMargin = dp(14);
        root.addView(card2, c2lp);
        tvCount = label("", GOLD, 14, true);
        card2.addView(tvCount);
        listBox = new LinearLayout(this);
        listBox.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams lblp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lblp.topMargin = dp(6);
        card2.addView(listBox, lblp);

        TextView footer = label("APK Aja \u2022 apkaja.com \u2022 v1.0.0", 0xFF5A789C, 11, false);
        footer.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams flp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        flp.topMargin = dp(18);
        root.addView(footer, flp);

        setContentView(sv);
        paintChips();
        render();
    }

    private void paintChips() {
        for (int i = 0; i < 6; i++) {
            boolean on = (i == day);
            chips[i].setBackground(round(on ? ACCENT : 0xFF0C2038, on ? 0 : 0x554FA8FF, 12));
            chips[i].setTextColor(on ? DARK : TEXT);
        }
    }

    private void load() {
        items.clear();
        try {
            JSONArray arr = new JSONArray(prefs.getString("items", "[]"));
            for (int i = 0; i < arr.length(); i++) {
                JSONObject o = arr.getJSONObject(i);
                Item it = new Item();
                it.day = o.optInt("day", 0);
                it.subject = o.optString("subject", "");
                it.start = o.optString("start", "07:00");
                it.end = o.optString("end", "08:00");
                it.room = o.optString("room", "");
                if (it.day >= 0 && it.day <= 5 && it.subject.length() > 0) items.add(it);
            }
        } catch (Exception e) {
            // data rusak diabaikan, mulai dari kosong
        }
    }

    private void save() {
        try {
            JSONArray arr = new JSONArray();
            for (Item it : items) {
                JSONObject o = new JSONObject();
                o.put("day", it.day);
                o.put("subject", it.subject);
                o.put("start", it.start);
                o.put("end", it.end);
                o.put("room", it.room);
                arr.put(o);
            }
            prefs.edit().putString("items", arr.toString()).apply();
        } catch (Exception e) {
            Toast.makeText(this, "Gagal menyimpan jadwal", Toast.LENGTH_SHORT).show();
        }
    }

    private static int minutes(String hhmm) {
        String[] p = hhmm.split(":");
        return Integer.parseInt(p[0]) * 60 + Integer.parseInt(p[1]);
    }

    private static String validTime(String s) {
        s = s.trim().replace('.', ':').replace(' ', ':');
        if (s.matches("\\d{4}")) s = s.substring(0, 2) + ":" + s.substring(2);
        if (s.matches("\\d:\\d{2}")) s = "0" + s;
        String[] p = s.split(":");
        if (p.length != 2 || p[0].length() > 2 || p[1].length() > 2) return null;
        try {
            int h = Integer.parseInt(p[0]);
            int m = Integer.parseInt(p[1]);
            if (h < 0 || h > 23 || m < 0 || m > 59) return null;
            return (h < 10 ? "0" + h : String.valueOf(h)) + ":" + (m < 10 ? "0" + m : String.valueOf(m));
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private void tambah() {
        String sub = inSubject.getText().toString().trim();
        if (sub.isEmpty()) {
            Toast.makeText(this, "Isi nama mata pelajaran dulu.", Toast.LENGTH_SHORT).show();
            return;
        }
        if (sub.length() > 40) sub = sub.substring(0, 40);
        String st = validTime(inStart.getText().toString());
        String en = validTime(inEnd.getText().toString());
        if (st == null || en == null) {
            Toast.makeText(this, "Format jam harus HH:MM, contoh 07:30. Jam 00-23, menit 00-59.", Toast.LENGTH_LONG).show();
            return;
        }
        if (minutes(en) <= minutes(st)) {
            Toast.makeText(this, "Jam selesai harus lebih lambat dari jam mulai.", Toast.LENGTH_LONG).show();
            return;
        }
        String room = inRoom.getText().toString().trim();
        if (room.length() > 20) room = room.substring(0, 20);
        boolean dup = false;
        for (Item it : items) {
            if (it.day == day && it.subject.equalsIgnoreCase(sub) && it.start.equals(st)) dup = true;
        }
        if (dup) {
            Toast.makeText(this, "Pelajaran ini sudah ada di " + DAYS[day] + " jam " + st + ".", Toast.LENGTH_LONG).show();
            return;
        }
        Item it = new Item();
        it.day = day;
        it.subject = sub;
        it.start = st;
        it.end = en;
        it.room = room;
        items.add(it);
        save();
        inSubject.setText("");
        inStart.setText("");
        inEnd.setText("");
        inRoom.setText("");
        render();
        Toast.makeText(this, sub + " ditambahkan ke " + DAYS[day] + ", " + st + "\u2013" + en, Toast.LENGTH_SHORT).show();
    }

    private void render() {
        listBox.removeAllViews();
        List<Item> today = new ArrayList<Item>();
        for (Item it : items) if (it.day == day) today.add(it);
        Collections.sort(today, new Comparator<Item>() {
            public int compare(Item a, Item b) { return a.start.compareTo(b.start); }
        });
        int totalMin = 0;
        for (Item it : today) totalMin += minutes(it.end) - minutes(it.start);
        tvCount.setText(DAYS[day] + " \u2022 " + today.size() + " pelajaran" + (today.isEmpty() ? "" : " \u2022 total " + (totalMin / 60) + " jam " + (totalMin % 60) + " menit"));
        if (today.isEmpty()) {
            TextView empty = label("Belum ada pelajaran untuk " + DAYS[day] + ". Tambahkan di formulir di atas.", MUTED, 13, false);
            LinearLayout.LayoutParams elp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            elp.topMargin = dp(8);
            listBox.addView(empty, elp);
            return;
        }
        for (int i = 0; i < today.size(); i++) {
            final Item it = today.get(i);
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setBackground(round(0xFF0C2038, 0x334FA8FF, 14));
            row.setPadding(dp(12), dp(10), dp(12), dp(10));
            row.setGravity(Gravity.CENTER_VERTICAL);
            LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            rlp.topMargin = dp(8);
            listBox.addView(row, rlp);

            LinearLayout colTime = new LinearLayout(this);
            colTime.setOrientation(LinearLayout.VERTICAL);
            LinearLayout.LayoutParams ctlp = new LinearLayout.LayoutParams(dp(62), ViewGroup.LayoutParams.WRAP_CONTENT);
            row.addView(colTime, ctlp);
            TextView t1 = label(it.start, ACCENT, 14, true);
            TextView t2 = label(it.end, MUTED, 12, false);
            colTime.addView(t1);
            colTime.addView(t2);

            LinearLayout colInfo = new LinearLayout(this);
            colInfo.setOrientation(LinearLayout.VERTICAL);
            LinearLayout.LayoutParams cilp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1);
            cilp.leftMargin = dp(6);
            row.addView(colInfo, cilp);
            colInfo.addView(label(it.subject, TEXT, 15, true));
            if (it.room.length() > 0) colInfo.addView(label(it.room, MUTED, 12, false));

            row.setOnLongClickListener(new View.OnLongClickListener() {
                public boolean onLongClick(View v) {
                    items.remove(it);
                    save();
                    render();
                    Toast.makeText(MainActivity.this, it.subject + " dihapus.", Toast.LENGTH_SHORT).show();
                    return true;
                }
            });
        }
        TextView hint = label("Tekan lama (long-press) pada baris pelajaran untuk menghapus.", MUTED, 11, false);
        LinearLayout.LayoutParams hlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        hlp.topMargin = dp(10);
        listBox.addView(hint, hlp);
    }
}