package com.example.project_spalab.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import com.example.project_spalab.R

class AdminManagementFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_admin_management, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        view.findViewById<TextView>(R.id.txt_admin_title).text = "Quản lý hệ thống"

        view.findViewById<com.google.android.material.card.MaterialCardView>(R.id.card_manage_categories).setOnClickListener {
            parentFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, CategoryManagementFragment())
                .addToBackStack(null)
                .commit()
        }

        view.findViewById<com.google.android.material.card.MaterialCardView>(R.id.card_manage_products).setOnClickListener {
            parentFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, ProductManagementFragment())
                .addToBackStack(null)
                .commit()
        }

        view.findViewById<com.google.android.material.card.MaterialCardView>(R.id.card_manage_services).setOnClickListener {
            parentFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, ServiceManagementFragment())
                .addToBackStack(null)
                .commit()
        }

        view.findViewById<com.google.android.material.card.MaterialCardView>(R.id.card_manage_orders).setOnClickListener {
            parentFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, OrderManagementFragment())
                .addToBackStack(null)
                .commit()
        }

        view.findViewById<com.google.android.material.card.MaterialCardView>(R.id.card_manage_users).setOnClickListener {
            parentFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, UserManagementFragment())
                .addToBackStack(null)
                .commit()
        }
    }
}
