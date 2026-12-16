package com.maksym.collectionapp;

import android.app.Activity;
import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import java.io.File;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

public class ItemActivity extends Activity {
    DBHelper db;
    long id;
    TextView tvName, tvCategory, tvYear, tvDescription;
    ImageView photo;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_item);
        db = new DBHelper(this);
        id = getIntent().getLongExtra("id", -1);
        tvName = (TextView) findViewById(R.id.tvName);
        tvCategory = (TextView) findViewById(R.id.tvCategory);
        tvYear = (TextView) findViewById(R.id.tvYear);
        tvDescription = (TextView) findViewById(R.id.tvDescription);
        photo = (ImageView) findViewById(R.id.itemPhoto);

        findViewById(R.id.editButton).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(ItemActivity.this, EditActivity.class);
                intent.putExtra("id", id);
                startActivity(intent);
            }
        });
        findViewById(R.id.backButton).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        Cursor cursor = db.getItem(id);
        if (cursor.moveToFirst()) {
            tvName.setText(cursor.getString(cursor.getColumnIndexOrThrow("name")));
            tvCategory.setText("Категорія: " + cursor.getString(cursor.getColumnIndexOrThrow("category")));
            String year = cursor.getString(cursor.getColumnIndexOrThrow("year"));
            tvYear.setText("Рік: " + (year.isEmpty() ? "не вказано" : year));
            tvDescription.setText(cursor.getString(cursor.getColumnIndexOrThrow("description")));
            showPhoto(this, photo, cursor.getString(cursor.getColumnIndexOrThrow("photo")));
        } else {
            finish();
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
    protected void onDestroy() {
        db.close();
        super.onDestroy();
    }
}
