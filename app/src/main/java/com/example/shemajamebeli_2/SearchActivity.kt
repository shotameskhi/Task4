package com.example.shemajamebeli_2

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.widget.doAfterTextChanged
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class SearchActivity : AppCompatActivity() {

    private lateinit var editTextLL: EditText
    private lateinit var resultId: TextView
    private lateinit var addUserButton: Button

    private val userList = mutableListOf(
        User(1, "გიორგი", "ბერიძე", 1724673600000L, "თბილისი, რუსთაველის 10", "giorgi@gmail.com", "პროგრამისტი"),
        User(2, "ნინო", "დოლიძე", 1700000000000L, "ქუთაისი, ჭავჭავაძის 5", "nino@gmail.com", "დიზაინერი"),
        User(3, "ლევანი", "გელაშვილი", 1650000000000L, "ბათუმი, აღმაშენებლის 12", "levani@gmail.com", "მენეჯერი")
    )

    private val dateFormat = SimpleDateFormat("dd MMM yyyy", Locale.ENGLISH)

    private val addUserLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK) {
            val data = result.data
            @Suppress("DEPRECATION")
            val newUser = data?.getSerializableExtra("EXTRA_NEW_USER") as? User
            if (newUser != null) {
                userList.add(newUser)
                performSearch(editTextLL.text.toString())
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_search)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        editTextLL = findViewById(R.id.editTextLL)
        resultId = findViewById(R.id.resultId)
        addUserButton = findViewById(R.id.addUserButton)

        resultId.text = ""

        editTextLL.doAfterTextChanged { editable ->
            performSearch(editable?.toString() ?: "")
        }

        addUserButton.setOnClickListener {
            val intent = Intent(this, AddUserActivity::class.java).apply {
                putExtra("EXTRA_SEARCH_TEXT", editTextLL.text.toString())
                putIntegerArrayListExtra("EXTRA_EXISTING_IDS", ArrayList(userList.map { it.id }))
            }
            addUserLauncher.launch(intent)
        }
    }

    private fun performSearch(text: String) {
        val query = text.trim()
        if (query.isBlank()) {
            resultId.text = ""
            addUserButton.visibility = View.GONE
            return
        }

        val lowerQuery = query.lowercase(Locale.ROOT)

        val matchedUser = userList.firstOrNull { user ->
            val idStr = user.id.toString()
            val firstName = user.firstName.lowercase(Locale.ROOT)
            val lastname = user.lastname.lowercase(Locale.ROOT)
            val fullName1 = "$firstName $lastname"
            val fullName2 = "$lastname $firstName"
            val birthdayStr = dateFormat.format(Date(user.birthday)).lowercase(Locale.ROOT)
            val address = user.address.lowercase(Locale.ROOT)
            val email = user.email.lowercase(Locale.ROOT)
            val desc = (user.desc ?: "").lowercase(Locale.ROOT)

            idStr.contains(lowerQuery) ||
                    firstName.contains(lowerQuery) ||
                    lastname.contains(lowerQuery) ||
                    fullName1.contains(lowerQuery) ||
                    fullName2.contains(lowerQuery) ||
                    birthdayStr.contains(lowerQuery) ||
                    address.contains(lowerQuery) ||
                    email.contains(lowerQuery) ||
                    desc.contains(lowerQuery)
        }

        if (matchedUser != null) {
            val formattedBirthday = dateFormat.format(Date(matchedUser.birthday))
            val details = "ID: ${matchedUser.id}\n" +
                    "სახელი: ${matchedUser.firstName}\n" +
                    "გვარი: ${matchedUser.lastname}\n" +
                    "დაბადების თარიღი: $formattedBirthday\n" +
                    "მისამართი: ${matchedUser.address}\n" +
                    "იმეილი: ${matchedUser.email}\n" +
                    "აღწერა: ${matchedUser.desc ?: "არ არის"}"
            resultId.text = details
            addUserButton.visibility = View.GONE
        } else {
            resultId.text = "User not found"
            addUserButton.text = "Add new user"
            addUserButton.visibility = View.VISIBLE
        }
    }
}
