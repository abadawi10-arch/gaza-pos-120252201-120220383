package com.example.gazapos.db;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.PrimaryKey;

@Entity(
        tableName = "payments",
        foreignKeys = {
                @ForeignKey(
                        entity = Invoice.class,
                        parentColumns = "id",
                        childColumns = "invoiceId",
                        onDelete = ForeignKey.SET_NULL
                ),
                @ForeignKey(
                        entity = Customer.class,
                        parentColumns = "id",
                        childColumns = "customerId",
                        onDelete = ForeignKey.SET_NULL
                )
        }
)
public class Payment {

    @PrimaryKey(autoGenerate = true)
    public int id;

    public Integer invoiceId;
    public Integer customerId;
    public double amount;

    @NonNull
    public String method;

    public String providerName;
    public String referenceNo;
    public long dateTime;

    @NonNull
    public String type;

    public Payment(Integer invoiceId, Integer customerId, double amount,
                   @NonNull String method, String providerName, String referenceNo,
                   long dateTime, @NonNull String type) {
        this.invoiceId = invoiceId;
        this.customerId = customerId;
        this.amount = amount;
        this.method = method;
        this.providerName = providerName;
        this.referenceNo = referenceNo;
        this.dateTime = dateTime;
        this.type = type;
    }
}