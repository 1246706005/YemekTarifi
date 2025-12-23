package com.example.yemektarifi;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;

public class InsertUpdate extends AppCompatActivity {

    EditText foodName, foodIngredients, foodRecipe;
    ImageView imageButton;
    Button save, delete;

    Bitmap image;
    boolean imageSelected = false;

    int foodIdToUpdate = -1;
    String eventType = "insert";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_insert_update);

        foodName = findViewById(R.id.foodName);
        foodIngredients = findViewById(R.id.foodIngredients);
        foodRecipe = findViewById(R.id.foodRecipe);
        imageButton = findViewById(R.id.imageButton);
        save = findViewById(R.id.saveButton);
        delete = findViewById(R.id.deleteButton);

        // Modu al (insert/update)
        if (getIntent().hasExtra("event")) {
            eventType = getIntent().getStringExtra("event");
        }

        // Update modundaysa ID'yi al
        if (eventType.equals("update")) {
            try {
                foodIdToUpdate = Integer.parseInt(getIntent().getStringExtra("foodId"));
                loadFoodDataForUpdate();
                delete.setVisibility(View.VISIBLE);
            } catch (Exception e) {
                e.printStackTrace();
            }
        } else {
            delete.setVisibility(View.GONE);
        }

        // Resim seçme
        imageButton.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
            intent.setType("image/*");
            startActivityForResult(Intent.createChooser(intent, "Resim Seç"), 1);
        });

        // Kaydet
        save.setOnClickListener(v -> saveFood());

        // Sil
        delete.setOnClickListener(v -> deleteFood());
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == 1 && resultCode == RESULT_OK && data != null) {
            try {
                InputStream stream = getContentResolver().openInputStream(data.getData());
                image = BitmapFactory.decodeStream(stream);
                imageButton.setImageBitmap(image);
                imageSelected = true;
            } catch (Exception e) {
                Toast.makeText(this, "Resim yüklenirken hata oluştu.", Toast.LENGTH_SHORT).show();
            }
        }
    }

    // -------------------- VERİ YÜKLEME --------------------
    private void loadFoodDataForUpdate() {
        DB db = new DB(this);
        Food food = db.findById(foodIdToUpdate);

        if (food != null) {
            foodName.setText(food.getName());
            foodIngredients.setText(food.getIngredients());
            foodRecipe.setText(food.getRecipe());

            if (food.getImage() != null) {
                image = BitmapFactory.decodeByteArray(food.getImage(), 0, food.getImage().length);
                imageButton.setImageBitmap(image);
                imageSelected = true;
            }
        }
    }

    // -------------------- KAYDETME --------------------
    private void saveFood() {
        if (!imageSelected ||
                foodName.getText().toString().trim().isEmpty() ||
                foodIngredients.getText().toString().trim().isEmpty() ||
                foodRecipe.getText().toString().trim().isEmpty()) {

            Toast.makeText(this, "Tüm alanları doldur ve resim seç!", Toast.LENGTH_SHORT).show();
            return;
        }

        DB db = new DB(this);
        Food food;

        if (eventType.equals("insert")) {
            food = new Food();
        } else {
            // Güncelleme işleminde, nesneyi veritabanından yeniden çek
            food = db.findById(foodIdToUpdate);
            if (food == null) {
                Toast.makeText(this, "Hata: Güncellenecek veri bulunamadı.", Toast.LENGTH_SHORT).show();
                return;
            }
        }

        // Alanları ayarla
        food.setName(foodName.getText().toString());
        food.setIngredients(foodIngredients.getText().toString());
        food.setRecipe(foodRecipe.getText().toString());

        // Resmi byte’a çevir
        ByteArrayOutputStream stream = new ByteArrayOutputStream();
        // 🚨 KRİTİK DÜZELTME: PNG yerine JPEG kullan ve kaliteyi %70'e düşür.
        // Bu, veritabanına büyük veri yazma hatasını önler.
        image.compress(Bitmap.CompressFormat.JPEG, 70, stream);
        food.setImage(stream.toByteArray());

        // Kaydet veya güncelle
        if (eventType.equals("insert")) {
            db.insert(food);
        } else {
            db.update(food);
        }

        Toast.makeText(this, "Tarif başarıyla kaydedildi!", Toast.LENGTH_SHORT).show();

        // Sayfayı kapat ki, MainActivity'deki onResume metodu çalışsın
        finish();
    }

    // -------------------- SİLME --------------------
    private void deleteFood() {
        if (foodIdToUpdate == -1) {
            Toast.makeText(this, "Silinecek tarif bulunamadı!", Toast.LENGTH_SHORT).show();
            return;
        }

        DB db = new DB(this);
        db.delete(foodIdToUpdate);

        Toast.makeText(this, "Tarif silindi!", Toast.LENGTH_SHORT).show();
        finish();
    }
}