package com.example.gorevyonetimi.ui

import android.content.Intent
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.gorevyonetimi.R
import com.example.gorevyonetimi.data.AppDatabase
import com.example.gorevyonetimi.databinding.ActivityMainBinding
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var db: AppDatabase
    private lateinit var adapter: TasksAdapter
    private var isShowingCompleted = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        db = (application as com.example.gorevyonetimi.GorevYonetimiApp).db

        setupRecyclerView()
        setupFab()
        setupTabs()
        setupSwipeActions()
        observeTasks()
    }

    private fun setupRecyclerView() {
        adapter = TasksAdapter(this)
        binding.rvTasks.layoutManager = LinearLayoutManager(this)
        binding.rvTasks.adapter = adapter
    }

    private fun setupFab() {
        binding.fabAddTask.setOnClickListener {
            startActivity(Intent(this, AddTaskActivity::class.java))
        }
    }

    private fun setupTabs() {
        binding.tabLayout.addOnTabSelectedListener(object : com.google.android.material.tabs.TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: com.google.android.material.tabs.TabLayout.Tab?) {
                when (tab?.position) {
                    0 -> {
                        isShowingCompleted = false
                        observeTasks(false)
                    }
                    1 -> {
                        isShowingCompleted = true
                        observeTasks(true)
                    }
                }
            }

            override fun onTabUnselected(tab: com.google.android.material.tabs.TabLayout.Tab?) {}
            override fun onTabReselected(tab: com.google.android.material.tabs.TabLayout.Tab?) {}
        })
    }

    private fun setupSwipeActions() {
        val itemTouchHelper = ItemTouchHelper(object : ItemTouchHelper.SimpleCallback(
            0, ItemTouchHelper.LEFT
        ) {
            override fun onMove(
                recyclerView: RecyclerView,
                viewHolder: RecyclerView.ViewHolder,
                target: RecyclerView.ViewHolder
            ): Boolean = false

            override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) {
                val position = viewHolder.adapterPosition
                
                if (position == RecyclerView.NO_POSITION || position >= adapter.currentList.size) {
                    return
                }
                
                val task = adapter.currentList[position]

                if (isShowingCompleted) {
                    // Delete completed task
                    AlertDialog.Builder(this@MainActivity)
                        .setTitle("Görevi Sil")
                        .setMessage("Bu görevi kalıcı olarak silmek istediğinize emin misiniz?")
                        .setPositiveButton("Sil") { _, _ ->
                            lifecycleScope.launch {
                                db.taskDao().deleteTask(task)
                            }
                        }
                        .setNegativeButton("İptal") { _, _ ->
                            adapter.notifyItemChanged(position)
                        }
                        .setOnCancelListener {
                            adapter.notifyItemChanged(position)
                        }
                        .show()
                } else {
                    // Restore item for open tasks
                    adapter.notifyItemChanged(position)
                }
            }

            override fun onChildDraw(
                c: Canvas,
                recyclerView: RecyclerView,
                viewHolder: RecyclerView.ViewHolder,
                dX: Float,
                dY: Float,
                actionState: Int,
                isCurrentlyActive: Boolean
            ) {
                if (actionState == ItemTouchHelper.ACTION_STATE_SWIPE && isShowingCompleted) {
                    val itemView = viewHolder.itemView
                    val background = ColorDrawable(Color.parseColor("#F44336"))
                    val deleteIcon = ContextCompat.getDrawable(this@MainActivity, android.R.drawable.ic_menu_delete)

                    background.setBounds(
                        itemView.right + dX.toInt(),
                        itemView.top,
                        itemView.right,
                        itemView.bottom
                    )
                    background.draw(c)

                    deleteIcon?.let {
                        val iconMargin = (itemView.height - it.intrinsicHeight) / 2
                        val iconTop = itemView.top + iconMargin
                        val iconBottom = iconTop + it.intrinsicHeight
                        val iconLeft = itemView.right - iconMargin - it.intrinsicWidth
                        val iconRight = itemView.right - iconMargin

                        it.setBounds(iconLeft, iconTop, iconRight, iconBottom)
                        it.setTint(Color.WHITE)
                        it.draw(c)
                    }
                }

                super.onChildDraw(c, recyclerView, viewHolder, dX, dY, actionState, isCurrentlyActive)
            }

            override fun getSwipeDirs(recyclerView: RecyclerView, viewHolder: RecyclerView.ViewHolder): Int {
                return if (isShowingCompleted) {
                    ItemTouchHelper.LEFT
                } else {
                    0 // Disable swipe for open tasks
                }
            }
        })

        itemTouchHelper.attachToRecyclerView(binding.rvTasks)
    }

    private fun observeTasks(showCompleted: Boolean = false) {
        lifecycleScope.launch {
            if (showCompleted) {
                db.taskDao().getAllTasks().collect { allTasks ->
                    val completedTasks = allTasks.filter { it.isCompleted }
                    adapter.submitList(completedTasks)
                    binding.tvOpenTaskCount.text = "Tamamlanan Görevler: ${completedTasks.size}"
                }
            } else {
                db.taskDao().getOpenTasks().collect { tasks ->
                    adapter.submitList(tasks)
                    binding.tvOpenTaskCount.text = "Açık Görevler: ${tasks.size}"
                }
            }
        }
    }

    override fun onCreateOptionsMenu(menu: android.view.Menu?): Boolean {
        menuInflater.inflate(R.menu.menu_main, menu)
        return true
    }

    override fun onOptionsItemSelected(item: android.view.MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_export_active -> {
                exportTasks(false)
                true
            }
            R.id.action_export_completed -> {
                exportTasks(true)
                true
            }
            R.id.action_logout -> {
                logout()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    private fun logout() {
        getSharedPreferences("GorevYonetimiPrefs", android.content.Context.MODE_PRIVATE)
            .edit()
            .remove("is_logged_in")
            .apply()
        
        startActivity(Intent(this, LoginActivity::class.java))
        finish()
    }

    private fun exportTasks(isCompleted: Boolean) {
        lifecycleScope.launch {
            val tasks = if (isCompleted) {
                db.taskDao().getAllTasks().first().filter { it.isCompleted }
            } else {
                db.taskDao().getOpenTasks().first()
            }

            if (tasks.isEmpty()) {
                android.widget.Toast.makeText(this@MainActivity, "Dışa aktarılacak görev yok", android.widget.Toast.LENGTH_SHORT).show()
                return@launch
            }

            exportTasksToCsv(tasks, isCompleted)
        }
    }

    private fun exportTasksToCsv(tasks: List<com.example.gorevyonetimi.data.Task>, isCompleted: Boolean) {
        val fileName = if (isCompleted) "tamamlanan_gorevler_${System.currentTimeMillis()}.csv" else "aktif_gorevler_${System.currentTimeMillis()}.csv"
        
        val csvHeader = "ID,Başlık,Açıklama,Tarih,Önem,Tamamlandı mı\n"
        val csvContent = StringBuilder(csvHeader)
        val sdf = java.text.SimpleDateFormat("dd/MM/yyyy HH:mm", java.util.Locale.getDefault())

        tasks.forEach { task ->
            val dateStr = sdf.format(java.util.Date(task.date))
            val importanceStr = when(task.importance) {
                3 -> "Yüksek"
                2 -> "Orta"
                else -> "Düşük"
            }
            // Escape quotes and handle commas in content
            val title = task.title.replace("\"", "\"\"")
            val desc = task.description.replace("\"", "\"\"")
            
            csvContent.append("${task.id},\"$title\",\"$desc\",$dateStr,$importanceStr,${task.isCompleted}\n")
        }

        try {
            val path = android.os.Environment.getExternalStoragePublicDirectory(android.os.Environment.DIRECTORY_DOWNLOADS)
            val file = java.io.File(path, fileName)
            file.writeText(csvContent.toString())
            
            android.widget.Toast.makeText(this, "Dosya indirilenlere kaydedildi: $fileName", android.widget.Toast.LENGTH_LONG).show()
        } catch (e: Exception) {
            e.printStackTrace()
            android.widget.Toast.makeText(this, "Dışa aktarma hatası: ${e.message}", android.widget.Toast.LENGTH_LONG).show()
        }
    }

    override fun onResume() {
        super.onResume()
    }
}
