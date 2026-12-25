package com.example.gazapos.db;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "customers")
public class Customer {

    @PrimaryKey(autoGenerate = true)
    public int id;

    @NonNull
    public String name;

    public String phone;
    public String notes;
    public double debtBalance;
    public Long reminderDate;

    public Customer(@NonNull String name, String phone, String notes,
                    double debtBalance, Long reminderDate) {
        this.name = name;
        this.phone = phone;
        this.notes = notes;
        this.debtBalance = debtBalance;
        this.reminderDate = reminderDate;
    }
}