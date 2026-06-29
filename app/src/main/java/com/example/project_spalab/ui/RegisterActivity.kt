package com.example.project_spalab.ui

import android.content.Intent
import android.os.Bundle
import android.view.MotionEvent
import android.view.View
import android.view.inputmethod.InputMethodManager
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import com.example.project_spalab.MainActivity
import com.example.project_spalab.R
import com.example.project_spalab.viewmodel.AuthViewModel

class RegisterActivity : AppCompatActivity() {

    private lateinit var authViewModel: AuthViewModel
    private lateinit var etName: EditText
    private lateinit var etEmail: EditText
    private lateinit var etPhone: EditText
    private lateinit var etPassword: EditText
    private lateinit var etConfirmPassword: EditText
    private lateinit var btnRegister: Button
    private lateinit var tvGoLogin: TextView
    private lateinit var tvError: TextView
    private lateinit var progressBar: ProgressBar
    private lateinit var btnTogglePassword: ImageView
    private lateinit var btnToggleConfirmPassword: ImageView
    private var isPasswordVisible = false
    private var isConfirmPasswordVisible = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_register)


        authViewModel = ViewModelProvider(this)[AuthViewModel::class.java]

        etName = findViewById(R.id.et_register_name)
        etEmail = findViewById(R.id.et_register_email)
        etPhone = findViewById(R.id.et_register_phone)
        etPassword = findViewById(R.id.et_register_password)
        etConfirmPassword = findViewById(R.id.et_register_confirm_password)
        btnRegister = findViewById(R.id.btn_register)
        tvGoLogin = findViewById(R.id.tv_go_login)
        tvError = findViewById(R.id.tv_register_error)
        progressBar = findViewById(R.id.progress_register)
        btnTogglePassword = findViewById(R.id.btn_toggle_password)
        btnToggleConfirmPassword = findViewById(R.id.btn_toggle_confirm_password)

        btnTogglePassword.setOnClickListener {
            isPasswordVisible = !isPasswordVisible
            if (isPasswordVisible) {
                etPassword.transformationMethod = android.text.method.HideReturnsTransformationMethod.getInstance()
            } else {
                etPassword.transformationMethod = android.text.method.PasswordTransformationMethod.getInstance()
            }
            etPassword.setSelection(etPassword.text.length)
        }

        btnToggleConfirmPassword.setOnClickListener {
            isConfirmPasswordVisible = !isConfirmPasswordVisible
            if (isConfirmPasswordVisible) {
                etConfirmPassword.transformationMethod = android.text.method.HideReturnsTransformationMethod.getInstance()
            } else {
                etConfirmPassword.transformationMethod = android.text.method.PasswordTransformationMethod.getInstance()
            }
            etConfirmPassword.setSelection(etConfirmPassword.text.length)
        }

        btnRegister.setOnClickListener {
            val name = etName.text.toString().trim()
            val email = etEmail.text.toString().trim()
            val phone = etPhone.text.toString().trim()
            val password = etPassword.text.toString().trim()
            val confirmPassword = etConfirmPassword.text.toString().trim()

            if (name.isEmpty()) {
                showError("Vui lòng nhập họ và tên")
                return@setOnClickListener
            }
            if (email.isEmpty()) {
                showError("Vui lòng nhập email")
                return@setOnClickListener
            }
            if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                showError("Email không hợp lệ")
                return@setOnClickListener
            }
            if (phone.isEmpty()) {
                showError("Vui lòng nhập số điện thoại")
                return@setOnClickListener
            }
            if (password.isEmpty()) {
                showError("Vui lòng nhập mật khẩu")
                return@setOnClickListener
            }
            if (password.length < 6) {
                showError("Mật khẩu phải có ít nhất 6 ký tự")
                return@setOnClickListener
            }
            if (password != confirmPassword) {
                showError("Mật khẩu xác nhận không khớp")
                return@setOnClickListener
            }

            tvError.visibility = View.GONE
            authViewModel.register(name, email, password, phone)
        }

        tvGoLogin.setOnClickListener {
            finish()
        }

        authViewModel.registerResult.observe(this) { result ->
            result.onSuccess {
                Toast.makeText(this, "Đăng ký thành công!", Toast.LENGTH_SHORT).show()
                startActivity(Intent(this, MainActivity::class.java))
                finish()
            }
            result.onFailure { e ->
                showError(e.message ?: "Đăng ký thất bại")
            }
        }

        authViewModel.isLoading.observe(this) { isLoading ->
            progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
            btnRegister.isEnabled = !isLoading
        }
    }

    override fun dispatchTouchEvent(ev: MotionEvent): Boolean {
        if (ev.action == MotionEvent.ACTION_DOWN) {
            currentFocus?.let { focusedView ->
                if (focusedView is EditText) {
                    val rect = android.graphics.Rect()
                    focusedView.getGlobalVisibleRect(rect)
                    if (!rect.contains(ev.rawX.toInt(), ev.rawY.toInt())) {
                        focusedView.clearFocus()
                        val imm = getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager
                        imm.hideSoftInputFromWindow(focusedView.windowToken, 0)
                    }
                }
            }
        }
        return super.dispatchTouchEvent(ev)
    }

    private fun showError(message: String) {
        tvError.text = message
        tvError.visibility = View.VISIBLE
    }
}
