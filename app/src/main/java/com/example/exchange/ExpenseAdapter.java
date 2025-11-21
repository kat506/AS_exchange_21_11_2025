package com.example.exchange;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class ExpenseAdapter extends RecyclerView.Adapter<ExpenseAdapter.ViewHolder>{
    Context context;
    List<Expense> list;
    DBHelper db;

    public ExpenseAdapter(Context context, List<Expense> list) {
        this.context = context;
        this.list = list;
        this.db = new DBHelper(context);
    }

    @NonNull
    @Override
    public ExpenseAdapter.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(context).inflate(R.layout.item_gasto, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ExpenseAdapter.ViewHolder holder, int i) {
        Expense e = list.get(i);

        holder.txtDesc.setText(e.description);
        holder.txtAmount.setText(e.convertedAmount + " " + e.convertedCurrency);
        holder.txtCategory.setText("Categoría: " + e.category);

        // EDITAR
        holder.btnEdit.setOnClickListener(v -> {
            Intent intent = new Intent(context, AddExpenseActivity.class);
            intent.putExtra("edit_id", e.id);
            context.startActivity(intent);
        });

        // ELIMINAR
        holder.btnDelete.setOnClickListener(v -> {
            db.deleteExpense(e.id);
            list.remove(i);
            notifyItemRemoved(i);
            notifyItemRangeChanged(i, list.size());
        });
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    public class ViewHolder extends RecyclerView.ViewHolder {
        TextView txtDesc, txtAmount, txtCategory;
        Button btnEdit, btnDelete;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);

            txtDesc = itemView.findViewById(R.id.txtDesc);
            txtAmount = itemView.findViewById(R.id.txtAmount);
            txtCategory = itemView.findViewById(R.id.txtCategory);
            btnEdit = itemView.findViewById(R.id.btnEdit);
            btnDelete = itemView.findViewById(R.id.btnDelete);
        }
    }
}
