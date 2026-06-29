package com.example.project_spalab

import android.content.Intent
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.fragment.app.Fragment
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.example.project_spalab.ui.CartFragment
import com.example.project_spalab.ui.CategoryFragment
import com.example.project_spalab.ui.CheckoutFragment
import com.example.project_spalab.ui.HomeFragment
import com.example.project_spalab.ui.AccountFragment
import com.example.project_spalab.ui.LoginActivity
import com.example.project_spalab.ui.AdminManagementFragment
import com.example.project_spalab.ui.OrderHistoryFragment
import com.example.project_spalab.ui.OrderSuccessFragment
import com.example.project_spalab.ui.ServiceDetailFragment
import com.example.project_spalab.ui.ServiceFragment
import com.example.project_spalab.SpaLabApplication
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        loadFragment(HomeFragment())

        val bottomNav = findViewById<BottomNavigationView>(R.id.bottom_navigation)
        bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_shop     -> loadFragment(HomeFragment())
                R.id.nav_service  -> loadFragment(ServiceFragment())
                R.id.nav_category -> loadFragment(CategoryFragment())
                R.id.nav_cart     -> loadFragment(CartFragment())
                R.id.nav_account  -> loadFragment(AccountFragment())
            }
            true
        }
    }

    fun navigateToCategory() {
        val bottomNav = findViewById<BottomNavigationView>(R.id.bottom_navigation)
        bottomNav.selectedItemId = R.id.nav_category
    }

    fun navigateToShop() {
        val bottomNav = findViewById<BottomNavigationView>(R.id.bottom_navigation)
        bottomNav.selectedItemId = R.id.nav_shop
    }

    fun navigateToCart() {
        val bottomNav = findViewById<BottomNavigationView>(R.id.bottom_navigation)
        bottomNav.selectedItemId = R.id.nav_cart
    }

    fun navigateToDetail(item: com.example.project_spalab.ui.ProductItem) {
        val detailFragment = com.example.project_spalab.ui.ProductDetailFragment.newInstance(item)
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, detailFragment)
            .addToBackStack(null)
            .commit()
    }

    fun navigateToServiceDetail(serviceId: Long) {
        val detailFragment = ServiceDetailFragment.newInstance(serviceId)
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, detailFragment)
            .addToBackStack(null)
            .commit()
    }

    fun navigateToCheckout() {
        val checkoutFragment = CheckoutFragment()
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, checkoutFragment)
            .addToBackStack(null)
            .commit()
    }

    fun navigateToOrderSuccess(
        orderId: String,
        total: Double,
        paymentMethod: String,
        customerName: String
    ) {
        val successFragment = OrderSuccessFragment.newInstance(
            orderId, total, paymentMethod, customerName
        )
        // Clear the back stack so user can't go back to checkout
        supportFragmentManager.popBackStack(null, androidx.fragment.app.FragmentManager.POP_BACK_STACK_INCLUSIVE)
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, successFragment)
            .commit()
    }
    
    fun navigateToOrderHistory() {
        val orderHistoryFragment = OrderHistoryFragment()
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, orderHistoryFragment)
            .addToBackStack(null)
            .commit()
    }

    fun navigateToAdminManagement() {
        val adminFragment = AdminManagementFragment()
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, adminFragment)
            .addToBackStack(null)
            .commit()
    }

    fun logout() {
        val app = application as SpaLabApplication
        runBlocking {
            withContext(Dispatchers.IO) {
                app.userRepository.logout()
            }
        }
        val intent = Intent(this, LoginActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }

    private fun loadFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, fragment)
            .commit()
    }
}