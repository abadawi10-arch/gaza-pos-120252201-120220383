package com.example.gazapos.db;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.ForeignKey;

import androidx.room.PrimaryKey;

@Entity(
        tableName = "stock_movements",
        foreignKeys = @ForeignKey(
                entity = Product.class,
                parentColumns = "id",
                childColumns = "productId",
                onDelete = ForeignKey.CASCADE
        )
)
public class StockMovement {

    @PrimaryKey(autoGenerate = true)
    public int id;

    public int productId;
    public double change;

    @NonNull
    public String reason;

    public long dateTime;

    public StockMovement(int productId, double change, @NonNull String reason, long dateTime) {
        this.productId = productId;
        this.change = change;
        this.reason = reason;
        this.dateTime = dateTime;
    }
}