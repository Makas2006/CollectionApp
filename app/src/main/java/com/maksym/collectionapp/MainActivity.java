package com.maksym.collectionapp;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.view.ContextMenu;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.TextView;
import android.widget.Button;
import java.util.ArrayList;

public class MainActivity extends Activity implements View.OnClickListener {
    DBHelper db;
    TextView tvStamps, tvCoins, tvModels;
    Button addButton;
    ArrayList<Long> itemIds = new ArrayList<Long>();
    boolean sortByName;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        db = new DBHelper(this);
        tvStamps = (TextView) findViewById(R.id.tvStamps);
        tvCoins = (TextView) findViewById(R.id.tvCoins);
        tvModels = (TextView) findViewById(R.id.tvModels);

        addButton = (Button) findViewById(R.id.addButton);

        registerForContextMenu(tvStamps);
        registerForContextMenu(tvCoins);
        registerForContextMenu(tvModels);
        tvStamps.setOnClickListener(this);
        tvCoins.setOnClickListener(this);
        tvModels.setOnClickListener(this);
        addButton.setOnClickListener(this);
        sortByName = getPreferences(MODE_PRIVATE).getBoolean("sortByName", false);
    }

    @Override
    public void onClick(View v) {
        if (v.getId() == R.id.addButton) {
            startActivity(new Intent(this, EditActivity.class));
        } else {
            openContextMenu(v);
        }
    }

    @Override
    public void onCreateContextMenu(ContextMenu menu, View v,
                                    ContextMenu.ContextMenuInfo menuInfo) {
        super.onCreateContextMenu(menu, v, menuInfo);
        String category;
        if (v.getId() == R.id.tvStamps) category = "Марки";
        else if (v.getId() == R.id.tvCoins) category = "Монети";
        else category = "Моделі";
        menu.setHeaderTitle(category);

        itemIds.clear();
        Cursor cursor = db.getItems(category, sortByName);
        while (cursor.moveToNext()) {
            long id = cursor.getLong(cursor.getColumnIndexOrThrow("_id"));
            String name = cursor.getString(cursor.getColumnIndexOrThrow("name"));
            itemIds.add(id);
            menu.add(Menu.NONE, itemIds.size(), Menu.NONE, name);
        }
        cursor.close();
        if (itemIds.isEmpty()) menu.add("Немає предметів").setEnabled(false);
    }

    @Override
    public boolean onContextItemSelected(MenuItem item) {
        int position = item.getItemId() - 1;
        if (position >= 0 && position < itemIds.size()) {
            Intent intent = new Intent(this, ItemActivity.class);
            intent.putExtra("id", itemIds.get(position).longValue());
            startActivity(intent);
            return true;
        }
        return super.onContextItemSelected(item);
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.menuSort) {
            String[] variants = {"Спочатку нові", "За назвою"};
            AlertDialog.Builder dialog = new AlertDialog.Builder(this);
            dialog.setTitle("Сортування предметів");
            dialog.setSingleChoiceItems(variants, sortByName ? 1 : 0,
                    new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialog, int which) {
                            sortByName = which == 1;
                            getPreferences(MODE_PRIVATE).edit()
                                    .putBoolean("sortByName", sortByName).apply();
                            dialog.dismiss();
                        }
                    });
            dialog.setNegativeButton("Скасувати", null);
            dialog.show();
            return true;
        }
        if (item.getItemId() == R.id.menuAbout) {
            new AlertDialog.Builder(this).setTitle("Про застосунок")
                    .setMessage("Застосунок для колекціонування марок, монет і моделей.\n" +
                            "Черниш Максим, КНТ-514.")
                    .setPositiveButton("OK", null).show();
            return true;
        }
        if (item.getItemId() == R.id.menuExit) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    protected void onDestroy() {
        db.close();
        super.onDestroy();
    }
}
