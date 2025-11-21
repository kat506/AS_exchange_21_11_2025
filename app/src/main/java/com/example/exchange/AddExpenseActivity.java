package com.example.exchange;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.gson.Gson;

import java.util.Arrays;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AddExpenseActivity extends AppCompatActivity {

    EditText etDesc, etAmount, etCategory;
    Spinner spCurrency;
    Button btnSave;

    DBHelper db;
    ExchangeApi api;

    long editId = -1;   // <- SI -1, es nuevo. Si >0, es edición.

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_expense);

        etDesc = findViewById(R.id.etDesc);
        etAmount = findViewById(R.id.etAmount);
        etCategory = findViewById(R.id.etCategory);
        spCurrency = findViewById(R.id.spCurrency);
        btnSave = findViewById(R.id.btnSave);

        db = new DBHelper(this);
        api = RetrofitClient.getClient().create(ExchangeApi.class);

        List<String> currencies = Arrays.asList("USD","BOB","EUR","ARS","BRL","CLP","GBP","JPY");
        spCurrency.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, currencies));

        // Detectar si es edición
        editId = getIntent().getLongExtra("edit_id", -1);

        if (editId != -1) {
            loadExpenseForEdit();
            btnSave.setText("Actualizar");
        }

        btnSave.setOnClickListener(v -> saveOrUpdate());
    }

    void loadExpenseForEdit() {
        Expense e = db.getExpenseById(editId);
        if (e == null) return;

        etDesc.setText(e.description);
        etAmount.setText(String.valueOf(e.amount));
        etCategory.setText(e.category);

        // Seleccionar moneda correcta
        for (int i = 0; i < spCurrency.getCount(); i++) {
            if (spCurrency.getItemAtPosition(i).toString().equals(e.currency)) {
                spCurrency.setSelection(i);
                break;
            }
        }
    }

    void saveOrUpdate() {
        String desc = etDesc.getText().toString();
        String category = etCategory.getText().toString();
        double amount = Double.parseDouble(etAmount.getText().toString());
        String currency = spCurrency.getSelectedItem().toString();

        // CACHE
        String cache = db.getRatesCache("USD");
        if (cache != null) {
            RateResponse rr = new Gson().fromJson(cache, RateResponse.class);

            if (editId == -1) insert(rr, desc, category, amount, currency);
            else update(rr, desc, category, amount, currency);

            return;
        }

        // API
        api.latest("USD").enqueue(new Callback<RateResponse>() {
            @Override
            public void onResponse(Call<RateResponse> call, Response<RateResponse> response) {
                if (!response.isSuccessful()) return;

                RateResponse rr = response.body();
                db.saveRatesCache("USD", new Gson().toJson(rr), System.currentTimeMillis());

                if (editId == -1) insert(rr, desc, category, amount, currency);
                else update(rr, desc, category, amount, currency);
            }

            @Override
            public void onFailure(Call<RateResponse> call, Throwable t) {
                Toast.makeText(AddExpenseActivity.this, "Error API", Toast.LENGTH_SHORT).show();
            }
        });
    }

    void insert(RateResponse rr, String desc, String cat, double amount, String currency) {
        double converted = CurrencyUtil.convert(rr, currency, "BOB", amount);

        Expense e = new Expense();
        e.description = desc;
        e.amount = amount;
        e.currency = currency;
        e.category = cat;
        e.date = System.currentTimeMillis();
        e.convertedAmount = converted;
        e.convertedCurrency = "BOB";

        db.insertExpense(e);
        Toast.makeText(this, "Guardado", Toast.LENGTH_SHORT).show();
        finish();
    }

    void update(RateResponse rr, String desc, String cat, double amount, String currency) {
        double converted = CurrencyUtil.convert(rr, currency, "BOB", amount);

        Expense e = new Expense();
        e.id = editId;
        e.description = desc;
        e.amount = amount;
        e.currency = currency;
        e.category = cat;
        e.date = System.currentTimeMillis();
        e.convertedAmount = converted;
        e.convertedCurrency = "BOB";

        db.updateExpense(e);
        Toast.makeText(this, "Actualizado", Toast.LENGTH_SHORT).show();
        finish();
    }
}
