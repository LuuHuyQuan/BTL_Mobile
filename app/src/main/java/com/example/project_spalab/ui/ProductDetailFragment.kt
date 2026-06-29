package com.example.project_spalab.ui

import android.graphics.Paint
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import com.example.project_spalab.MainActivity
import com.example.project_spalab.R
import com.example.project_spalab.SpaLabApplication
import com.example.project_spalab.data.entity.ProductVariant
import com.example.project_spalab.data.model.ProductDetailData
import kotlinx.coroutines.runBlocking
import java.util.Locale

class ProductDetailFragment : Fragment() {

    companion object {
        private const val ARG_PRODUCT_ID = "product_id"
        private const val ARG_IMAGE = "image"
        private const val ARG_IMAGE_URL = "image_url"
        private const val ARG_IMAGE_DATA = "image_data"
        private const val ARG_NAME = "name"
        private const val ARG_PRICE = "price"
        private const val ARG_OLD_PRICE = "old_price"
        private const val ARG_RATING = "rating"
        private const val ARG_DISCOUNT = "discount"

        fun newInstance(item: ProductItem): ProductDetailFragment {
            return ProductDetailFragment().apply {
                arguments = Bundle().apply {
                    putLong(ARG_PRODUCT_ID, item.productId)
                    putInt(ARG_IMAGE, item.imageRes)
                    putString(ARG_IMAGE_URL, item.imageUrl)
                    putString(ARG_IMAGE_DATA, item.imageData)
                    putString(ARG_NAME, item.name)
                    putString(ARG_PRICE, item.price)
                    putString(ARG_OLD_PRICE, item.oldPrice)
                    putFloat(ARG_RATING, item.rating)
                    if (item.discountPercent != null) putInt(ARG_DISCOUNT, item.discountPercent)
                }
            }
        }
    }

    private var selectedThumbnail = 0
    private var quantity = 1
    private var selectedFlavour = 0
    private var selectedWeight = 0
    private var currentImages: List<Triple<Int, String?, String?>> = emptyList()
    private var currentVariants: List<ProductVariant> = emptyList()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(R.layout.fragment_product_detail, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val args = requireArguments()
        val productId = args.getLong(ARG_PRODUCT_ID)
        val imageRes = args.getInt(ARG_IMAGE)
        val imageUrl = args.getString(ARG_IMAGE_URL)
        val imageData = args.getString(ARG_IMAGE_DATA)
        val fallbackName = args.getString(ARG_NAME, "")
        val fallbackPrice = args.getString(ARG_PRICE, "")
        val fallbackOldPrice = args.getString(ARG_OLD_PRICE)

        val imgMain = view.findViewById<ImageView>(R.id.img_product_main)
        bindImage(imgMain, imageRes, imageUrl, imageData)

        view.findViewById<TextView>(R.id.txt_detail_name).text = fallbackName
        bindPrice(view, fallbackPrice, fallbackOldPrice)
        view.findViewById<TextView>(R.id.txt_hot_sold).text = "Có sẵn trong cửa hàng"
        view.findViewById<TextView>(R.id.txt_detail_desc).text =
            "Sản phẩm chăm sóc cao cấp được quản lý và đồng bộ từ cơ sở dữ liệu SQLite/Room của SpaLab."

        if (productId > 0L) {
            loadProductDetail(productId, view, imgMain)
        } else {
            currentImages = listOf(
                Triple(imageRes, imageUrl, imageData),
                Triple(R.drawable.banner_2, null, null)
            )
            setupThumbnails(view, imgMain)
        }

        val txtQty = view.findViewById<TextView>(R.id.txt_qty)
        view.findViewById<TextView>(R.id.btn_qty_minus).setOnClickListener {
            if (quantity > 1) {
                quantity--
                txtQty.text = quantity.toString()
            }
        }
        view.findViewById<TextView>(R.id.btn_qty_plus).setOnClickListener {
            quantity++
            txtQty.text = quantity.toString()
        }

        view.findViewById<TextView>(R.id.btn_detail_add_to_cart).setOnClickListener {
            val variant: ProductVariant? = getSelectedVariant()
            val cartItem = CartItem(
                productId = productId,
                imageRes = variant?.imageRes ?: imageRes,
                imageUrl = variant?.imageUrl ?: imageUrl,
                name = fallbackName,
                price = variant?.price ?: fallbackPrice.replace("$", "").replace(",", "").toDoubleOrNull() ?: 0.0,
                oldPrice = variant?.oldPrice ?: fallbackOldPrice?.replace("$", "")?.replace(",", "")?.toDoubleOrNull(),
                flavourName = variant?.flavourName,
                weightLabel = variant?.weightLabel,
                variantId = variant?.id ?: 0L,
                quantity = quantity
            )
            CartManager.addItem(cartItem)
            Toast.makeText(context, "Đã thêm $quantity sản phẩm vào giỏ hàng!", Toast.LENGTH_SHORT).show()
            (activity as? MainActivity)?.navigateToCart()
        }

        view.findViewById<LinearLayout>(R.id.btn_wishlist).setOnClickListener {
            Toast.makeText(context, "Đã thêm vào danh sách yêu thích", Toast.LENGTH_SHORT).show()
        }
        view.findViewById<LinearLayout>(R.id.btn_compare).setOnClickListener {
            Toast.makeText(context, "Đã thêm vào so sánh", Toast.LENGTH_SHORT).show()
        }
        view.findViewById<LinearLayout>(R.id.btn_share).setOnClickListener {
            Toast.makeText(context, "Chia sẻ sản phẩm...", Toast.LENGTH_SHORT).show()
        }
        view.findViewById<ImageButton>(R.id.btn_back).setOnClickListener {
            parentFragmentManager.popBackStack()
        }
    }

    private fun loadProductDetail(productId: Long, view: View, imgMain: ImageView) {
        val detailData: ProductDetailData? = runBlocking {
            val app = requireActivity().application as SpaLabApplication
            app.productRepository.getProductDetailData(productId)
        }

        if (detailData == null) return

        val product = detailData.product
        val images = detailData.images
        val variants = detailData.variants

        view.findViewById<TextView>(R.id.txt_detail_name).text = product.name
        view.findViewById<TextView>(R.id.txt_detail_desc).text =
            product.description ?: "Sản phẩm chăm sóc cao cấp của SpaLab."

        val imageList: MutableList<Triple<Int, String?, String?>> = mutableListOf()
        if (images.isNotEmpty()) {
            for (image in images) {
                imageList.add(Triple(image.imageRes, image.imageUrl, image.imageData))
            }
        } else {
            imageList.add(Triple(product.imageRes, product.imageUrl, product.imageData))
        }
        currentImages = imageList

        currentVariants = variants
        if (currentVariants.isNotEmpty()) {
            bindVariantToUi(view, currentVariants.first())
        } else {
            val productPrice = String.format(Locale.US, "$%.2f", product.price)
            val productOldPrice = product.oldPrice?.let { String.format(Locale.US, "$%.2f", it) }
            bindPrice(view, productPrice, productOldPrice)
        }

        setupVariantChips(view)
        val firstImage = currentImages.firstOrNull()
        if (firstImage != null) {
            bindImage(imgMain, firstImage.first, firstImage.second, firstImage.third)
        }
        setupThumbnails(view, imgMain)
    }

    private fun setupVariantChips(view: View) {
        val flavour1 = view.findViewById<TextView>(R.id.chip_flavour_1)
        val flavour2 = view.findViewById<TextView>(R.id.chip_flavour_2)
        val weight1 = view.findViewById<TextView>(R.id.chip_weight_1)
        val weight2 = view.findViewById<TextView>(R.id.chip_weight_2)

        val flavours: List<String> = currentVariants.map { it.flavourName }.distinct()
        val weights: List<String> = currentVariants.map { it.weightLabel }.distinct()

        flavour1.text = flavours.getOrElse(0) { "Lavender" }
        flavour2.text = flavours.getOrElse(1) { flavours.getOrElse(0) { "Rose" } }
        weight1.text = weights.getOrElse(0) { "100g" }
        weight2.text = weights.getOrElse(1) { weights.getOrElse(0) { "200g" } }

        fun applySelection() {
            val flavour = if (selectedFlavour == 0) flavour1.text.toString() else flavour2.text.toString()
            val weight = if (selectedWeight == 0) weight1.text.toString() else weight2.text.toString()
            val matched = currentVariants.find { it.flavourName == flavour && it.weightLabel == weight }
                ?: currentVariants.firstOrNull()
            if (matched != null) bindVariantToUi(view, matched)
            updateChipStyles(flavour1, flavour2, selectedFlavour)
            updateChipStyles(weight1, weight2, selectedWeight)
        }

        flavour1.setOnClickListener { selectedFlavour = 0; applySelection() }
        flavour2.setOnClickListener { selectedFlavour = 1; applySelection() }
        weight1.setOnClickListener { selectedWeight = 0; applySelection() }
        weight2.setOnClickListener { selectedWeight = 1; applySelection() }
        applySelection()
    }

    private fun bindVariantToUi(view: View, variant: ProductVariant) {
        bindPrice(
            view,
            String.format(Locale.US, "$%.2f", variant.price),
            variant.oldPrice?.let { String.format(Locale.US, "$%.2f", it) }
        )
        view.findViewById<TextView>(R.id.txt_hot_sold).text = "Còn ${variant.stock} sản phẩm trong kho"
    }

    private fun getSelectedVariant(): ProductVariant? {
        if (currentVariants.isEmpty()) return null
        val flavourOptions: List<String> = currentVariants.map { it.flavourName }.distinct()
        val weightOptions: List<String> = currentVariants.map { it.weightLabel }.distinct()
        val flavour = if (selectedFlavour == 0) flavourOptions.getOrNull(0) else flavourOptions.getOrNull(1)
        val weight = if (selectedWeight == 0) weightOptions.getOrNull(0) else weightOptions.getOrNull(1)
        return currentVariants.find { it.flavourName == flavour && it.weightLabel == weight }
            ?: currentVariants.firstOrNull()
    }

    private fun bindImage(imageView: ImageView, imageRes: Int, imageUrl: String?, imageData: String?) {
        ImageLoaderHelper.loadImage(imageView, imageRes, imageUrl, imageData)
    }

    private fun bindPrice(view: View, price: String, oldPrice: String?) {
        view.findViewById<TextView>(R.id.txt_detail_price).text = price
        val txtOldPrice = view.findViewById<TextView>(R.id.txt_detail_old_price)
        if (!oldPrice.isNullOrEmpty()) {
            txtOldPrice.visibility = View.VISIBLE
            txtOldPrice.text = oldPrice
            txtOldPrice.paintFlags = txtOldPrice.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
        } else {
            txtOldPrice.visibility = View.GONE
        }
    }

    private fun setupThumbnails(view: View, imgMain: ImageView) {
        val container = view.findViewById<LinearLayout>(R.id.layout_thumbnails)
        container.removeAllViews()
        currentImages.forEachIndexed { index, item ->
            val thumb = ImageView(context)
            val size = (80 * resources.displayMetrics.density).toInt()
            val params = LinearLayout.LayoutParams(size, size).apply {
                setMargins(0, 0, (12 * resources.displayMetrics.density).toInt(), 0)
            }
            thumb.layoutParams = params
            thumb.scaleType = ImageView.ScaleType.CENTER_CROP
            thumb.setPadding(4, 4, 4, 4)
            bindImage(thumb, item.first, item.second, item.third)
            thumb.background = ContextCompat.getDrawable(
                requireContext(),
                if (index == selectedThumbnail) R.drawable.bg_thumbnail_selected else R.drawable.bg_thumbnail
            )
            thumb.setOnClickListener {
                selectedThumbnail = index
                bindImage(imgMain, item.first, item.second, item.third)
                setupThumbnails(view, imgMain)
            }
            container.addView(thumb)
        }
    }

    private fun updateChipStyles(chip1: TextView, chip2: TextView, selectedIndex: Int) {
        fun select(selected: TextView, other: TextView) {
            selected.background = ContextCompat.getDrawable(requireContext(), R.drawable.bg_chip_selected)
            selected.setTextColor(ContextCompat.getColor(requireContext(), android.R.color.white))
            other.background = ContextCompat.getDrawable(requireContext(), R.drawable.bg_chip_unselected)
            other.setTextColor(ContextCompat.getColor(requireContext(), R.color.text_primary))
        }
        if (selectedIndex == 0) select(chip1, chip2) else select(chip2, chip1)
    }
}
