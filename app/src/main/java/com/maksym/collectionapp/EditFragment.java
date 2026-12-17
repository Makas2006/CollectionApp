package com.maksym.collectionapp;

import android.app.Activity;
import android.app.Fragment;
import android.app.FragmentManager;
import android.app.AlertDialog;
import android.content.ContentValues;
import android.content.DialogInterface;
import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.net.Uri;
import java.io.File;
import java.io.InputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Button;
import android.widget.Toast;

public class EditFragment extends Fragment implements View.OnClickListener {
    private static final int PICK_PHOTO = 1;
    private DBHelper db;
    private EditText name, year, description;
    private Button category, galleryButton, removePhoto, saveButton, deleteButton, backButton;
    private String[] categories;
    private int categoryIndex;
    private ImageView preview;
    private long id;
    private String originalPhoto = "", currentPhoto = "";

    public static EditFragment newInstance(long id) {
        EditFragment fragment = new EditFragment();
        Bundle args = new Bundle();
        args.putLong("id", id);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_edit, container, false);
    }

    @Override
    public void onViewCreated(View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        db = new DBHelper(getActivity());
        name = view.findViewById(R.id.name);
        year = view.findViewById(R.id.year);
        description = view.findViewById(R.id.description);
        category = (Button) view.findViewById(R.id.category);
        categories = getResources().getStringArray(R.array.categories);
        preview = (ImageView) view.findViewById(R.id.preview);
        galleryButton = (Button) view.findViewById(R.id.galleryButton);
        removePhoto = (Button) view.findViewById(R.id.removePhoto);
        saveButton = (Button) view.findViewById(R.id.saveButton);
        deleteButton = (Button) view.findViewById(R.id.deleteButton);
        backButton = (Button) view.findViewById(R.id.backButton);
        id = getArguments().getLong("id", -1);
        setCategory(0);

        if (id != -1) {
            Cursor cursor = db.getItem(id);
            if (cursor.moveToFirst()) {
                name.setText(cursor.getString(cursor.getColumnIndexOrThrow("name")));
                year.setText(cursor.getString(cursor.getColumnIndexOrThrow("year")));
                description.setText(cursor.getString(cursor.getColumnIndexOrThrow("description")));
                String selected = cursor.getString(cursor.getColumnIndexOrThrow("category"));
                for (int i = 0; i < categories.length; i++) {
                    if (selected.equals(categories[i])) setCategory(i);
                }
                originalPhoto = cursor.getString(cursor.getColumnIndexOrThrow("photo"));
                currentPhoto = originalPhoto;
            } else {
                cursor.close();
                toast("Предмет не знайдено");
                getFragmentManager().popBackStack();
                return;
            }
            cursor.close();
            deleteButton.setVisibility(View.VISIBLE);
        }

        if (savedInstanceState != null) {
            name.setText(savedInstanceState.getString("name", ""));
            year.setText(savedInstanceState.getString("year", ""));
            description.setText(savedInstanceState.getString("description", ""));
            setCategory(savedInstanceState.getInt("category", 0));
            currentPhoto = savedInstanceState.getString("photo", originalPhoto);
        }
        showPhoto();
        category.setOnClickListener(this);
        galleryButton.setOnClickListener(this);
        removePhoto.setOnClickListener(this);
        saveButton.setOnClickListener(this);
        deleteButton.setOnClickListener(this);
        backButton.setOnClickListener(this);
    }

    @Override
    public void onClick(View v) {
        int button = v.getId();
        if (button == R.id.category) {
            new AlertDialog.Builder(getActivity()).setTitle("Оберіть категорію")
                    .setSingleChoiceItems(categories, categoryIndex, new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialog, int which) {
                            setCategory(which);
                            dialog.dismiss();
                        }
                    }).setNegativeButton("Скасувати", null).show();
        } else if (button == R.id.galleryButton) {
            Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
            intent.setType("image/*");
            intent.addCategory(Intent.CATEGORY_OPENABLE);
            try {
                startActivityForResult(intent, PICK_PHOTO);
            } catch (Exception e) {
                toast("Не вдалося відкрити галерею");
            }
        } else if (button == R.id.removePhoto) {
            replacePhoto("");
        } else if (button == R.id.saveButton) {
            save();
        } else if (button == R.id.deleteButton) {
            confirmDelete();
        } else if (button == R.id.backButton) {
            getFragmentManager().popBackStack();
        }
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == PICK_PHOTO && resultCode == Activity.RESULT_OK && data != null && data.getData() != null) {
            try {
                replacePhoto(copyPhoto(data.getData()));
            } catch (Exception e) {
                toast("Не вдалося прочитати фото");
            }
        }
    }

    private String copyPhoto(Uri uri) throws IOException {
        File dir = new File(getActivity().getFilesDir(), "photos");
        if (!dir.exists() && !dir.mkdirs()) {
            throw new IOException("Не вдалося створити папку");
        }
        String fileName = "photo_" + System.currentTimeMillis() + ".img";
        File file = new File(dir, fileName);
        try (InputStream in = getActivity().getContentResolver().openInputStream(uri);
             FileOutputStream out = new FileOutputStream(file)) {
            if (in == null) throw new IOException("Фото не відкрито");
            byte[] buffer = new byte[4096];
            int count;
            while ((count = in.read(buffer)) != -1) {
                out.write(buffer, 0, count);
            }
        }
        return fileName;
    }

    private void setCategory(int index) {
        categoryIndex = index;
        category.setText(categories[index]);
    }

    private void showPhoto() {
        ItemFragment.showPhoto(getActivity(), preview, currentPhoto);
    }

    private void replacePhoto(String photo) {

        currentPhoto = photo;
        showPhoto();
    }

    private void save() {
        String title = name.getText().toString().trim();
        String yearText = year.getText().toString().trim();
        if (title.isEmpty()) {
            name.setError("Введіть назву");
            name.requestFocus();
            return;
        }
        if (!yearText.isEmpty()) {
            try {
                int number = Integer.parseInt(yearText);
                if (number < 1 || number > 9999) {
                    year.setError("Введіть коректний рік");
                    return;
                }
            } catch (NumberFormatException e) {
                year.setError("Введіть коректний рік");
                return;
            }
        }
        ContentValues values = db.values(title, categories[categoryIndex], yearText,
                description.getText().toString().trim(), currentPhoto);
        try {
            boolean result;
            if (id == -1) result = db.insert(values) != -1;
            else result = db.update(id, values) > 0;
            if (!result) {
                toast("Не вдалося зберегти предмет");
                return;
            }
        } catch (Exception e) {
            toast("Помилка запису до бази даних");
            return;
        }


        toast("Предмет збережено");
        getFragmentManager().popBackStack();
    }

    private void confirmDelete() {
        new AlertDialog.Builder(getActivity()).setTitle("Видалення")
                .setMessage("Видалити цей предмет з колекції?")
                .setNegativeButton("Скасувати", null)
                .setPositiveButton("Видалити", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        if (db.delete(id) > 0) {

                            toast("Предмет видалено");
                            getFragmentManager().popBackStack("item", FragmentManager.POP_BACK_STACK_INCLUSIVE);
                        }
                    }
                }).show();
    }

    private void toast(String message) {
        Toast.makeText(getActivity(), message, Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onSaveInstanceState(Bundle outState) {
        if (name != null) {
            outState.putString("name", name.getText().toString());
            outState.putString("year", year.getText().toString());
            outState.putString("description", description.getText().toString());
            outState.putInt("category", categoryIndex);
            outState.putString("photo", currentPhoto);
        }
        super.onSaveInstanceState(outState);
    }

    @Override
    public void onResume() {
        super.onResume();
        getActivity().setTitle(id == -1 ? "Додати предмет" : "Редагувати предмет");
    }

    @Override
    public void onDestroyView() {
        db.close();
        super.onDestroyView();
    }
}
