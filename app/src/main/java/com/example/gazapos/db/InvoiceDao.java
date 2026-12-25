package com.example.gazapos.db;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;
import java.util.List;

@Dao
public interface InvoiceDao {
    @Insert
    long insert(Invoice invoice);

    @Update
    void update(Invoice invoice);

    @Delete
    void delete(Invoice invoice);

    @Query("SELECT * FROM invoices ORDER BY dateTime DESC")
    List<Invoice> getAll();

    @Query("SELECT * FROM invoices WHERE customerId = :customerId ORDER BY dateTime DESC")
    List<Invoice> getByCustomer(int customerId);
}