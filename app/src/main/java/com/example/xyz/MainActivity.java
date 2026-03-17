package com.example.xyz;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.AbstractMap;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class MainActivity extends AppCompatActivity {

    private DatabaseHelper dbHelper;
    private RecyclerView recyclerView;
    private ExpenseAdapter adapter;
    private TextView tvBalances;
    private List<Expense> expenseList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        dbHelper = new DatabaseHelper(this);
        tvBalances = findViewById(R.id.tvBalances);
        recyclerView = findViewById(R.id.recyclerViewExpenses);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        FloatingActionButton fabAddExpense = findViewById(R.id.fabAddExpense);
        fabAddExpense.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, AddExpenseActivity.class);
            startActivity(intent);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadExpenses();
    }

    private void loadExpenses() {
        expenseList = dbHelper.getAllExpenses();
        adapter = new ExpenseAdapter(this, expenseList);
        recyclerView.setAdapter(adapter);
        calculateBalances();
    }

    private void calculateBalances() {
        if (expenseList.isEmpty()) {
            tvBalances.setText("No expenses recorded yet. Everyone is settled up!");
            return;
        }

        Map<String, Double> balances = new HashMap<>();

        for (Expense e : expenseList) {
            String payer = e.getPayer().trim();
            double amount = e.getAmount();

            String[] splitWithArray = e.getSplitWith().split(",");
            List<String> involved = new ArrayList<>();
            for (String s : splitWithArray) {
                String person = s.trim();
                if (!person.isEmpty()) {
                    involved.add(person);
                }
            }

            if (involved.isEmpty()) continue;

            double splitAmount = amount / involved.size();

            balances.put(payer, balances.getOrDefault(payer, 0.0) + amount);

            for (String person : involved) {
                balances.put(person, balances.getOrDefault(person, 0.0) - splitAmount);
            }
        }

        List<Map.Entry<String, Double>> debtors = new ArrayList<>();
        List<Map.Entry<String, Double>> creditors = new ArrayList<>();

        for (Map.Entry<String, Double> entry : balances.entrySet()) {
            double bal = entry.getValue();
            if (bal < -0.01) {
                debtors.add(new AbstractMap.SimpleEntry<>(entry.getKey(), bal));
            } else if (bal > 0.01) {
                creditors.add(new AbstractMap.SimpleEntry<>(entry.getKey(), bal));
            }
        }

        StringBuilder balanceText = new StringBuilder();
        int d = 0, c = 0;

        while (d < debtors.size() && c < creditors.size()) {
            Map.Entry<String, Double> debtor = debtors.get(d);
            Map.Entry<String, Double> creditor = creditors.get(c);

            double debt = -debtor.getValue();
            double credit = creditor.getValue();

            double settleAmount = Math.min(debt, credit);
            if (settleAmount > 0.01) {
                balanceText.append(debtor.getKey())
                        .append(" owes ")
                        .append(creditor.getKey())
                        .append(" ₹")
                        .append(String.format("%.2f", settleAmount))
                        .append("\n");
            }

            debtor.setValue(debtor.getValue() + settleAmount);
            creditor.setValue(creditor.getValue() - settleAmount);

            if (debtor.getValue() >= -0.01) d++;
            if (creditor.getValue() <= 0.01) c++;
        }

        if (balanceText.length() == 0) {
            tvBalances.setText("Everyone is settled up!");
        } else {
            tvBalances.setText(balanceText.toString().trim());
        }
    }
}