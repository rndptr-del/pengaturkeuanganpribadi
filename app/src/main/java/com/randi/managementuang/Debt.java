package com.randi.managementuang;

public class Debt {
    private String id;
    private String title;
    private int amount;
    private long timestamp;
    private boolean isPaid;

    public Debt() {
        // Diperlukan untuk Firebase
    }

    public Debt(String id, String title, int amount, long timestamp, boolean isPaid) {
        this.id = id;
        this.title = title;
        this.amount = amount;
        this.timestamp = timestamp;
        this.isPaid = isPaid;
    }

    // Getter dan Setter
    public String getId() { return id; }
    public String getTitle() { return title; }
    public int getAmount() { return amount; }
    public long getTimestamp() { return timestamp; }
    public boolean isPaid() { return isPaid; }

    public void setId(String id) { this.id = id; }
    public void setTitle(String title) { this.title = title; }
    public void setAmount(int amount) { this.amount = amount; }
    public void setTimestamp(long timestamp) { this.timestamp = timestamp; }
    public void setPaid(boolean paid) { isPaid = paid; }
}
