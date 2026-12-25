package com.example.gazapos.db;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(
        tableName = "invoice_items",
        foreignKeys = {
                @ForeignKey(
                        entity = Invoice.class,
                        parentColumns = "id",
                        childColumns = "invoiceId",
                        onDelete = ForeignKey.CASCADE
                ),
                @ForeignKey(
                        entity = Product.class,
                        parentColumns = "id",
                        childColumns = "productId",
                        onDelete = ForeignKey.RESTRICT
                )
        }
)
public class InvoiceItem {

    @PrimaryKey(autoGenerate = true)
    public int id;

    public int invoiceId;
    public int productId;

    @NonNull
    public String productName;

    public double quantity;
    public double unitPrice;
    public double buyPrice;

    public InvoiceItem(int invoiceId, int productId, @NonNull String productName,
                       double quantity, double unitPrice, double buyPrice) {
        this.invoiceId = invoiceId;
        this.productId = productId;
        this.productName = productName;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
        this.buyPrice = buyPrice;
    }
}