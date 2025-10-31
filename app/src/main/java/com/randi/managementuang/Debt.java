package com.randi.managementuang;

public class Debt {
    private String id;
    private String uid;
    private String name;
    private double amount;
    private long timestamp;

    public Debt() {} // default constructor untuk Firebase

    public Debt(String id, String uid, String name, double amount, long timestamp) {
        this.id = id;
        this.uid = uid;
        this.name = name;
        this.amount = amount;
        this.timestamp = timestamp;
    }

    // Getter & Setter
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getUid() { return uid; }
    public void setUid(String uid) { this.uid = uid; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public double getAmount() { return amount; }
    public void setAmount(double amount) { this.amount = amount; }
    public long getTimestamp() { return timestamp; }
    public void setTimestamp(long timestamp) { this.timestamp = timestamp; }
}
