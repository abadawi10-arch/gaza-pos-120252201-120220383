package com.example.gazapos.db;

import android.content.Context;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Database(
        entities = {
                Category.class,
                Product.class,
                Customer.class,
                Invoice.class,
                InvoiceItem.class,
                Payment.class,
                StockMovement.class
        },
        version = 1,
        exportSchema = false
)
public abstract class AppDatabase extends RoomDatabase {

    // اسم ملف الداتابيس (نفس الاسم القديم بالظبط)
    public static final String DB_NAME = "gaza_pos_db";

    private static volatile AppDatabase INSTANCE;

    private static final int NUMBER_OF_THREADS = 4;
    public static final ExecutorService databaseWriteExecutor =
            Executors.newFixedThreadPool(NUMBER_OF_THREADS);

    public abstract CategoryDao categoryDao();
    public abstract ProductDao productDao();
    public abstract CustomerDao customerDao();
    public abstract InvoiceDao invoiceDao();
    public abstract InvoiceItemDao invoiceItemDao();
    public abstract PaymentDao paymentDao();
    public abstract StockMovementDao stockMovementDao();

    public static AppDatabase getInstance(Context context) {
        if (INSTANCE == null) {
            synchronized (AppDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(
                            context.getApplicationContext(),
                            AppDatabase.class,
                            DB_NAME
                    ).build();
                }
            }
        }
        return INSTANCE;
    }

    // يسكّر الداتابيس (بنستخدمها قبل استعادة النسخة الاحتياطية)
    public static void closeInstance() {
        synchronized (AppDatabase.class) {
            if (INSTANCE != null) {
                if (INSTANCE.isOpen()) {
                    INSTANCE.close();
                }
                INSTANCE = null;
            }
        }
    }
}