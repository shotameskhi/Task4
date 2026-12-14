package com.example.homework_8

import android.content.Intent
import android.graphics.Typeface
import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.graphics.toColorInt
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.homework_8.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    private val activeUsers = mutableListOf<User>()
    private val deletedUsers = mutableListOf<User>()
    private val modifiedUserIds = mutableSetOf<String>()

    private var currentFilter: UserFilter = UserFilter.ACTIVE
    private lateinit var adapter: UserAdapter

    companion object {
        private const val KEY_ACTIVE_USERS = "KEY_ACTIVE_USERS"
        private const val KEY_DELETED_USERS = "KEY_DELETED_USERS"
        private const val KEY_MODIFIED_IDS = "KEY_MODIFIED_IDS"
        private const val KEY_CURRENT_FILTER = "KEY_CURRENT_FILTER"
        private const val KEY_SEARCH_QUERY = "KEY_SEARCH_QUERY"
    }

    private val userActivityResultLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK && result.data != null) {
            val returnedUser = result.data?.getSerializableExtraCompat<User>(UserActivity.EXTRA_RESULT_USER)
            val returnedMode = result.data?.getSerializableExtraCompat<UserMode>(UserActivity.EXTRA_RESULT_MODE)

            if (returnedUser != null && returnedMode != null) {
                when (returnedMode) {
                    UserMode.ADD -> {
                        activeUsers.add(returnedUser)
                        currentFilter = UserFilter.ACTIVE
                    }
                    UserMode.EDIT -> {
                        val index = activeUsers.indexOfFirst { it.id == returnedUser.id }
                        if (index != -1) {
                            activeUsers[index] = returnedUser
                        } else {
                            activeUsers.add(returnedUser)
                        }
                        modifiedUserIds.add(returnedUser.id)
                    }
                }
                updateUI()
            }
        }
    }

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

        if (savedInstanceState != null) {
            savedInstanceState.getSerializableCompat<ArrayList<User>>(KEY_ACTIVE_USERS)?.let {
                activeUsers.clear()
                activeUsers.addAll(it)
            }
            savedInstanceState.getSerializableCompat<ArrayList<User>>(KEY_DELETED_USERS)?.let {
                deletedUsers.clear()
                deletedUsers.addAll(it)
            }
            savedInstanceState.getSerializableCompat<HashSet<String>>(KEY_MODIFIED_IDS)?.let {
                modifiedUserIds.clear()
                modifiedUserIds.addAll(it)
            }
            currentFilter = savedInstanceState.getSerializableCompat<UserFilter>(KEY_CURRENT_FILTER) ?: UserFilter.ACTIVE
            val searchQuery = savedInstanceState.getString(KEY_SEARCH_QUERY, "")
            binding.searchEditText.setText(searchQuery)
        } else {
            // Initial sample user for immediate testing & layout preview
            if (activeUsers.isEmpty()) {
                activeUsers.add(
                    User(
                        name = "ნიკა",
                        lastName = "ბერიძე",
                        email = "nika@example.com",
                        age = 25
                    )
                )
            }
        }

        setupRecyclerView()
        setupListeners()
        updateUI()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putSerializable(KEY_ACTIVE_USERS, ArrayList(activeUsers))
        outState.putSerializable(KEY_DELETED_USERS, ArrayList(deletedUsers))
        outState.putSerializable(KEY_MODIFIED_IDS, HashSet(modifiedUserIds))
        outState.putSerializable(KEY_CURRENT_FILTER, currentFilter)
        outState.putString(KEY_SEARCH_QUERY, binding.searchEditText.text.toString())
    }

    private fun setupRecyclerView() {
        adapter = UserAdapter(
            onEditClick = { user -> openUserActivity(UserMode.EDIT, user) },
            onDeleteClick = { user -> deleteUser(user) }
        )
        binding.usersRecyclerView.layoutManager = LinearLayoutManager(this)
        binding.usersRecyclerView.adapter = adapter
    }

    private fun setupListeners() {
        // Card Tab click handlers
        binding.activeCardView.setOnClickListener {
            currentFilter = UserFilter.ACTIVE
            updateUI()
        }

        binding.deleteCardView.setOnClickListener {
            currentFilter = UserFilter.DELETED
            updateUI()
        }

        binding.changedCardView.setOnClickListener {
            currentFilter = UserFilter.CHANGED
            updateUI()
        }

        // Add User Button
        binding.addUserButton.setOnClickListener {
            openUserActivity(UserMode.ADD, null)
        }

        // Search Button
        binding.searchButton.setOnClickListener {
            val query = binding.searchEditText.text.toString().trim()
            if (query.isNotEmpty()) {
                val currentList = getListForFilter(currentFilter)
                val found = currentList.any { it.email.equals(query, ignoreCase = true) }
                if (!found) {
                    Toast.makeText(this, R.string.user_not_found, Toast.LENGTH_SHORT).show()
                }
            }
            updateUI()
        }
    }

    private fun deleteUser(user: User) {
        activeUsers.removeAll { it.id == user.id }
        if (deletedUsers.none { it.id == user.id }) {
            deletedUsers.add(user)
        }
        updateUI()
    }

    private fun openUserActivity(mode: UserMode, user: User?) {
        val intent = Intent(this, UserActivity::class.java).apply {
            putExtra(UserActivity.EXTRA_MODE, mode)
            putExtra(UserActivity.EXTRA_USER, user)
            putExtra(UserActivity.EXTRA_ACTIVE_USERS, ArrayList(activeUsers))
        }
        userActivityResultLauncher.launch(intent)
    }

    private fun getListForFilter(filter: UserFilter): List<User> {
        return when (filter) {
            UserFilter.ACTIVE -> activeUsers
            UserFilter.DELETED -> deletedUsers
            UserFilter.CHANGED -> {
                val allUsers = activeUsers + deletedUsers
                allUsers.filter { modifiedUserIds.contains(it.id) }.distinctBy { it.id }
            }
        }
    }

    private fun updateUI() {
        // 1. Update Counter Statistics
        binding.activeCountTextView.text = activeUsers.size.toString()
        binding.deleteCountTextView.text = deletedUsers.size.toString()
        binding.changedCountTextView.text = modifiedUserIds.size.toString()

        // 2. Update Card Stroke & Visual Highlight using KTX .toColorInt()
        val activeBlue = "#2196F3".toColorInt()
        val inactiveGray = "#D0D0D0".toColorInt()
        val activeStrokePx = (3 * resources.displayMetrics.density).toInt()
        val inactiveStrokePx = (1 * resources.displayMetrics.density).toInt()

        with(binding) {
            activeCardView.strokeColor = if (currentFilter == UserFilter.ACTIVE) activeBlue else inactiveGray
            activeCardView.strokeWidth = if (currentFilter == UserFilter.ACTIVE) activeStrokePx else inactiveStrokePx
            activeLabelTextView.setTypeface(null, if (currentFilter == UserFilter.ACTIVE) Typeface.BOLD else Typeface.NORMAL)

            deleteCardView.strokeColor = if (currentFilter == UserFilter.DELETED) activeBlue else inactiveGray
            deleteCardView.strokeWidth = if (currentFilter == UserFilter.DELETED) activeStrokePx else inactiveStrokePx
            deleteLabelTextView.setTypeface(null, if (currentFilter == UserFilter.DELETED) Typeface.BOLD else Typeface.NORMAL)

            changedCardView.strokeColor = if (currentFilter == UserFilter.CHANGED) activeBlue else inactiveGray
            changedCardView.strokeWidth = if (currentFilter == UserFilter.CHANGED) activeStrokePx else inactiveStrokePx
            changedLabelTextView.setTypeface(null, if (currentFilter == UserFilter.CHANGED) Typeface.BOLD else Typeface.NORMAL)
        }

        // 3. Update Title & Filtered List
        val filterName = when (currentFilter) {
            UserFilter.ACTIVE -> getString(R.string.active)
            UserFilter.DELETED -> getString(R.string.delete)
            UserFilter.CHANGED -> getString(R.string.changed)
        }
        binding.filterTitleTextView.text = filterName

        adapter.isActionEnabled = (currentFilter != UserFilter.DELETED)

        val fullList = getListForFilter(currentFilter)
        val query = binding.searchEditText.text.toString().trim()
        val filteredList = if (query.isEmpty()) {
            fullList
        } else {
            fullList.filter {
                it.email.contains(query, ignoreCase = true) ||
                it.name.contains(query, ignoreCase = true) ||
                it.lastName.contains(query, ignoreCase = true)
            }
        }

        adapter.submitList(filteredList.toList())
    }
}