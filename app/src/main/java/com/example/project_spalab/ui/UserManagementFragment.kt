package com.example.project_spalab.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.project_spalab.R
import com.example.project_spalab.data.entity.User
import com.example.project_spalab.viewmodel.UserViewModel

class UserManagementFragment : Fragment() {

    private lateinit var viewModel: UserViewModel
    private lateinit var adapter: UserAdminAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_admin_list_management, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewModel = ViewModelProvider(this)[UserViewModel::class.java]

        view.findViewById<TextView>(R.id.txt_title).text = "Quản lý người dùng"
        view.findViewById<TextView>(R.id.txt_subtitle).text = "Danh sách tài khoản hệ thống"
        view.findViewById<Button>(R.id.btn_add_new).text = "Thêm / Sửa người dùng"
        view.findViewById<ImageButton>(R.id.btn_back_admin).setOnClickListener {
            parentFragmentManager.popBackStack()
        }
        view.findViewById<Button>(R.id.btn_add_new).setOnClickListener {
            showUserDialog()
        }

        val rv = view.findViewById<RecyclerView>(R.id.rv_admin_list)
        rv.layoutManager = LinearLayoutManager(context)
        adapter = UserAdminAdapter(
            onEdit = { user -> showUserDialog(user) },
            onDelete = { user ->
                AlertDialog.Builder(requireContext())
                    .setTitle("Xóa người dùng")
                    .setMessage("Xóa tài khoản '${user.fullName}'?")
                    .setPositiveButton("Xóa") { _, _ -> viewModel.deleteUser(user) }
                    .setNegativeButton("Hủy", null)
                    .show()
            }
        )
        rv.adapter = adapter

        viewModel.allUsers.observe(viewLifecycleOwner) { users ->
            adapter.submitList(users)
        }
    }

    private fun showUserDialog(user: User? = null) {
        val dialogView = layoutInflater.inflate(R.layout.dialog_user_form, null)
        val etName = dialogView.findViewById<EditText>(R.id.et_user_name)
        val etEmail = dialogView.findViewById<EditText>(R.id.et_user_email)
        val etPhone = dialogView.findViewById<EditText>(R.id.et_user_phone)
        val etPassword = dialogView.findViewById<EditText>(R.id.et_user_password)
        val etRole = dialogView.findViewById<EditText>(R.id.et_user_role)

        if (user != null) {
            etName.setText(user.fullName)
            etEmail.setText(user.email)
            etPhone.setText(user.phone)
            etPassword.setText(user.password)
            etRole.setText(user.role)
        }

        AlertDialog.Builder(requireContext())
            .setTitle(if (user == null) "Thêm người dùng" else "Sửa người dùng")
            .setView(dialogView)
            .setPositiveButton("Lưu") { _, _ ->
                val name = etName.text.toString().trim()
                val email = etEmail.text.toString().trim()
                val phone = etPhone.text.toString().trim()
                val password = etPassword.text.toString().trim()
                val role = etRole.text.toString().trim().ifEmpty { "user" }

                if (name.isNotEmpty() && email.isNotEmpty() && password.isNotEmpty()) {
                    val item = User(
                        id = user?.id ?: 0,
                        fullName = name,
                        email = email,
                        password = password,
                        phone = phone,
                        role = role,
                        isLoggedIn = user?.isLoggedIn ?: false,
                        createdAt = user?.createdAt ?: System.currentTimeMillis()
                    )
                    viewModel.updateUser(item)
                }
            }
            .setNegativeButton("Hủy", null)
            .show()
    }
}
