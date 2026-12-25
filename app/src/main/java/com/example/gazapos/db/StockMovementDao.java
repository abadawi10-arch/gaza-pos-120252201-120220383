package com.example.gazapos.db;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import java.util.List;

@Dao
public interface StockMovementDao {
    @Insert
    long insert(StockMovement movement);

    @Query("SELECT * FROM stock_movements WHERE productId = :productId ORDER BY dateTime DESC")
    List<StockMovement> getByProduct(int productId);
}