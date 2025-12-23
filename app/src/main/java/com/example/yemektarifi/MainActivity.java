package com.example.yemektarifi;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ImageButton;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private RecyclerView rcView;
    private ImageButton addButton;
    private DB database;
    private RecyclerViewAdapter rcAdapter;

    // Listenin tutulacağı yer
    private List<Food> foodList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        addButton = findViewById(R.id.newFood);
        rcView = findViewById(R.id.recyclerView);
        database = new DB(this);

        // RecyclerView İLK ve TEK kurulumu
        rcView.setLayoutManager(new LinearLayoutManager(this));
        rcAdapter = new RecyclerViewAdapter(foodList, this); // Boş listeyi bağla
        rcView.setAdapter(rcAdapter);

        // Ekleme Sayfasına Geçiş
        addButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MainActivity.this, InsertUpdate.class);
                intent.putExtra("event", "insert");
                startActivity(intent);
            }
        });

        // Uygulama ilk açıldığında da listeyi yükle
        loadFoodList();
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Sayfa geri geldiğinde listeyi yenile
        loadFoodList();
    }

    private void loadFoodList() {
        try {
            // DB.java'daki listAll() metodunu çağır
            List<Food> newList = database.listAll();

            Log.d("MainActivity", "Çekilen toplam tarif sayısı: " + newList.size());

            // Mevcut listeyi temizle ve yeni verilerle doldur
            foodList.clear();
            foodList.addAll(newList);

            // Adaptöre değişikliği bildir (YENİDEN OLUŞTURMA YOK!)
            rcAdapter.notifyDataSetChanged();

            if (foodList.isEmpty()) {
                Log.d("MainActivity", "Henüz tarif eklenmemiş.");
            }

        } catch (Exception e) {
            Log.e("MainActivity", "Veri listeleme hatası: " + e.getMessage());
            Toast.makeText(this, "Tarifler yüklenirken bir hata oluştu.", Toast.LENGTH_LONG).show();
        }
    }
}