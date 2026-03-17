package com.example.xyz;

import android.content.DialogInterface;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

public class ExpenseDetailActivity extends AppCompatActivity {

    private DatabaseHelper dbHelper;
    private int expenseId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_expense_detail);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Expense Details");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        dbHelper = new DatabaseHelper(this);

        TextView tvTitle = findViewById(R.id.tvDetailTitle);
        TextView tvAmount = findViewById(R.id.tvDetailAmount);
        TextView tvPayer = findViewById(R.id.tvDetailPayer);
        TextView tvSplitWith = findViewById(R.id.tvDetailSplitWith);
        Button btnDelete = findViewById(R.id.btnDeleteExpense);

        expenseId = getIntent().getIntExtra("expense_id", -1);
        String title = getIntent().getStringExtra("expense_title");
        double amount = getIntent().getDoubleExtra("expense_amount", 0);
        String payer = getIntent().getStringExtra("expense_payer");
        String splitWith = getIntent().getStringExtra("expense_split_with");

        if (expenseId != -1) {
            tvTitle.setText(title);
            tvAmount.setText("Amount: ₹" + String.format("%.2f", amount));
            tvPayer.setText("Paid by: " + payer);
            tvSplitWith.setText("Split with: " + splitWith);

            btnDelete.setOnClickListener(v -> confirmDelete());
        } else {
            Toast.makeText(this, "Error loading expense", Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }

    private void confirmDelete() {
        new AlertDialog.Builder(this)
                .setTitle("Delete Expense")
                .setMessage("Are you sure you want to delete this expense?")
                .setPositiveButton("Yes", (dialog, which) -> deleteExpense())
                .setNegativeButton("No", null)
                .show();
    }

    private void deleteExpense() {
        dbHelper.deleteExpense(expenseId);
        Toast.makeText(this, "Expense Deleted", Toast.LENGTH_SHORT).show();
        finish();
    }
}
