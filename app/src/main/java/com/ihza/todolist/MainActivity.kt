package com.ihza.todolist

import android.app.DatePickerDialog
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.firebase.database.*
import com.ihza.todolist.databinding.ActivityMainBinding
import java.util.Calendar

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var db: DatabaseReference
    private val taskList = mutableListOf<Task>()
    private lateinit var adapter: TaskAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Firebase reference
        db = FirebaseDatabase.getInstance().getReference("tasks")

        // Setup adapter
        adapter = TaskAdapter(
            tasks = taskList,
            onChecked = { updateTask(it) },
            onDelete = { deleteTask(it) },
            onEdit = { openEditDialog(it) }
        )

        // RecyclerView
        binding.rvTasks.layoutManager = androidx.recyclerview.widget.LinearLayoutManager(this)
        binding.rvTasks.adapter = adapter

        // Floating Button → buka dialog tambah
        binding.fabAdd.setOnClickListener {
            openAddDialog()
        }

        // Load data dari Firebase
        getTasks()
    }

    // ======================================================================
    // DIALOG TAMBAH DATA
    // ======================================================================
    private fun openAddDialog() {
        val dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_add_task, null)

        val etTitle = dialogView.findViewById<EditText>(R.id.etTitle)
        val etDesc = dialogView.findViewById<EditText>(R.id.etDesc)
        val etDeadline = dialogView.findViewById<EditText>(R.id.etDeadline)
        val btnCalendar = dialogView.findViewById<ImageView>(R.id.btnCalendar)
        val btnCancel = dialogView.findViewById<TextView>(R.id.btnCancel)
        val btnSave = dialogView.findViewById<TextView>(R.id.btnSave)

        val dialog = MaterialAlertDialogBuilder(this)
            .setView(dialogView)
            .setCancelable(true)
            .create()

        // Event buka datepicker
        btnCalendar.setOnClickListener {
            showDatePicker(etDeadline)
        }

        btnCancel.setOnClickListener {
            dialog.dismiss()
        }

        btnSave.setOnClickListener {

            val title = etTitle.text.toString().trim()
            val desc = etDesc.text.toString().trim()
            val deadline = etDeadline.text.toString().trim()

            if (title.isEmpty()) {
                etTitle.error = "Judul tidak boleh kosong"
                return@setOnClickListener
            }

            val id = db.push().key ?: return@setOnClickListener
            val task = Task(id, title, desc, deadline, false)

            db.child(id).setValue(task)
            dialog.dismiss()
        }

        dialog.show()
    }

    // ======================================================================
    // DIALOG EDIT DATA
    // ======================================================================
    private fun openEditDialog(task: Task) {
        val dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_add_task, null)

        val etTitle = dialogView.findViewById<EditText>(R.id.etTitle)
        val etDesc = dialogView.findViewById<EditText>(R.id.etDesc)
        val etDeadline = dialogView.findViewById<EditText>(R.id.etDeadline)
        val btnCalendar = dialogView.findViewById<TextView>(R.id.btnCalendar)
        val btnCancel = dialogView.findViewById<TextView>(R.id.btnCancel)
        val btnSave = dialogView.findViewById<TextView>(R.id.btnSave)

        // Isi data lama
        etTitle.setText(task.title)
        etDesc.setText(task.desc)
        etDeadline.setText(task.deadline)
        btnSave.text = "Update"

        val dialog = MaterialAlertDialogBuilder(this)
            .setView(dialogView)
            .setCancelable(true)
            .create()

        btnCalendar.setOnClickListener {
            showDatePicker(etDeadline)
        }

        btnCancel.setOnClickListener {
            dialog.dismiss()
        }

        btnSave.setOnClickListener {
            val newTitle = etTitle.text.toString().trim()
            val newDesc = etDesc.text.toString().trim()
            val newDeadline = etDeadline.text.toString().trim()

            if (newTitle.isEmpty()) {
                etTitle.error = "Judul tidak boleh kosong"
                return@setOnClickListener
            }

            val updatedTask = Task(
                id = task.id,
                title = newTitle,
                desc = newDesc,
                deadline = newDeadline,
                isDone = task.isDone
            )

            db.child(task.id).setValue(updatedTask)
            dialog.dismiss()
        }

        dialog.show()
    }

    // ======================================================================
    // DATE PICKER
    // ======================================================================
    private fun showDatePicker(etDeadline: EditText) {
        val c = Calendar.getInstance()
        val year = c.get(Calendar.YEAR)
        val month = c.get(Calendar.MONTH)
        val day = c.get(Calendar.DAY_OF_MONTH)

        val dp = DatePickerDialog(this, { _, y, m, d ->
            val fixedMonth = m + 1
            etDeadline.setText("$d-$fixedMonth-$y")
        }, year, month, day)

        dp.show()
    }

    // ======================================================================
    // UPDATE TASK (CEKLIS BERUBAH)
    // ======================================================================
    private fun updateTask(task: Task) {
        db.child(task.id).setValue(task)
    }

    // ======================================================================
    // DELETE TASK
    // ======================================================================
    private fun deleteTask(task: Task) {
        db.child(task.id).removeValue()
    }

    // ======================================================================
    // GET DATA REALTIME + SORTING
    // ======================================================================
    private fun getTasks() {
        db.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {

                taskList.clear()

                for (child in snapshot.children) {
                    val task = child.getValue(Task::class.java)
                    if (task != null) taskList.add(task)
                }

                // Sorting:
                // 1. yang belum selesai (isDone = false) → naik ke atas
                // 2. yang selesai → pindah paling bawah
                val sortedList = taskList.sortedWith(
                    compareBy<Task> { it.isDone }.thenBy { it.title }
                )

                adapter.updateList(sortedList)

                // Empty state
                binding.emptyLayout.visibility =
                    if (taskList.isEmpty()) View.VISIBLE else View.GONE
            }

            override fun onCancelled(error: DatabaseError) {}
        })
    }
}
