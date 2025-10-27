package com.randi.managementuang;

import org.checkerframework.common.returnsreceiver.qual.This;

public class Transaction {
    private String id;
    private String title;
    private double amount;
    private String type;
    private  long timestamp;
    private String kategori;
    private String tanggalString;

    public Transaction() {
    }

    // Constructor lengkap
    public Transaction(String id, String title, double amount, String type, long timestamp, String kategori) {
        this.id = id;
        this.title = title;
        this.amount = amount;
        this.type = type;
        this.timestamp = timestamp;
        this.kategori = kategori;
    }

    // Getter dan Setter
    public String getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public double getAmount() {
        return amount;
    }

    public String getType() {
        return type;
    }
    public String getKategori() {
        return kategori;
    }
    public String getTanggalString() {
        return tanggalString;
    }

    public void setId(String id) {
        this.id = id;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }

    public void setType(String type) {
        this.type = type;
    }

    public long getTimestamp(){
        return timestamp;
    }

    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }
    public void setKategori(String kategori) {
        this.kategori = kategori;
    }
    public void setTanggalString(String tanggalString) {
        this.tanggalString = tanggalString;
    }
}
