package com.example.shemajamebeli_2

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class AddUserActivity : AppCompatActivity() {

    private lateinit var editTextId: EditText
    private lateinit var editTextFirstName: EditText
    private lateinit var editTextLastName: EditText
    private lateinit var editTextBirthday: EditText
    private lateinit var editTextAddress: EditText
    private lateinit var editTextEmail: EditText
    private lateinit var addButton: Button

    private var existingIds: ArrayList<Int> = arrayListOf()
    private var searchDesc: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_add_user)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        searchDesc = intent.getStringExtra("EXTRA_SEARCH_TEXT") ?: ""
        existingIds = intent.getIntegerArrayListExtra("EXTRA_EXISTING_IDS") ?: arrayListOf()

        editTextId = findViewById(R.id.editTextId)
        editTextFirstName = findViewById(R.id.editTextFirstName)
        editTextLastName = findViewById(R.id.editTextLastName)
        editTextBirthday = findViewById(R.id.editTextBirthday)
        editTextAddress = findViewById(R.id.editTextAddress)
        editTextEmail = findViewById(R.id.editTextEmail)
        addButton = findViewById(R.id.addButton)

        addButton.setOnClickListener {
            val idStr = editTextId.text.toString().trim()
            val firstName = editTextFirstName.text.toString().trim()
            val lastName = editTextLastName.text.toString().trim()
            val birthdayStr = editTextBirthday.text.toString().trim()
            val address = editTextAddress.text.toString().trim()
            val email = editTextEmail.text.toString().trim()

            if (idStr.isEmpty()) {
                editTextId.error = "ID სავალდებულოა"
                return@setOnClickListener
            }
            val id = idStr.toIntOrNull()
            if (id == null) {
                editTextId.error = "ID უნდა იყოს მთელი რიცხვი"
                return@setOnClickListener
            }
            if (existingIds.contains(id)) {
                editTextId.error = "ეს ID უკვე არსებობს"
                Toast.makeText(this, "ID უნდა იყოს უნიკალური", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (firstName.isEmpty()) {
                editTextFirstName.error = "სახელი სავალდებულოა"
                return@setOnClickListener
            }

            if (lastName.isEmpty()) {
                editTextLastName.error = "გვარი სავალდებულოა"
                return@setOnClickListener
            }

            if (birthdayStr.isEmpty()) {
                editTextBirthday.error = "დაბადების თარიღი სავალდებულოა"
                return@setOnClickListener
            }
            val birthday = birthdayStr.toLongOrNull()
            if (birthday == null) {
                editTextBirthday.error = "დაბადების თარიღი უნდა იყოს Unix timestamp მილიწამებში"
                return@setOnClickListener
            }

            if (address.isEmpty()) {
                editTextAddress.error = "მისამართი სავალდებულოა"
                return@setOnClickListener
            }

            val newUser = User(
                id = id,
                firstName = firstName,
                lastName = lastName,
                birthday = birthday,
                address = address,
                email = email,
                desc = searchDesc
            )

            val resultIntent = intent.apply {
                putExtra("EXTRA_NEW_USER", newUser)
            }
            setResult(RESULT_OK, resultIntent)
            finish()
        }
    }
}
