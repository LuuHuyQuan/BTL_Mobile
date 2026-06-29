package com.example.project_spalab.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.project_spalab.R
import com.example.project_spalab.data.entity.Product
import com.example.project_spalab.viewmodel.CategoryViewModel
import com.example.project_spalab.viewmodel.ProductViewModel

class ProductManagementFragment : Fragment() {

    private lateinit var viewModel: ProductViewModel
    private lateinit var categoryViewModel: CategoryViewModel
    private lateinit var adapter: ProductAdminAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_admin_list_management, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewModel = ViewModelProvider(this)[ProductViewModel::class.java]
        categoryViewModel = ViewModelProvider(this)[CategoryViewModel::class.java]

        view.findViewById<TextView>(R.id.txt_title).text = "Quản lý sản phẩm"
        view.findViewById<TextView>(R.id.txt_subtitle).text = "Thêm, sửa, xóa sản phẩm theo danh mục"
        view.findViewById<Button>(R.id.btn_add_new).text = "Thêm sản phẩm"
        view.findViewById<ImageButton>(R.id.btn_back_admin).setOnClickListener {
            parentFragmentManager.popBackStack()
        }
        view.findViewById<Button>(R.id.btn_add_new).setOnClickListener {
            showProductDialog()
        }

        val rv = view.findViewById<RecyclerView>(R.id.rv_admin_list)
        rv.layoutManager = LinearLayoutManager(context)
        adapter = ProductAdminAdapter(
            onEdit = { product -> showProductDialog(product) },
            onDelete = { product ->
                AlertDialog.Builder(requireContext())
                    .setTitle("Xóa sản phẩm")
                    .setMessage("Xóa sản phẩm '${product.name}'?")
                    .setPositiveButton("Xóa") { _, _ -> viewModel.deleteProduct(product) }
                    .setNegativeButton("Hủy", null)
                    .show()
            }
        )
        rv.adapter = adapter

        viewModel.allProducts.observe(viewLifecycleOwner) { products ->
            adapter.submitList(products)
        }
    }

    private fun showProductDialog(product: Product? = null) {
        val dialogView = layoutInflater.inflate(R.layout.dialog_product_form, null)
        val etName = dialogView.findViewById<EditText>(R.id.et_product_name)
        val etDescription = dialogView.findViewById<EditText>(R.id.et_product_description)
        val etPrice = dialogView.findViewById<EditText>(R.id.et_product_price)
        val etOldPrice = dialogView.findViewById<EditText>(R.id.et_product_old_price)
        val etImageRes = dialogView.findViewById<EditText>(R.id.et_product_image)
        val etImageUrl = dialogView.findViewById<EditText>(R.id.et_product_image_url)
        val etRating = dialogView.findViewById<EditText>(R.id.et_product_rating)
        val etDiscount = dialogView.findViewById<EditText>(R.id.et_product_discount)
        val spinnerCategory = dialogView.findViewById<Spinner>(R.id.spinner_product_category)
        val etStock = dialogView.findViewById<EditText>(R.id.et_product_stock)

        val categories = mutableListOf<com.example.project_spalab.data.entity.Category>()
        val categoryNames = mutableListOf<String>()
        val categoryAdapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, categoryNames)
        categoryAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerCategory.adapter = categoryAdapter

        categoryViewModel.allCategories.observe(viewLifecycleOwner) { list ->
            categories.clear()
            categories.addAll(list)
            categoryNames.clear()
            categoryNames.addAll(list.map { "${it.id} - ${it.name}" })
            categoryAdapter.notifyDataSetChanged()

            if (product != null) {
                val index = categories.indexOfFirst { it.id == product.categoryId }
                if (index >= 0) spinnerCategory.setSelection(index)
            }
        }

        if (product != null) {
            etName.setText(product.name)
            etDescription.setText(product.description)
            etPrice.setText(product.price.toString())
            etOldPrice.setText(product.oldPrice?.toString() ?: "")
            etImageRes.setText(product.imageRes.toString())
            etImageUrl.setText(product.imageData ?: product.imageUrl ?: "")
            etRating.setText(product.rating.toString())
            etDiscount.setText(product.discountPercent?.toString() ?: "")
            etStock.setText(product.stock.toString())
        }

        AlertDialog.Builder(requireContext())
            .setTitle(if (product == null) "Thêm sản phẩm" else "Sửa sản phẩm")
            .setView(dialogView)
            .setPositiveButton("Lưu") { _, _ ->
                val name = etName.text.toString().trim()
                val description = etDescription.text.toString().trim()
                val price = etPrice.text.toString().trim().toDoubleOrNull()
                val oldPrice = etOldPrice.text.toString().trim().toDoubleOrNull()
                val imageRes = etImageRes.text.toString().trim().toIntOrNull() ?: 0
                val rawImageInput = etImageUrl.text.toString().trim().ifEmpty { null }
                val imageUrl = if (rawImageInput?.startsWith("data:") == true) null else rawImageInput
                val imageData = if (rawImageInput?.startsWith("data:") == true) rawImageInput else null
                val rating = etRating.text.toString().trim().toFloatOrNull() ?: 5f
                val discountPercent = etDiscount.text.toString().trim().toIntOrNull()
                val selectedCategory = categories.getOrNull(spinnerCategory.selectedItemPosition)
                val stock = etStock.text.toString().trim().toIntOrNull() ?: 0

                if (name.isEmpty()) {
                    Toast.makeText(requireContext(), "Tên sản phẩm không được để trống", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }
                if (price == null || price <= 0) {
                    Toast.makeText(requireContext(), "Giá sản phẩm không hợp lệ", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }
                if (selectedCategory == null) {
                    Toast.makeText(requireContext(), "Vui lòng chọn danh mục", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }

                val item = Product(
                    id = product?.id ?: 0,
                    name = name,
                    description = description,
                    price = price,
                    oldPrice = oldPrice,
                    imageRes = imageRes,
                    imageUrl = imageUrl,
                    imageData = imageData,
                    rating = rating,
                    discountPercent = discountPercent,
                    categoryId = selectedCategory.id,
                    stock = stock
                )
                if (product == null) viewModel.insertProduct(item) else viewModel.updateProduct(item)
            }
            .setNegativeButton("Hủy", null)
            .show()
    }
}
