package com.example.exchange;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class MainActivity extends AppCompatActivity {

    RecyclerView recyclerView;
    Button btnAdd, btnReport;
    DBHelper db;
    ExpenseAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        recyclerView = findViewById(R.id.recyclerExpenses);
        btnAdd = findViewById(R.id.btnAdd);
        btnReport = findViewById(R.id.btnReport);
        db = new DBHelper(this);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        btnAdd.setOnClickListener(v ->
                startActivity(new Intent(this, AddExpenseActivity.class))
        );

        btnReport.setOnClickListener(v ->
                startActivity(new Intent(this, ReportActivity.class))
        );
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadData();
    }

    void loadData() {
        List<Expense> expenses = db.getAllExpenses();
        adapter = new ExpenseAdapter(this, expenses);
        recyclerView.setAdapter(adapter);
    }
}
