package com.example.project_spalab.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.project_spalab.R
import com.example.project_spalab.data.entity.Category
import com.example.project_spalab.viewmodel.CategoryViewModel

class CategoryManagementFragment : Fragment() {

    private lateinit var viewModel: CategoryViewModel
    private lateinit var adapter: CategoryAdminAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_admin_list_management, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewModel = ViewModelProvider(this)[CategoryViewModel::class.java]

        view.findViewById<TextView>(R.id.txt_title).text = "Quản lý danh mục"
        view.findViewById<Button>(R.id.btn_add_new).text = "Thêm danh mục"
        view.findViewById<ImageButton>(R.id.btn_back_admin).setOnClickListener {
            parentFragmentManager.popBackStack()
        }
        view.findViewById<Button>(R.id.btn_add_new).setOnClickListener {
            showCategoryDialog()
        }

        val rv = view.findViewById<RecyclerView>(R.id.rv_admin_list)
        rv.layoutManager = LinearLayoutManager(context)
        adapter = CategoryAdminAdapter(
            onEdit = { category -> showCategoryDialog(category) },
            onDelete = { category ->
                AlertDialog.Builder(requireContext())
                    .setTitle("Xóa danh mục")
                    .setMessage("Xóa danh mục '${category.name}'?")
                    .setPositiveButton("Xóa") { _, _ -> viewModel.deleteCategory(category) }
                    .setNegativeButton("Hủy", null)
                    .show()
            }
        )
        rv.adapter = adapter

        viewModel.allCategories.observe(viewLifecycleOwner) { categories ->
            adapter.submitList(categories)
        }
    }

    private fun showCategoryDialog(category: Category? = null) {
        val dialogView = layoutInflater.inflate(R.layout.dialog_category_form, null)
        val etName = dialogView.findViewById<EditText>(R.id.et_category_name)
        val etDescription = dialogView.findViewById<EditText>(R.id.et_category_description)
        val etImageRes = dialogView.findViewById<EditText>(R.id.et_category_image)

        if (category != null) {
            etName.setText(category.name)
            etDescription.setText(category.description ?: "")
            etImageRes.setText(category.imageRes?.toString() ?: "")
        }

        AlertDialog.Builder(requireContext())
            .setTitle(if (category == null) "Thêm danh mục" else "Sửa danh mục")
            .setView(dialogView)
            .setPositiveButton("Lưu") { _, _ ->
                val name = etName.text.toString().trim()
                val description = etDescription.text.toString().trim().ifEmpty { null }
                val imageResText = etImageRes.text.toString().trim()
                val imageRes = imageResText.toIntOrNull()

                if (name.isEmpty()) {
                    Toast.makeText(requireContext(), "Tên danh mục không được để trống", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }

                if (imageResText.isNotEmpty() && imageRes == null) {
                    Toast.makeText(requireContext(), "Image resource phải là số", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }

                val item = Category(
                    id = category?.id ?: 0,
                    name = name,
                    description = description,
                    imageRes = imageRes
                )
                if (category == null) viewModel.insertCategory(item) else viewModel.updateCategory(item)
            }
            .setNegativeButton("Hủy", null)
            .show()
    }
}
