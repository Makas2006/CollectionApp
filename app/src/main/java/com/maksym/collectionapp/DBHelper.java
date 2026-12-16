package com.maksym.collectionapp;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DBHelper extends SQLiteOpenHelper {
    private static final String DATABASE_NAME = "collection.db";
    private static final int DATABASE_VERSION = 1;

    public DBHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE items (_id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "name TEXT NOT NULL, category TEXT NOT NULL, year TEXT NOT NULL, " +
                "description TEXT NOT NULL, photo TEXT NOT NULL)");
        db.insert("items", null, values("DeLorean DMC-12", "Моделі", "1981",
                "Масштабна модель сріблястого автомобіля. Рік оригінального автомобіля.", "model_delorean.jpg"));
        db.insert("items", null, values("Volkswagen Beetle", "Моделі", "1967",
                "Масштабна модель жовтого автомобіля. Рік оригінального автомобіля.", "model_beetle.jpg"));
        db.insert("items", null, values("Ford Mustang GT", "Моделі", "1967",
                "Масштабна модель синього автомобіля з білими смугами. Рік оригінального автомобіля.", "model_mustang.jpg"));
        db.insert("items", null, values("10 гривень", "Монети", "2024",
                "Обігова монета України. Ілюстративне зображення.", "coin_10.jpg"));
        db.insert("items", null, values("5 гривень", "Монети", "2023",
                "Обігова монета України. Ілюстративне зображення.", "coin_5.jpg"));
        db.insert("items", null, values("1 гривня", "Монети", "2021",
                "Обігова монета України. Ілюстративне зображення.", "coin_1.jpg"));
        db.insert("items", null, values("Тарас Шевченко", "Марки", "2022",
                "Марка з портретом Тараса Шевченка. Демонстраційний зразок.", "stamp_shevchenko.jpg"));
        db.insert("items", null, values("Києво-Печерська лавра", "Марки", "2021",
                "Марка із зображенням архітектурного комплексу лаври. Демонстраційний зразок.", "stamp_lavra.jpg"));
        db.insert("items", null, values("Хотинська фортеця", "Марки", "2020",
                "Марка із зображенням Хотинської фортеці. Демонстраційний зразок.", "stamp_khotyn.jpg"));
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
    }

    public ContentValues values(String name, String category, String year,
                                String description, String photo) {
        ContentValues values = new ContentValues();
        values.put("name", name);
        values.put("category", category);
        values.put("year", year);
        values.put("description", description);
        values.put("photo", photo);
        return values;
    }

    public Cursor getItems(String category, boolean sortByName) {
        SQLiteDatabase db = getReadableDatabase();
        String selection = null;
        String[] args = null;
        if (!category.isEmpty()) {
            selection = "category = ?";
            args = new String[]{category};
        }
        String order = sortByName ? "name COLLATE LOCALIZED ASC, _id DESC" : "_id DESC";
        return db.query("items", null, selection, args, null, null, order);
    }

    public Cursor getItem(long id) {
        return getReadableDatabase().query("items", null, "_id = ?",
                new String[]{String.valueOf(id)}, null, null, null);
    }

    public long insert(ContentValues values) {
        return getWritableDatabase().insert("items", null, values);
    }

    public int update(long id, ContentValues values) {
        return getWritableDatabase().update("items", values, "_id = ?",
                new String[]{String.valueOf(id)});
    }

    public int delete(long id) {
        return getWritableDatabase().delete("items", "_id = ?",
                new String[]{String.valueOf(id)});
    }
}
