package com.example.project_spalab.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.project_spalab.R
import com.example.project_spalab.viewmodel.ProductViewModel

class CategoryFragment : Fragment() {

    private lateinit var viewModel: ProductViewModel

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_category, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewModel = ViewModelProvider(this)[ProductViewModel::class.java]

        val rv = view.findViewById<RecyclerView>(R.id.rv_all_products)
        rv.layoutManager = GridLayoutManager(context, 2)
        val adapter = ProductAdapter(emptyList())
        rv.adapter = adapter

        viewModel.allProducts.observe(viewLifecycleOwner) { products ->
            val items = if (products.isNotEmpty()) {
                products.map { product ->
                ProductItem(
                    productId = product.id,
                    imageRes = product.imageRes,
                    imageUrl = product.imageUrl,
                    imageData = product.imageData,
                    name = product.name,
                    price = String.format("$%.2f", product.price),
                    oldPrice = product.oldPrice?.let { String.format("$%.2f", it) },
                    rating = product.rating,
                    discountPercent = product.discountPercent,
                    category = product.categoryId.toString()
                )
                }
            } else {
                listOf(
                    ProductItem(0, R.drawable.banner_1, null, null, "Facial Lotion", "$5.00", "$34.00", 5f, 98),
                    ProductItem(0, R.drawable.banner_2, null, null, "Lightening Night Cream", "$3.00", null, 5f),
                    ProductItem(0, R.drawable.banner_1, null, null, "Hair Growth Serum", "$12.00", "$25.00", 4f, 52),
                    ProductItem(0, R.drawable.banner_2, null, null, "Body Massage Oil", "$8.00", null, 4f)
                )
            }
            adapter.submitList(items)
        }

        adapter.setOnItemClick { item ->
            (activity as? com.example.project_spalab.MainActivity)?.navigateToDetail(item)
        }
    }
}
