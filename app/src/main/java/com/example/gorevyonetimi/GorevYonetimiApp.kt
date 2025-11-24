package com.example.gorevyonetimi

import android.app.Application
import androidx.room.Room
import com.example.gorevyonetimi.data.AppDatabase

class GorevYonetimiApp : Application() {
    lateinit var db: AppDatabase

    override fun onCreate() {
        super.onCreate()
        db = Room.databaseBuilder(
            applicationContext,
            AppDatabase::class.java, "gorev-yonetimi-db"
        ).build()
    }
}
