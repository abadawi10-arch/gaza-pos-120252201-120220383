package com.example.gazapos.db;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import java.util.List;

@Dao
public interface PaymentDao {
    @Insert
    long insert(Payment payment);

    @Delete
    void delete(Payment payment);

    @Query("SELECT * FROM payments ORDER BY dateTime DESC")
    List<Payment> getAll();

    @Query("SELECT * FROM payments WHERE customerId = :customerId ORDER BY dateTime DESC")
    List<Payment> getByCustomer(int customerId);
}