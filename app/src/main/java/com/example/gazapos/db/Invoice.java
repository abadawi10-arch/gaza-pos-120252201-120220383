package com.example.gazapos.db;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(
        tableName = "invoices",
        foreignKeys = @ForeignKey(
                entity = Customer.class,
                parentColumns = "id",
                childColumns = "customerId",
                onDelete = ForeignKey.SET_NULL
        )
)
public class Invoice {

    @PrimaryKey(autoGenerate = true)
    public int id;

    public Integer customerId;

    @NonNull
    public String number;

    public long dateTime;
    public double subtotal;
    public double discount;
    public double total;

    @NonNull
    public String paymentMethod;

    @NonNull
    public String status;

    public Invoice(Integer customerId, @NonNull String number, long dateTime,
                   double subtotal, double discount, double total,
                   @NonNull String paymentMethod, @NonNull String status) {
        this.customerId = customerId;
        this.number = number;
        this.dateTime = dateTime;
        this.subtotal = subtotal;
        this.discount = discount;
        this.total = total;
        this.paymentMethod = paymentMethod;
        this.status = status;
    }
}