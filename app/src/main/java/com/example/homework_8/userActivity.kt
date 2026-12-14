package com.example.homework_8

import android.content.Intent
import android.os.Bundle
import android.util.Patterns
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.homework_8.databinding.ActivityUserBinding
import java.util.UUID

class UserActivity : AppCompatActivity() {

    private lateinit var binding: ActivityUserBinding
    private var currentUser: User? = null
    private var mode: UserMode = UserMode.ADD
    private var activeUsers: ArrayList<User> = arrayListOf()

    companion object {
        const val EXTRA_MODE = "EXTRA_MODE"
        const val EXTRA_USER = "EXTRA_USER"
        const val EXTRA_ACTIVE_USERS = "EXTRA_ACTIVE_USERS"
        const val EXTRA_RESULT_USER = "EXTRA_RESULT_USER"
        const val EXTRA_RESULT_MODE = "EXTRA_RESULT_MODE"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityUserBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        mode = intent.getSerializableExtraCompat<UserMode>(EXTRA_MODE) ?: UserMode.ADD
        currentUser = intent.getSerializableExtraCompat<User>(EXTRA_USER)
        activeUsers = intent.getSerializableExtraCompat<ArrayList<User>>(EXTRA_ACTIVE_USERS) ?: arrayListOf()

        // Set Title & Pre-fill fields based on Mode
        if (mode == UserMode.EDIT) {
            binding.titleTextView.setText(R.string.edit_title)
            if (currentUser != null) {
                binding.nameEditText.setText(currentUser?.name)
                binding.lastNameEditText.setText(currentUser?.lastName)
                binding.emailEditText.setText(currentUser?.email)
                binding.ageEditText.setText(currentUser?.age?.toString())
            }
        } else {
            binding.titleTextView.setText(R.string.add_title)
        }

        binding.saveButton.setOnClickListener { saveUser() }
        binding.cancelButton.setOnClickListener {
            setResult(RESULT_CANCELED)
            finish()
        }
    }

    private fun saveUser() {
        val name = binding.nameEditText.text.toString().trim()
        val lastName = binding.lastNameEditText.text.toString().trim()
        val email = binding.emailEditText.text.toString().trim()
        val ageString = binding.ageEditText.text.toString().trim()

        // 1. ოთხივე ველი სავალდებულოა
        if (name.isEmpty() || lastName.isEmpty() || email.isEmpty() || ageString.isEmpty()) {
            Toast.makeText(this, R.string.fill_all_fields, Toast.LENGTH_SHORT).show()
            return
        }

        // 2. ელფოსტა სწორად უნდა იყოს ფორმატირებული
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            Toast.makeText(this, R.string.invalid_email_format, Toast.LENGTH_SHORT).show()
            return
        }

        // 3. ასაკი უნდა იყოს მთელი რიცხვი 18-დან 100-ის ჩათვლით
        val age = ageString.toIntOrNull()
        if (age == null || age !in 18..100) {
            Toast.makeText(this, R.string.invalid_age_range, Toast.LENGTH_SHORT).show()
            return
        }

        // 4. ელფოსტა სხვა აქტიურ მომხმარებელს არ უნდა ეკუთვნოდეს
        val emailExists = if (mode == UserMode.EDIT && currentUser != null) {
            activeUsers.any { it.email.equals(email, ignoreCase = true) && it.id != currentUser?.id }
        } else {
            activeUsers.any { it.email.equals(email, ignoreCase = true) }
        }

        if (emailExists) {
            Toast.makeText(this, R.string.email_already_exists, Toast.LENGTH_SHORT).show()
            return
        }

        val userId = if (mode == UserMode.EDIT && currentUser != null) currentUser!!.id else UUID.randomUUID().toString()

        val user = User(
            id = userId,
            name = name,
            lastName = lastName,
            email = email,
            age = age
        )

        val resultIntent = Intent().apply {
            putExtra(EXTRA_RESULT_USER, user)
            putExtra(EXTRA_RESULT_MODE, mode)
        }

        setResult(RESULT_OK, resultIntent)
        finish()
    }
}