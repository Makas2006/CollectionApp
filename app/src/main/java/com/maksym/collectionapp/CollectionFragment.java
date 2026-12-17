package com.maksym.collectionapp;

import android.app.Fragment;
import android.content.Context;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.database.Cursor;
import android.os.Bundle;
import android.view.ContextMenu;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Button;
import java.util.ArrayList;

public class CollectionFragment extends Fragment implements View.OnClickListener {
    DBHelper db;
    TextView tvStamps, tvCoins, tvModels;
    Button addButton;
    ArrayList<Long> itemIds = new ArrayList<Long>();
    boolean sortByName;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setHasOptionsMenu(true);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_collection, container, false);
    }

    @Override
    public void onViewCreated(View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        db = new DBHelper(getActivity());
        tvStamps = (TextView) view.findViewById(R.id.tvStamps);
        tvCoins = (TextView) view.findViewById(R.id.tvCoins);
        tvModels = (TextView) view.findViewById(R.id.tvModels);

        addButton = (Button) view.findViewById(R.id.addButton);

        registerForContextMenu(tvStamps);
        registerForContextMenu(tvCoins);
        registerForContextMenu(tvModels);
        tvStamps.setOnClickListener(this);
        tvCoins.setOnClickListener(this);
        tvModels.setOnClickListener(this);
        addButton.setOnClickListener(this);
        sortByName = getActivity().getPreferences(Context.MODE_PRIVATE).getBoolean("sortByName", false);
    }

    @Override
    public void onClick(View v) {
        if (v.getId() == R.id.addButton) {
            ((MainActivity) getActivity()).showFragment(EditFragment.newInstance(-1), "edit");
        } else {
            getActivity().openContextMenu(v);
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
            ((MainActivity) getActivity()).showFragment(
                    ItemFragment.newInstance(itemIds.get(position)), "item");
            return true;
        }
        return super.onContextItemSelected(item);
    }

    @Override
    public void onCreateOptionsMenu(Menu menu, MenuInflater inflater) {
        inflater.inflate(R.menu.main, menu);
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.menuSort) {
            String[] variants = {"Спочатку нові", "За назвою"};
            AlertDialog.Builder dialog = new AlertDialog.Builder(getActivity());
            dialog.setTitle("Сортування предметів");
            dialog.setSingleChoiceItems(variants, sortByName ? 1 : 0,
                    new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialog, int which) {
                            sortByName = which == 1;
                            getActivity().getPreferences(Context.MODE_PRIVATE).edit()
                                    .putBoolean("sortByName", sortByName).apply();
                            dialog.dismiss();
                        }
                    });
            dialog.setNegativeButton("Скасувати", null);
            dialog.show();
            return true;
        }
        if (item.getItemId() == R.id.menuAbout) {
            new AlertDialog.Builder(getActivity()).setTitle("Про застосунок")
                    .setMessage("Застосунок для колекціонування марок, монет і моделей.\n" +
                            "Черниш Максим, КНТ-514.")
                    .setPositiveButton("OK", null).show();
            return true;
        }
        if (item.getItemId() == R.id.menuExit) {
            getActivity().finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    public void onResume() {
        super.onResume();
        getActivity().setTitle(R.string.app_name);
    }

    @Override
    public void onDestroyView() {
        db.close();
        super.onDestroyView();
    }
}
