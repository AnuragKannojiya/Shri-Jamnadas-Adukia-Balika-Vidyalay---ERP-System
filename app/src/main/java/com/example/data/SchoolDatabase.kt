package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        StudentEntity::class,
        HomeworkEntity::class,
        CceMarkEntity::class,
        FeeReceiptEntity::class,
        NoticeEntity::class,
        AdmissionInquiryEntity::class,
        AuditLogEntity::class,
        LeavingCertificateEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class SchoolDatabase : RoomDatabase() {
    abstract fun schoolDao(): SchoolDao

    companion object {
        @Volatile
        private var INSTANCE: SchoolDatabase? = null

        fun getInstance(context: Context): SchoolDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    SchoolDatabase::class.java,
                    "adukia_vidyalay_db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
