package com.example.project_spalab.ui

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.viewpager2.widget.ViewPager2
import com.example.project_spalab.R
import com.example.project_spalab.viewmodel.ProductViewModel

class HomeFragment : Fragment() {

    private lateinit var productViewModel: ProductViewModel
    private lateinit var viewPager: ViewPager2
    private lateinit var dotIndicator: LinearLayout
    private lateinit var rvServiceCategories: RecyclerView
    private lateinit var rvProducts: RecyclerView
    private lateinit var btnViewAllProducts: android.widget.TextView
    private lateinit var btnSearch: android.widget.ImageButton
    private lateinit var etSearch: android.widget.EditText
    private val handler = Handler(Looper.getMainLooper())
    private var currentPage = 0
    private val bannerList by lazy {
        listOf(
            BannerItem(
                R.drawable.banner_1,
                "Long-lasting & painless", "Laser Facial Hair Removal Clinics", "In hac habitasse platea dictumst",
                TextAlign.LEFT
            ),
            BannerItem(
                R.drawable.banner_2,
                "Long-lasting & painless", "Laser Facial Hair Removal Clinics", "In hac habitasse platea dictumst",
                TextAlign.RIGHT
            ),
            BannerItem(
                R.drawable.banner_1,
                "Long-lasting & painless", "Laser Facial Hair Removal Clinics", "In hac habitasse platea dictumst",
                TextAlign.LEFT
            ),
        )
    }

    private val categoryList by lazy {
        listOf(
            ServiceCategoryItem(R.drawable.banner_1, "Spa Treatment"),
            ServiceCategoryItem(R.drawable.banner_2, "Hair & Beauty"),
            ServiceCategoryItem(R.drawable.banner_1, "Waxing", true, "50% OFF"),
            ServiceCategoryItem(R.drawable.banner_2, "Body Shaping"),
            ServiceCategoryItem(R.drawable.banner_1, "Herbal Bath"),
            ServiceCategoryItem(R.drawable.banner_2, "Body Massage"),
        )
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_home, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        productViewModel = ViewModelProvider(this)[ProductViewModel::class.java]

        // Banner setup
        viewPager = view.findViewById(R.id.banner_viewpager)
        dotIndicator = view.findViewById(R.id.dot_indicator)

        viewPager.adapter = BannerAdapter(bannerList)
        setupDots(bannerList.size)

        viewPager.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                currentPage = position
                updateDots(position)
            }
        })

        startAutoSlide()

        // Service Categories setup
        rvServiceCategories = view.findViewById(R.id.rv_service_categories)
        rvServiceCategories.layoutManager =
            LinearLayoutManager(context, LinearLayoutManager.HORIZONTAL, false)
        rvServiceCategories.adapter = ServiceCategoryAdapter(categoryList)

        // Products setup – lấy từ Room
        rvProducts = view.findViewById(R.id.rv_products)
        rvProducts.layoutManager = GridLayoutManager(context, 2)
        rvProducts.isNestedScrollingEnabled = false
        val productAdapter = ProductAdapter(
            items = emptyList(),
            onItemClick = { item ->
                (activity as? com.example.project_spalab.MainActivity)?.navigateToDetail(item)
            }
        )
        rvProducts.adapter = productAdapter

        productViewModel.allProducts.observe(viewLifecycleOwner) { products ->
            val items = if (products.isNotEmpty()) {
                products.take(2).map { product ->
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
                    ProductItem(0, R.drawable.banner_2, null, null, "Lightening Night Cream", "$3.00", null, 5f)
                )
            }
            productAdapter.submitList(items)
        }

        btnViewAllProducts = view.findViewById(R.id.btn_view_all_products)
        btnViewAllProducts.setOnClickListener {
            (activity as? com.example.project_spalab.MainActivity)?.navigateToCategory()
        }

        btnSearch = view.findViewById(R.id.btn_search)
        etSearch = view.findViewById(R.id.et_search)
        btnSearch.setOnClickListener {
            val query = etSearch.text.toString()
            if (query.isNotEmpty()) {
                (activity as? com.example.project_spalab.MainActivity)?.navigateToCategory()
            }
        }
    }

    private fun setupDots(count: Int) {
        dotIndicator.removeAllViews()
        for (i in 0 until count) {
            val dot = ImageView(context)
            dot.setImageDrawable(
                ContextCompat.getDrawable(
                    requireContext(),
                    if (i == 0) R.drawable.dot_active else R.drawable.dot_inactive
                )
            )
            val params = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { setMargins(8, 0, 8, 0) }
            dot.layoutParams = params
            dotIndicator.addView(dot)
        }
    }

    private fun updateDots(position: Int) {
        for (i in 0 until dotIndicator.childCount) {
            val dot = dotIndicator.getChildAt(i) as ImageView
            dot.setImageDrawable(
                ContextCompat.getDrawable(
                    requireContext(),
                    if (i == position) R.drawable.dot_active else R.drawable.dot_inactive
                )
            )
        }
    }

    private fun startAutoSlide() {
        handler.postDelayed(object : Runnable {
            override fun run() {
                currentPage = (currentPage + 1) % bannerList.size
                viewPager.setCurrentItem(currentPage, true)
                handler.postDelayed(this, 3000)
            }
        }, 5000)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        handler.removeCallbacksAndMessages(null)
    }
}
