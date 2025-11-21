package com.example.exchange;

import android.database.sqlite.SQLiteOpenHelper;
import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import java.util.ArrayList;
import java.util.List;

public class DBHelper extends SQLiteOpenHelper {
    public DBHelper(Context ctx) {
        super(ctx, "travelexpenses.db", null, 1);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {

        db.execSQL("CREATE TABLE expenses (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "description TEXT," +
                "amount REAL," +
                "currency TEXT," +
                "category TEXT," +
                "date INTEGER," +
                "converted_amount REAL," +
                "converted_currency TEXT" +
                ");");

        db.execSQL("CREATE TABLE rates_cache (" +
                "base_code TEXT PRIMARY KEY," +
                "json TEXT," +
                "timestamp INTEGER" +
                ");");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldV, int newV) {}

    // INSERT
    public long insertExpense(Expense e) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("description", e.description);
        cv.put("amount", e.amount);
        cv.put("currency", e.currency);
        cv.put("category", e.category);
        cv.put("date", e.date);
        cv.put("converted_amount", e.convertedAmount);
        cv.put("converted_currency", e.convertedCurrency);
        long id = db.insert("expenses", null, cv);
        db.close();
        return id;
    }

    // SELECT ALL
    public List<Expense> getAllExpenses() {
        List<Expense> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.rawQuery("SELECT * FROM expenses ORDER BY date DESC", null);

        while (c.moveToNext()) {
            Expense e = new Expense();
            e.id = c.getLong(0);
            e.description = c.getString(1);
            e.amount = c.getDouble(2);
            e.currency = c.getString(3);
            e.category = c.getString(4);
            e.date = c.getLong(5);
            e.convertedAmount = c.getDouble(6);
            e.convertedCurrency = c.getString(7);
            list.add(e);
        }

        c.close();
        db.close();
        return list;
    }

    // CACHE SAVE
    public void saveRatesCache(String base, String json, long timestamp) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("base_code", base);
        cv.put("json", json);
        cv.put("timestamp", timestamp);
        db.insertWithOnConflict("rates_cache", null, cv, SQLiteDatabase.CONFLICT_REPLACE);
        db.close();
    }

    // CACHE READ
    public String getRatesCache(String base) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.rawQuery("SELECT json FROM rates_cache WHERE base_code=?", new String[]{base});
        String json = null;
        if (c.moveToFirst()) { json = c.getString(0); }
        c.close();
        db.close();
        return json;
    }
    // UPDATE
    public int updateExpense(Expense e) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("description", e.description);
        cv.put("amount", e.amount);
        cv.put("currency", e.currency);
        cv.put("category", e.category);
        cv.put("date", e.date);
        cv.put("converted_amount", e.convertedAmount);
        cv.put("converted_currency", e.convertedCurrency);

        int rows = db.update("expenses", cv, "id=?", new String[]{String.valueOf(e.id)});
        db.close();
        return rows;
    }

    // DELETE
    public int deleteExpense(long id) {
        SQLiteDatabase db = getWritableDatabase();
        int rows = db.delete("expenses", "id=?", new String[]{String.valueOf(id)});
        db.close();
        return rows;
    }
    public Expense getExpenseById(long id) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.rawQuery("SELECT * FROM expenses WHERE id=?", new String[]{String.valueOf(id)});

        Expense e = null;

        if (c.moveToFirst()) {
            e = new Expense();
            e.id = c.getLong(0);
            e.description = c.getString(1);
            e.amount = c.getDouble(2);
            e.currency = c.getString(3);
            e.category = c.getString(4);
            e.date = c.getLong(5);
            e.convertedAmount = c.getDouble(6);
            e.convertedCurrency = c.getString(7);
        }

        c.close();
        db.close();
        return e;
    }


}
