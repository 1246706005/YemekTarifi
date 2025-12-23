package com.example.yemektarifi;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.database.SQLException;
import android.util.Log;

import java.util.ArrayList;
import java.util.List;

public class DB extends SQLiteOpenHelper {

    // --- VERİTABANI VE TABLO SABİTLERİ ---
    private static final String DATABASE_NAME = "RecipeAppDB";
    private static final int DATABASE_VERSION = 1;

    // Kullanıcı Tablosu Sabitleri
    private static final String USERS_TABLE = "users";
    private static final String COL_USER_ID = "user_id";
    private static final String COL_USERNAME = "username";
    private static final String COL_PASSWORD = "password";

    // Yemek Tablosu Sabitleri
    private static final String FOOD_TABLE = "food";
    private static final String COL_FOOD_ID = "id";
    private static final String COL_FOOD_NAME = "name";
    private static final String COL_FOOD_INGREDIENTS = "ingredients";
    private static final String COL_FOOD_RECIPE = "recipe";
    private static final String COL_FOOD_IMAGE = "image";

    // Yemek Tablosu Kolonlarının Dizisi
    private static final String[] FOOD_COLUMNS = {
            COL_FOOD_ID, COL_FOOD_NAME, COL_FOOD_INGREDIENTS, COL_FOOD_RECIPE, COL_FOOD_IMAGE
    };

    // --- YAPICI (CONSTRUCTOR) ---
    public DB(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    // --- TABLO OLUŞTURMA ---
    @Override
    public void onCreate(SQLiteDatabase db) {
        String CREATE_USERS_TABLE = "CREATE TABLE " + USERS_TABLE + "("
                + COL_USER_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + COL_USERNAME + " TEXT UNIQUE,"
                + COL_PASSWORD + " TEXT"
                + ")";
        db.execSQL(CREATE_USERS_TABLE);

        String CREATE_FOOD_TABLE = "CREATE TABLE " + FOOD_TABLE + "("
                + COL_FOOD_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + COL_FOOD_NAME + " TEXT,"
                + COL_FOOD_INGREDIENTS + " TEXT,"
                + COL_FOOD_RECIPE + " TEXT,"
                + COL_FOOD_IMAGE + " BLOB"
                + ")";
        db.execSQL(CREATE_FOOD_TABLE);
    }

    // --- VERİTABANI YÜKSELTME ---
    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + USERS_TABLE);
        db.execSQL("DROP TABLE IF EXISTS " + FOOD_TABLE);
        onCreate(db);
    }

    // 🚨 Türkçe Karakter Düzeltmesi ve İyileştirme Eklendi
    @Override
    public void onOpen(SQLiteDatabase db) {
        super.onOpen(db);
        // Yazma izni varsa UTF-8 ve foreign_keys ayarlarını yapar
        if (!db.isReadOnly()) {
            // Veritabanı karakter setini UTF-8 olarak zorla (Türkçe karakter desteği için)
            db.execSQL("PRAGMA encoding = \"UTF-8\";");
            // Harici anahtar kısıtlamalarını etkinleştir (Veri bütünlüğü için iyi uygulama)
            db.execSQL("PRAGMA foreign_keys=ON;");
        }
    }

    // ----------------------------------------------------
    // KULLANICI YÖNETİM METOTLARI
    // ----------------------------------------------------

    public boolean registerUser(String username, String password) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_USERNAME, username);
        values.put(COL_PASSWORD, password);

        long result = db.insert(USERS_TABLE, null, values);
        db.close();

        return result != -1;
    }

    public boolean checkUser(String username, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        String selection = COL_USERNAME + " = ?" + " AND " + COL_PASSWORD + " = ?";
        String[] selectionArgs = {username, password};

        Cursor cursor = db.query(USERS_TABLE, new String[]{COL_USER_ID}, selection, selectionArgs, null, null, null);

        int cursorCount = cursor.getCount();
        cursor.close();
        db.close();

        return cursorCount > 0;
    }

    // ----------------------------------------------------
    // YEMEK TARİFİ CRUD METOTLARI
    // ----------------------------------------------------

    public List<Food> listAll() {
        List<Food> foodList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = null;

        try {
            // Veri çekme işlemi (Türkçe karakterler bu PRAGMA ayarı sayesinde düzgün okunmalı)
            cursor = db.query(FOOD_TABLE, FOOD_COLUMNS, null, null, null, null, null);

            if (cursor != null && cursor.moveToFirst()) {

                do {
                    Food food = new Food();
                    food.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COL_FOOD_ID)));
                    // Okuma metotları zaten doğru
                    food.setName(cursor.getString(cursor.getColumnIndexOrThrow(COL_FOOD_NAME)));
                    food.setIngredients(cursor.getString(cursor.getColumnIndexOrThrow(COL_FOOD_INGREDIENTS)));
                    food.setRecipe(cursor.getString(cursor.getColumnIndexOrThrow(COL_FOOD_RECIPE)));
                    food.setImage(cursor.getBlob(cursor.getColumnIndexOrThrow(COL_FOOD_IMAGE)));

                    foodList.add(food);

                } while (cursor.moveToNext());
            }

        } catch (Exception e) {
            Log.e("DB", "listAll error: " + e.getMessage());
        } finally {
            if (cursor != null) cursor.close();
            db.close();
        }

        return foodList;
    }

    public Food findById(int id) throws SQLException{
        SQLiteDatabase db = this.getReadableDatabase();
        Food food = null;
        Cursor cursor = null;
        String selection = COL_FOOD_ID + " = ?";
        String[] selectionArgs = {String.valueOf(id)};

        try {
            cursor = db.query(FOOD_TABLE, FOOD_COLUMNS, selection, selectionArgs, null, null, null);

            if (cursor.moveToFirst()){
                food = new Food();
                food.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COL_FOOD_ID)));
                food.setName(cursor.getString(cursor.getColumnIndexOrThrow(COL_FOOD_NAME)));
                food.setIngredients(cursor.getString(cursor.getColumnIndexOrThrow(COL_FOOD_INGREDIENTS)));
                food.setRecipe(cursor.getString(cursor.getColumnIndexOrThrow(COL_FOOD_RECIPE)));
                food.setImage(cursor.getBlob(cursor.getColumnIndexOrThrow(COL_FOOD_IMAGE)));
            }
        } finally {
            if (cursor != null) cursor.close();
            if (db != null) db.close();
        }
        return food;
    }

    /**
     * Yeni bir tarif ekler. (TRANSACTION ile veri kaydını garanti altına alır)
     */
    public void insert(Food food) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();

        db.beginTransaction(); // İşlemi başlat

        try {
            // Yazma metotları zaten doğru
            contentValues.put(COL_FOOD_NAME, food.getName());
            contentValues.put(COL_FOOD_INGREDIENTS, food.getIngredients());
            contentValues.put(COL_FOOD_RECIPE, food.getRecipe());
            contentValues.put(COL_FOOD_IMAGE, food.getImage());

            db.insertOrThrow(FOOD_TABLE, null, contentValues);

            db.setTransactionSuccessful(); // İşlem başarılı, COMMIT et

        } catch (SQLException e) {
            Log.e("DB", "Tarif ekleme hatası (TRANSACTION): " + e.getMessage());
        } finally {
            db.endTransaction(); // İşlemi sonlandır
            if (db != null) {
                db.close();
            }
        }
    }

    public void update(Food food) throws SQLException{
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();

        contentValues.put(COL_FOOD_NAME, food.getName());
        contentValues.put(COL_FOOD_INGREDIENTS, food.getIngredients());
        contentValues.put(COL_FOOD_RECIPE, food.getRecipe());
        contentValues.put(COL_FOOD_IMAGE, food.getImage());

        String whereClause = COL_FOOD_ID + " = ?";
        String[] whereArgs = {String.valueOf(food.getId())};

        db.update(FOOD_TABLE, contentValues, whereClause, whereArgs);
        db.close();
    }

    public void delete(int id) throws SQLException{
        SQLiteDatabase db = this.getWritableDatabase();
        String whereClause = COL_FOOD_ID + " = ?";
        String[] whereArgs = {String.valueOf(id)};

        db.delete(FOOD_TABLE, whereClause, whereArgs);
        db.close();
    }
}