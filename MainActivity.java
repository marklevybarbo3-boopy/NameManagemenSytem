
package com.example.namemanagementsystem;

import android.app.Activity;
import android.app.AlertDialog;
import android.os.Bundle;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.view.Gravity;
import android.widget.*;
import android.text.Editable;
import android.text.TextWatcher;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.Locale;
import org.json.JSONArray;
import org.json.JSONObject;

public class MainActivity extends Activity {

    EditText nameInput, searchInput;
    LinearLayout listLayout;
    ArrayList<String> names = new ArrayList<>();
    ArrayList<String> dates = new ArrayList<>();

    SharedPreferences prefs;

    int green = Color.rgb(23, 107, 82);

    int selectedIndex = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        prefs = getSharedPreferences("NameData", MODE_PRIVATE);
        loadData();
        createScreen();
        showNames("");
    }

    TextView text(String value, int size) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextSize(size);
        t.setTextColor(Color.BLACK);
        return t;
    }

    Button button(String value) {
        Button b = new Button(this);
        b.setText(value);
        return b;
    }

    void createScreen() {

        ScrollView scroll = new ScrollView(this);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(20, 45, 20, 20);
        root.setBackgroundColor(Color.rgb(245,245,245));

        scroll.addView(root);

        TextView title = text("NAME MANAGEMENT SYSTEM", 23);
        title.setTextColor(green);
        title.setGravity(Gravity.CENTER);
        title.setPadding(0,20,0,25);
        root.addView(title);

        nameInput = new EditText(this);
        nameInput.setHint("Enter person's name");
        nameInput.setTextColor(Color.BLACK);
        nameInput.setHintTextColor(Color.GRAY);
        root.addView(nameInput);

        Button add = button("ADD NAME");
        root.addView(add);

        searchInput = new EditText(this);
        searchInput.setHint("Search name...");
        root.addView(searchInput);

        LinearLayout sortRow = new LinearLayout(this);

        Button az = button("Sort A-Z");
        Button za = button("Sort Z-A");

        sortRow.addView(az, new LinearLayout.LayoutParams(
            0, -2, 1
        ));

        sortRow.addView(za, new LinearLayout.LayoutParams(
            0, -2, 1
        ));

        root.addView(sortRow);

        Button delete = button("DELETE SELECTED");
        Button clear = button("CLEAR ALL");

        root.addView(delete);
        root.addView(clear);

        TextView heading = text("NAME RECORDS", 18);
        heading.setPadding(0,20,0,10);
        root.addView(heading);

        listLayout = new LinearLayout(this);
        listLayout.setOrientation(LinearLayout.VERTICAL);
        root.addView(listLayout);

        setContentView(scroll);

        add.setOnClickListener(v -> {
            String name = nameInput.getText().toString().trim();

            if (name.isEmpty()) {
                Toast.makeText(this,
                    "Please enter a name!",
                    Toast.LENGTH_SHORT).show();
                return;
            }

            names.add(name);

            String date = new SimpleDateFormat(
                "MM/dd/yyyy", Locale.getDefault()
            ).format(new Date());

            dates.add(date);

            nameInput.setText("");
            saveData();
            showNames(searchInput.getText().toString());
        });

        searchInput.addTextChangedListener(new TextWatcher() {
            public void beforeTextChanged(
                CharSequence s, int start, int count, int after) {}

            public void onTextChanged(
                CharSequence s, int start, int before, int count) {
                showNames(s.toString());
            }

            public void afterTextChanged(Editable e) {}
        });

        az.setOnClickListener(v -> {
            sortNames(false);
        });

        za.setOnClickListener(v -> {
            sortNames(true);
        });

        delete.setOnClickListener(v -> {
            if (selectedIndex < 0 || selectedIndex >= names.size()) {
                Toast.makeText(this,
                    "Select a name first!",
                    Toast.LENGTH_SHORT).show();
                return;
            }

            names.remove(selectedIndex);
            dates.remove(selectedIndex);
            selectedIndex = -1;

            saveData();
            showNames(searchInput.getText().toString());
        });

        clear.setOnClickListener(v -> {
            new AlertDialog.Builder(this)
                .setTitle("Clear All")
                .setMessage("Delete all names?")
                .setPositiveButton("Yes", (d,w) -> {
                    names.clear();
                    dates.clear();
                    selectedIndex = -1;
                    saveData();
                    showNames("");
                    searchInput.setText("");
                })
                .setNegativeButton("No", null)
                .show();
        });
    }

    // SORT BASED ON LAST NAME
    void sortNames(boolean reverse) {
        ArrayList<Integer> order = new ArrayList<>();

        for (int i = 0; i < names.size(); i++) {
            order.add(i);
        }

        Collections.sort(order, (a, b) -> {
            String[] nameA = names.get(a).trim().split("\\s+");
            String[] nameB = names.get(b).trim().split("\\s+");

            String lastA = nameA[nameA.length - 1];
            String lastB = nameB[nameB.length - 1];

            return lastA.compareToIgnoreCase(lastB);
        });

        if (reverse) {
            Collections.reverse(order);
        }

        ArrayList<String> newNames = new ArrayList<>();
        ArrayList<String> newDates = new ArrayList<>();

        for (int i : order) {
            newNames.add(names.get(i));
            newDates.add(dates.get(i));
        }

        names = newNames;
        dates = newDates;
        selectedIndex = -1;

        saveData();
        showNames(searchInput.getText().toString());
    }

    void showNames(String query) {
        listLayout.removeAllViews();
        selectedIndex = -1;

        for (int i = 0; i < names.size(); i++) {

            final int index = i;

            if (!names.get(i).toLowerCase(Locale.ROOT)
                .contains(query.toLowerCase(Locale.ROOT))) {
                continue;
            }

            LinearLayout card = new LinearLayout(this);
            card.setOrientation(LinearLayout.VERTICAL);
            card.setPadding(15,15,15,15);
            card.setBackgroundColor(Color.WHITE);

            TextView name = text(
                (i + 1) + ". " + names.get(i), 18
            );

            TextView date = text(
                "Date Added: " + dates.get(i), 13
            );

            card.addView(name);
            card.addView(date);

            card.setOnClickListener(v -> {
                selectedIndex = index;
                Toast.makeText(this,
                    "Selected: " + names.get(index),
                    Toast.LENGTH_SHORT).show();
            });

            LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(
                    -1, -2
                );

            params.setMargins(0,5,0,5);
            listLayout.addView(card, params);
        }

        if (listLayout.getChildCount() == 0) {
            listLayout.addView(text("No names found.", 15));
        }
    }

    void saveData() {
        try {
            JSONArray array = new JSONArray();

            for (int i = 0; i < names.size(); i++) {
                JSONObject obj = new JSONObject();
                obj.put("name", names.get(i));
                obj.put("date", dates.get(i));
                array.put(obj);
            }

            prefs.edit().putString("records",
                array.toString()).apply();

        } catch (Exception e) {
            Toast.makeText(this,
                "Save error!", Toast.LENGTH_SHORT).show();
        }
    }

    void loadData() {
        try {
            String data = prefs.getString("records", "[]");
            JSONArray array = new JSONArray(data);

            for (int i = 0; i < array.length(); i++) {
                JSONObject obj = array.getJSONObject(i);
                names.add(obj.getString("name"));
                dates.add(obj.getString("date"));
            }

        } catch (Exception e) {
            names.clear();
            dates.clear();
        }
    }
}
