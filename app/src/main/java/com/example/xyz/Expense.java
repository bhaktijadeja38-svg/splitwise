package com.example.xyz;

public class Expense {
    private int id;
    private String title;
    private double amount;
    private String payer;
    private String splitWith; // Comma-separated names of people involved

    public Expense(int id, String title, double amount, String payer, String splitWith) {
        this.id = id;
        this.title = title;
        this.amount = amount;
        this.payer = payer;
        this.splitWith = splitWith;
    }

    public int getId() { return id; }
    public String getTitle() { return title; }
    public double getAmount() { return amount; }
    public String getPayer() { return payer; }
    public String getSplitWith() { return splitWith; }

    public void setId(int id) { this.id = id; }
    public void setTitle(String title) { this.title = title; }
    public void setAmount(double amount) { this.amount = amount; }
    public void setPayer(String payer) { this.payer = payer; }
    public void setSplitWith(String splitWith) { this.splitWith = splitWith; }
}
