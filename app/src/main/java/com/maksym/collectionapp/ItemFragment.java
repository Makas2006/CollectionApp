package com.maksym.collectionapp;

import android.app.Activity;
import android.app.Fragment;
import android.database.Cursor;
import android.os.Bundle;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import java.io.File;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

public class ItemFragment extends Fragment {
    DBHelper db;
    long id;
    TextView tvName, tvCategory, tvYear, tvDescription;
    ImageView photo;

    public static ItemFragment newInstance(long id) {
        ItemFragment fragment = new ItemFragment();
        Bundle args = new Bundle();
        args.putLong("id", id);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_item, container, false);
    }

    @Override
    public void onViewCreated(View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        db = new DBHelper(getActivity());
        id = getArguments().getLong("id", -1);
        tvName = (TextView) view.findViewById(R.id.tvName);
        tvCategory = (TextView) view.findViewById(R.id.tvCategory);
        tvYear = (TextView) view.findViewById(R.id.tvYear);
        tvDescription = (TextView) view.findViewById(R.id.tvDescription);
        photo = (ImageView) view.findViewById(R.id.itemPhoto);

        view.findViewById(R.id.editButton).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                ((MainActivity) getActivity()).showFragment(EditFragment.newInstance(id), "edit");
            }
        });
        view.findViewById(R.id.backButton).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                getFragmentManager().popBackStack();
            }
        });
    }

    @Override
    public void onResume() {
        super.onResume();
        getActivity().setTitle(R.string.item_title);
        Cursor cursor = db.getItem(id);
        if (cursor.moveToFirst()) {
            tvName.setText(cursor.getString(cursor.getColumnIndexOrThrow("name")));
            tvCategory.setText("Категорія: " + cursor.getString(cursor.getColumnIndexOrThrow("category")));
            String year = cursor.getString(cursor.getColumnIndexOrThrow("year"));
            tvYear.setText("Рік: " + (year.isEmpty() ? "не вказано" : year));
            tvDescription.setText(cursor.getString(cursor.getColumnIndexOrThrow("description")));
            showPhoto(getActivity(), photo, cursor.getString(cursor.getColumnIndexOrThrow("photo")));
        } else {
            getFragmentManager().popBackStack();
        }
        cursor.close();
    }

    static void showPhoto(Activity activity, ImageView image, String name) {
        image.setImageResource(android.R.drawable.ic_menu_gallery);
        if (name == null || name.isEmpty()) return;

        int resource = 0;
        switch (name) {
            case "stamp_khotyn.jpg": resource = R.drawable.stamp_khotyn; break;
            case "stamp_lavra.jpg": resource = R.drawable.stamp_lavra; break;
            case "stamp_shevchenko.jpg": resource = R.drawable.stamp_shevchenko; break;
            case "coin_1.jpg": resource = R.drawable.coin_1; break;
            case "coin_5.jpg": resource = R.drawable.coin_5; break;
            case "coin_10.jpg": resource = R.drawable.coin_10; break;
            case "model_mustang.jpg": resource = R.drawable.model_mustang; break;
            case "model_beetle.jpg": resource = R.drawable.model_beetle; break;
            case "model_delorean.jpg": resource = R.drawable.model_delorean; break;
        }
        if (resource != 0) {
            image.setImageResource(resource);
        } else {
            File file = new File(activity.getFilesDir(), "photos/" + name);
            if (file.exists()) {
                Bitmap bitmap = BitmapFactory.decodeFile(file.getPath());
                if (bitmap != null) image.setImageBitmap(bitmap);
            }
        }
    }

    @Override
    public void onDestroyView() {
        db.close();
        super.onDestroyView();
    }
}
