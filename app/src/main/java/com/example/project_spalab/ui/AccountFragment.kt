package com.example.project_spalab.ui

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.project_spalab.MainActivity
import com.example.project_spalab.R
import com.example.project_spalab.SpaLabApplication
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class AccountFragment : Fragment() {

    private var currentUser: com.example.project_spalab.data.entity.User? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_account, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val tvName = view.findViewById<TextView>(R.id.tv_account_name)
        val tvEmail = view.findViewById<TextView>(R.id.tv_account_email)
        val btnManagement = view.findViewById<Button>(R.id.btn_management)
        val btnLogout = view.findViewById<Button>(R.id.btn_logout)
        val btnLogin = view.findViewById<Button>(R.id.btn_login_account)
        val btnRegister = view.findViewById<Button>(R.id.btn_register_account)
        val authActions = view.findViewById<LinearLayout>(R.id.layout_auth_actions)

        fun openLogin() {
            val intent = Intent(requireActivity(), LoginActivity::class.java)
            startActivity(intent)
        }

        fun openRegister() {
            val intent = Intent(requireActivity(), RegisterActivity::class.java)
            startActivity(intent)
        }

        fun requireLogin() {
            Toast.makeText(context, "Vui lòng đăng nhập để tiếp tục", Toast.LENGTH_SHORT).show()
            openLogin()
        }

        fun renderUserState() {
            currentUser?.let { user ->
                tvName.text = user.fullName
                tvEmail.text = user.email
                authActions.visibility = View.GONE
                btnLogout.visibility = View.VISIBLE
                btnManagement.visibility = if (user.isAdmin) View.VISIBLE else View.GONE
            } ?: run {
                tvName.text = "Người dùng"
                tvEmail.text = "email@example.com"
                authActions.visibility = View.VISIBLE
                btnLogout.visibility = View.GONE
                btnManagement.visibility = View.GONE
            }
        }

        btnLogin.setOnClickListener { openLogin() }
        btnRegister.setOnClickListener { openRegister() }

        btnLogout.setOnClickListener {
            AlertDialog.Builder(requireContext())
                .setTitle("Đăng xuất")
                .setMessage("Bạn có chắc chắn muốn đăng xuất?")
                .setPositiveButton("Đăng xuất") { _, _ ->
                    (activity as? MainActivity)?.logout()
                }
                .setNegativeButton("Hủy", null)
                .show()
        }

        btnManagement.setOnClickListener {
            if (currentUser?.isAdmin == true) {
                (activity as? MainActivity)?.navigateToAdminManagement()
            } else {
                requireLogin()
            }
        }

        view.findViewById<LinearLayout>(R.id.btn_order_history).setOnClickListener {
            if (currentUser != null) {
                (activity as? MainActivity)?.navigateToOrderHistory()
            } else {
                requireLogin()
            }
        }

        view.findViewById<LinearLayout>(R.id.btn_account_info).setOnClickListener {
            if (currentUser != null) {
                AlertDialog.Builder(requireContext())
                    .setTitle("Thông tin tài khoản")
                    .setMessage("Họ tên: ${currentUser!!.fullName}\nEmail: ${currentUser!!.email}")
                    .setPositiveButton("Đóng", null)
                    .show()
            } else {
                requireLogin()
            }
        }

        view.findViewById<LinearLayout>(R.id.btn_wishlist).setOnClickListener {
            if (currentUser != null) {
                Toast.makeText(context, "Tính năng đang phát triển", Toast.LENGTH_SHORT).show()
            } else {
                requireLogin()
            }
        }

        view.findViewById<LinearLayout>(R.id.btn_support).setOnClickListener {
            Toast.makeText(context, "Liên hệ: support@spalab.com", Toast.LENGTH_SHORT).show()
        }

        view.findViewById<LinearLayout>(R.id.btn_about).setOnClickListener {
            AlertDialog.Builder(requireContext())
                .setTitle("Về ứng dụng")
                .setMessage("SpaLab v1.0.0\nỨng dụng mua sắm sản phẩm spa & làm đẹp")
                .setPositiveButton("Đóng", null)
                .show()
        }

        viewLifecycleOwner.lifecycleScope.launch {
            currentUser = try {
                val app = requireActivity().application as SpaLabApplication
                withContext(Dispatchers.IO) {
                    app.userRepository.getLoggedInUser()
                }
            } catch (_: Exception) {
                null
            }
            renderUserState()
        }
    }
}
