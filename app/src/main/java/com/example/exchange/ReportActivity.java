package com.example.exchange;

import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ReportActivity extends AppCompatActivity {

    TextView tvTotal, tvGastos, tvPromedio, tvCategorias, tvMayor, tvMenor;
    LinearLayout layoutDesglose;

    DBHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_report);

        db = new DBHelper(this);

        // Referencias
        tvTotal = findViewById(R.id.tvTotal);
        tvGastos = findViewById(R.id.tvGastos);
        tvPromedio = findViewById(R.id.tvPromedio);
        tvCategorias = findViewById(R.id.tvCategorias);
        tvMayor = findViewById(R.id.tvMayor);
        tvMenor = findViewById(R.id.tvMenor);
        layoutDesglose = findViewById(R.id.layoutDesglose);

        loadReport();
    }

    private void loadReport() {
        List<Expense> expenses = db.getAllExpenses();

        double total = 0;
        double mayor = 0;
        double menor = expenses.isEmpty() ? 0 : Double.MAX_VALUE;
        Map<String, Double> gastoPorCategoria = new HashMap<>();

        for (Expense e : expenses) {
            total += e.convertedAmount;

            if (e.convertedAmount > mayor) mayor = e.convertedAmount;
            if (e.convertedAmount < menor) menor = e.convertedAmount;

            // Acumular por categoría
            gastoPorCategoria.put(e.category, gastoPorCategoria.getOrDefault(e.category, 0.0) + e.convertedAmount);
        }

        double promedio = expenses.isEmpty() ? 0 : total / expenses.size();

        // Llenar TextViews
        tvTotal.setText(String.format("BS %.2f", total));
        tvGastos.setText(String.valueOf(expenses.size()));
        tvPromedio.setText(String.format("BS %.2f", promedio));
        tvCategorias.setText(String.valueOf(gastoPorCategoria.size()));
        tvMayor.setText(String.format("BS %.2f", mayor));
        tvMenor.setText(String.format("BS %.2f", menor));

        // Desglose por categoría
        layoutDesglose.removeAllViews();

        for (Map.Entry<String, Double> entry : gastoPorCategoria.entrySet()) {
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setPadding(0, 8, 0, 8);

            TextView categoryName = new TextView(this);
            categoryName.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1));
            categoryName.setText("• " + entry.getKey());
            categoryName.setTextSize(13f);
            categoryName.setTextColor(Color.parseColor("#2C3E50"));

            TextView categoryAmount = new TextView(this);
            categoryAmount.setLayoutParams(new LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT));
            categoryAmount.setText(String.format("BS %.2f", entry.getValue()));
            categoryAmount.setTextSize(13f);
            categoryAmount.setTextColor(Color.parseColor("#3498DB"));
            categoryAmount.setTypeface(null, Typeface.BOLD);

            row.addView(categoryName);
            row.addView(categoryAmount);

            layoutDesglose.addView(row);
        }
    }
}
