package com.example.xyz;

import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class AddExpenseActivity extends AppCompatActivity {

    private EditText etTitle, etAmount, etPayer, etSplitWith;
    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_expense);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Add Expense");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        dbHelper = new DatabaseHelper(this);

        etTitle = findViewById(R.id.etExpenseTitle);
        etAmount = findViewById(R.id.etExpenseAmount);
        etPayer = findViewById(R.id.etPayerName);
        etSplitWith = findViewById(R.id.etSplitWith);

        Button btnSave = findViewById(R.id.btnSaveExpense);
        btnSave.setOnClickListener(v -> saveExpense());
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }

    private void saveExpense() {
        String title = etTitle.getText().toString().trim();
        String amountStr = etAmount.getText().toString().trim();
        String payer = etPayer.getText().toString().trim();
        String splitWith = etSplitWith.getText().toString().trim();

        if (TextUtils.isEmpty(title) || TextUtils.isEmpty(amountStr) ||
                TextUtils.isEmpty(payer) || TextUtils.isEmpty(splitWith)) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        double amount;
        try {
            amount = Double.parseDouble(amountStr);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Invalid amount", Toast.LENGTH_SHORT).show();
            return;
        }

        Expense expense = new Expense(0, title, amount, payer, splitWith);
        long id = dbHelper.addExpense(expense);

        if (id != -1) {
            Toast.makeText(this, "Expense Added", Toast.LENGTH_SHORT).show();
            finish();
        } else {
            Toast.makeText(this, "Error adding expense", Toast.LENGTH_SHORT).show();
        }
    }
}
