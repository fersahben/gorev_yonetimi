package com.example.gorevyonetimi.ui

import android.app.DatePickerDialog
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.gorevyonetimi.R
import com.example.gorevyonetimi.data.Task
import com.example.gorevyonetimi.databinding.ActivityTaskDetailBinding
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class TaskDetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityTaskDetailBinding
    private var currentTask: Task? = null
    private var isEditMode = false
    private var selectedDate: Long = System.currentTimeMillis()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        try {
            binding = ActivityTaskDetailBinding.inflate(layoutInflater)
            setContentView(binding.root)

            val db = (application as com.example.gorevyonetimi.GorevYonetimiApp).db

            val taskId = intent.getIntExtra("TASK_ID", -1)
            if (taskId != -1) {
                loadTask(taskId, db)
            } else {
                Toast.makeText(this, "Görev bulunamadı", Toast.LENGTH_SHORT).show()
                finish()
                return
            }

            binding.fabEdit.setOnClickListener {
                toggleEditMode()
            }

            binding.fabShare.setOnClickListener {
                shareTask()
            }

            binding.fabComplete.setOnClickListener {
                if (isEditMode) {
                    saveTask(db)
                } else {
                    completeTask(db)
                }
            }

            binding.btnPickDate.setOnClickListener {
                showDatePicker()
            }
        } catch (e: Exception) {
            Toast.makeText(this, "Hata: ${e.message}", Toast.LENGTH_LONG).show()
            e.printStackTrace()
            finish()
        }
    }

    private fun loadTask(taskId: Int, db: com.example.gorevyonetimi.data.AppDatabase) {
        lifecycleScope.launch {
            try {
                val tasks = db.taskDao().getAllTasks().first()
                currentTask = tasks.find { it.id == taskId }

                currentTask?.let { task ->
                    binding.etDetailTitle.setText(task.title)
                    binding.etDetailDesc.setText(task.description)
                    selectedDate = task.date

                    val sdf = SimpleDateFormat("dd MMMM yyyy", Locale.getDefault())
                    binding.tvDetailDate.text = sdf.format(Date(task.date))

                    binding.chipImportance.text = when(task.importance) {
                        3 -> "Yüksek Önem"
                        2 -> "Orta Önem"
                        else -> "Düşük Önem"
                    }

                    when(task.importance) {
                        3 -> binding.rgImportance.check(R.id.rbHigh)
                        2 -> binding.rgImportance.check(R.id.rbMedium)
                        else -> binding.rgImportance.check(R.id.rbLow)
                    }

                    updateDateText()
                } ?: run {
                    Toast.makeText(this@TaskDetailActivity, "Görev bulunamadı", Toast.LENGTH_SHORT).show()
                    finish()
                }
            } catch (e: Exception) {
                Toast.makeText(this@TaskDetailActivity, "Yükleme hatası: ${e.message}", Toast.LENGTH_LONG).show()
                e.printStackTrace()
                finish()
            }
        }
    }

    private fun toggleEditMode() {
        isEditMode = !isEditMode

        if (isEditMode) {
            // Enable editing
            binding.etDetailTitle.isEnabled = true
            binding.etDetailDesc.isEnabled = true
            binding.etDetailTitle.setBackgroundResource(android.R.drawable.edit_text)
            binding.etDetailDesc.setBackgroundResource(android.R.drawable.edit_text)

            binding.chipImportance.visibility = View.GONE
            binding.tvDetailDate.visibility = View.GONE
            binding.rgImportance.visibility = View.VISIBLE
            binding.btnPickDate.visibility = View.VISIBLE
            binding.tvSelectedDate.visibility = View.VISIBLE

            binding.fabEdit.setImageResource(android.R.drawable.ic_menu_close_clear_cancel)
            binding.fabComplete.setImageResource(android.R.drawable.ic_menu_save)

            // Auto-append separator and date for new entry
            val currentText = binding.etDetailDesc.text.toString()
            val sdf = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
            val dateStr = sdf.format(Date())
            val appendText = "\n\n-------------------\n$dateStr: "
            
            binding.etDetailDesc.setText(currentText + appendText)
            binding.etDetailDesc.setSelection(binding.etDetailDesc.text.length)

        } else {
            // Disable editing
            binding.etDetailTitle.isEnabled = false
            binding.etDetailDesc.isEnabled = false
            binding.etDetailTitle.background = null
            binding.etDetailDesc.background = null

            binding.chipImportance.visibility = View.VISIBLE
            binding.tvDetailDate.visibility = View.VISIBLE
            binding.rgImportance.visibility = View.GONE
            binding.btnPickDate.visibility = View.GONE
            binding.tvSelectedDate.visibility = View.GONE

            binding.fabEdit.setImageResource(android.R.drawable.ic_menu_edit)
            binding.fabComplete.setImageResource(android.R.drawable.ic_menu_save)

            // Reload original data
            currentTask?.let { task ->
                binding.etDetailTitle.setText(task.title)
                binding.etDetailDesc.setText(task.description)
                selectedDate = task.date
            }
        }
    }

    private fun saveTask(db: com.example.gorevyonetimi.data.AppDatabase) {
        val title = binding.etDetailTitle.text.toString()
        val desc = binding.etDetailDesc.text.toString()

        if (title.isEmpty()) {
            Toast.makeText(this, "Başlık boş olamaz", Toast.LENGTH_SHORT).show()
            return
        }

        val importance = when(binding.rgImportance.checkedRadioButtonId) {
            R.id.rbHigh -> 3
            R.id.rbMedium -> 2
            else -> 1
        }

        currentTask?.let { task ->
            lifecycleScope.launch {
                val updatedTask = task.copy(
                    title = title,
                    description = desc,
                    date = selectedDate,
                    importance = importance
                )
                db.taskDao().updateTask(updatedTask)
                Toast.makeText(this@TaskDetailActivity, "Görev güncellendi", Toast.LENGTH_SHORT).show()
                finish()
            }
        }
    }

    private fun completeTask(db: com.example.gorevyonetimi.data.AppDatabase) {
        currentTask?.let { task ->
            lifecycleScope.launch {
                try {
                    val updatedTask = task.copy(isCompleted = true)
                    db.taskDao().updateTask(updatedTask)
                    Toast.makeText(this@TaskDetailActivity, "Görev tamamlandı", Toast.LENGTH_SHORT).show()
                    finish()
                } catch (e: Exception) {
                    Toast.makeText(this@TaskDetailActivity, "Güncelleme hatası: ${e.message}", Toast.LENGTH_LONG).show()
                    e.printStackTrace()
                }
            }
        }
    }

    private fun showDatePicker() {
        val calendar = Calendar.getInstance()
        calendar.timeInMillis = selectedDate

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

    private fun updateDateText() {
        val sdf = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
        binding.tvSelectedDate.text = sdf.format(selectedDate)
    }

    private fun shareTask() {
        currentTask?.let { task ->
            val sdf = SimpleDateFormat("dd MMMM yyyy", Locale.getDefault())
            val dateStr = sdf.format(Date(task.date))
            val importanceStr = when(task.importance) {
                3 -> "Yüksek Önem"
                2 -> "Orta Önem"
                else -> "Düşük Önem"
            }

            val shareText = """
                📋 Görev: ${task.title}
                
                📝 Açıklama: ${task.description}
                
                📅 Tarih: $dateStr
                ⭐ Önem: $importanceStr
            """.trimIndent()

            val intent = android.content.Intent(android.content.Intent.ACTION_SEND)
            intent.type = "text/plain"
            intent.setPackage("com.whatsapp")
            intent.putExtra(android.content.Intent.EXTRA_TEXT, shareText)

            try {
                startActivity(intent)
            } catch (e: Exception) {
                // WhatsApp not installed, use generic share
                val genericIntent = android.content.Intent(android.content.Intent.ACTION_SEND)
                genericIntent.type = "text/plain"
                genericIntent.putExtra(android.content.Intent.EXTRA_TEXT, shareText)
                startActivity(android.content.Intent.createChooser(genericIntent, "Görevi Paylaş"))
            }
        }
    }
}
