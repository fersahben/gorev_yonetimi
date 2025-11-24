package com.example.gorevyonetimi.ui

import android.app.DatePickerDialog
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.room.Room
import com.example.gorevyonetimi.R
import com.example.gorevyonetimi.data.AppDatabase
import com.example.gorevyonetimi.data.Task
import com.example.gorevyonetimi.databinding.ActivityAddTaskBinding
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class AddTaskActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAddTaskBinding
    private var selectedDate: Long = System.currentTimeMillis()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddTaskBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupDatePicker()
        setupSaveButton()
    }

    private fun setupDatePicker() {
        val calendar = Calendar.getInstance()
        
        binding.btnPickDate.setOnClickListener {
            DatePickerDialog(
                this,
                { _, year, month, dayOfMonth ->
                    calendar.set(year, month, dayOfMonth)
                    selectedDate = calendar.timeInMillis
                    updateDateText()
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
            ).show()
        }
        updateDateText()
    }

    private fun updateDateText() {
        val sdf = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
        binding.tvSelectedDate.text = sdf.format(selectedDate)
    }

    private fun setupSaveButton() {
        binding.btnSave.setOnClickListener {
            val title = binding.etTitle.text.toString()
            val desc = binding.etDesc.text.toString()
            
            if (title.isEmpty()) {
                Toast.makeText(this, "Başlık giriniz", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val importance = when (binding.rgImportance.checkedRadioButtonId) {
                R.id.rbHigh -> 3
                R.id.rbMedium -> 2
                else -> 1
            }

            val task = Task(
                title = title,
                description = desc,
                date = selectedDate,
                importance = importance
            )

            saveTask(task)
        }
    }

    private fun saveTask(task: Task) {
        val db = (application as com.example.gorevyonetimi.GorevYonetimiApp).db

        lifecycleScope.launch {
            db.taskDao().insertTask(task)
            finish()
        }
    }
}
