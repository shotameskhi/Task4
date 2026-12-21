package com.example.homework_11

import android.app.AlertDialog
import android.content.Context
import android.os.Bundle
import android.view.View
import android.view.inputmethod.InputMethodManager
import android.widget.ArrayAdapter
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.homework_11.databinding.ActivityMainBinding
import com.example.homework_11.databinding.DialogTaskBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var taskAdapter: TaskAdapter
    private var nextId = 1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        setupRecyclerView()
        setupListeners()
        updateEmptyState()
    }

    private fun setupRecyclerView() {
        taskAdapter = TaskAdapter(
            onTaskClick = { task -> showTaskDialog(task) },
            onEditClick = { task -> showTaskDialog(task) },
            onDeleteClick = { task -> showDeleteConfirmationDialog(task) },
            onCheckedChange = { task, isChecked ->
                val updatedList = taskAdapter.currentList.map {
                    if (it.id == task.id) it.copy(isCompleted = isChecked) else it
                }
                taskAdapter.submitList(updatedList) {
                    updateEmptyState()
                }
            }
        )

        binding.recyclerView.apply {
            layoutManager = LinearLayoutManager(this@MainActivity)
            adapter = taskAdapter
        }
    }

    private fun setupListeners() {
        binding.addButton.setOnClickListener {
            showTaskDialog(null)
        }
    }

    private fun showTaskDialog(taskToEdit: Task?) {
        val dialogBinding = DialogTaskBinding.inflate(layoutInflater)

        val priorities = Priority.values()
        val priorityAdapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            priorities.map { when(it) { Priority.LOW -> "დაბალი"; Priority.MEDIUM -> "საშუალო"; Priority.HIGH -> "მაღალი" } }
        )
        priorityAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        dialogBinding.spinnerPriority.adapter = priorityAdapter

        val isEdit = taskToEdit != null
        if (isEdit) {
            dialogBinding.dialogTitleTextView.text = getString(R.string.edit_task_title)
            dialogBinding.etTitle.setText(taskToEdit.title)
            dialogBinding.etCategory.setText(taskToEdit.category)
            dialogBinding.etTime.setText(taskToEdit.time)
            val spinnerPosition = priorities.indexOf(taskToEdit.priority)
            if (spinnerPosition >= 0) {
                dialogBinding.spinnerPriority.setSelection(spinnerPosition)
            }
        } else {
            dialogBinding.dialogTitleTextView.text = getString(R.string.new_task_title)
        }

        val dialog = AlertDialog.Builder(this)
            .setView(dialogBinding.root)
            .setPositiveButton(getString(R.string.save_changes)) { _, _ ->
                hideKeyboard(dialogBinding.etTitle)
                val title = dialogBinding.etTitle.text.toString().trim()
                val category = dialogBinding.etCategory.text.toString().trim()
                val time = dialogBinding.etTime.text.toString().trim()
                val priority = priorities[dialogBinding.spinnerPriority.selectedItemPosition]

                if (title.isNotEmpty()) {
                    if (!isEdit) {
                        val newTask = Task(
                            id = nextId++,
                            title = title,
                            category = category.ifEmpty { "ზოგადი" },
                            time = time.ifEmpty { "12:00" },
                            priority = priority,
                            isCompleted = false
                        )
                        val newList = taskAdapter.currentList + newTask
                        taskAdapter.submitList(newList) {
                            updateEmptyState()
                        }
                    } else {
                        val updatedTask = taskToEdit!!.copy(
                            title = title,
                            category = category.ifEmpty { taskToEdit.category },
                            time = time.ifEmpty { taskToEdit.time },
                            priority = priority
                        )
                        val newList = taskAdapter.currentList.map {
                            if (it.id == updatedTask.id) updatedTask else it
                        }
                        taskAdapter.submitList(newList) {
                            updateEmptyState()
                        }
                    }
                }
            }
            .setNegativeButton(getString(R.string.cancel)) { _, _ ->
                hideKeyboard(dialogBinding.etTitle)
            }
            .create()

        dialog.show()
    }

    private fun hideKeyboard(view: View) {
        val imm = getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager
        imm.hideSoftInputFromWindow(view.windowToken, 0)
    }

    private fun showDeleteConfirmationDialog(task: Task) {
        AlertDialog.Builder(this)
            .setTitle(getString(R.string.delete_task_title))
            .setMessage(getString(R.string.delete_task_message))
            .setPositiveButton(getString(R.string.delete)) { _, _ ->
                val newList = taskAdapter.currentList.filter { it.id != task.id }
                taskAdapter.submitList(newList) {
                    updateEmptyState()
                }
            }
            .setNegativeButton(getString(R.string.cancel), null)
            .show()
    }

    private fun updateEmptyState() {
        val list = taskAdapter.currentList
        val isEmpty = list.isEmpty()
        if (isEmpty) {
            binding.recyclerView.visibility = View.GONE
            binding.emptyTextView.visibility = View.VISIBLE
        } else {
            binding.recyclerView.visibility = View.VISIBLE
            binding.emptyTextView.visibility = View.GONE
        }

        val pendingCount = list.count { !it.isCompleted }
        binding.countTextView.text = getString(R.string.pending_tasks_count, pendingCount)
    }
}
