package com.example.homework_8

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.homework_8.databinding.ItemUserBinding

class UserAdapter(
    private val onEditClick: (User) -> Unit,
    private val onDeleteClick: (User) -> Unit
) : ListAdapter<User, UserAdapter.UserViewHolder>(UserDiffCallback()) {

    var isActionEnabled: Boolean = true

    class UserViewHolder(val binding: ItemUserBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): UserViewHolder {
        val binding = ItemUserBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return UserViewHolder(binding)
    }

    override fun onBindViewHolder(holder: UserViewHolder, position: Int) {
        val user = getItem(position)
        val context = holder.itemView.context
        with(holder.binding) {
            userNameTextView.text = context.getString(R.string.full_name_format, user.name, user.lastName)
            userEmailTextView.text = user.email
            userAgeTextView.text = context.getString(R.string.age_format, user.age)

            if (isActionEnabled) {
                editUserButton.visibility = View.VISIBLE
                deleteUserButton.visibility = View.VISIBLE
                editUserButton.setOnClickListener { onEditClick(user) }
                deleteUserButton.setOnClickListener { onDeleteClick(user) }
            } else {
                editUserButton.visibility = View.GONE
                deleteUserButton.visibility = View.GONE
            }
        }
    }

    private class UserDiffCallback : DiffUtil.ItemCallback<User>() {
        override fun areItemsTheSame(oldItem: User, newItem: User): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: User, newItem: User): Boolean {
            return oldItem == newItem
        }
    }
}