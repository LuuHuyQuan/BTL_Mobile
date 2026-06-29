package com.example.project_spalab.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import com.example.project_spalab.R
import com.example.project_spalab.viewmodel.ServiceViewModel

class ServiceDetailFragment : Fragment() {

    companion object {
        private const val ARG_SERVICE_ID = "service_id"

        fun newInstance(serviceId: Long): ServiceDetailFragment {
            return ServiceDetailFragment().apply {
                arguments = Bundle().apply {
                    putLong(ARG_SERVICE_ID, serviceId)
                }
            }
        }
    }

    private lateinit var viewModel: ServiceViewModel

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(R.layout.fragment_service_detail, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewModel = ViewModelProvider(this)[ServiceViewModel::class.java]

        view.findViewById<ImageButton>(R.id.btn_back).setOnClickListener {
            parentFragmentManager.popBackStack()
        }

        val serviceId = arguments?.getLong(ARG_SERVICE_ID) ?: 0L
        if (serviceId <= 0L) {
            bindEmptyState(view)
            return
        }

        viewModel.getServiceById(serviceId).observe(viewLifecycleOwner) { service ->
            if (service == null) {
                bindEmptyState(view)
                return@observe
            }

            val imgService = view.findViewById<ImageView>(R.id.img_service_detail)
            val txtTitle = view.findViewById<TextView>(R.id.txt_service_detail_title)
            val txtCategory = view.findViewById<TextView>(R.id.txt_service_detail_category)
            val txtAuthor = view.findViewById<TextView>(R.id.txt_service_detail_author)
            val txtDate = view.findViewById<TextView>(R.id.txt_service_detail_date)
            val txtCommentCount = view.findViewById<TextView>(R.id.txt_service_detail_comment_count)
            val txtDescription = view.findViewById<TextView>(R.id.txt_service_detail_description)

            ImageLoaderHelper.loadImage(imgService, service.imageRes, service.imageUrl, null)
            txtTitle.text = service.title
            txtCategory.text = service.category
            txtAuthor.text = service.author
            txtDate.text = if (service.dateText.isNotBlank()) service.dateText else "Đang cập nhật"
            txtCommentCount.text = "${service.commentCount} bình luận"
            txtDescription.text = service.description
        }
    }

    private fun bindEmptyState(view: View) {
        val imgService = view.findViewById<ImageView>(R.id.img_service_detail)
        val txtTitle = view.findViewById<TextView>(R.id.txt_service_detail_title)
        val txtCategory = view.findViewById<TextView>(R.id.txt_service_detail_category)
        val txtAuthor = view.findViewById<TextView>(R.id.txt_service_detail_author)
        val txtDate = view.findViewById<TextView>(R.id.txt_service_detail_date)
        val txtCommentCount = view.findViewById<TextView>(R.id.txt_service_detail_comment_count)
        val txtDescription = view.findViewById<TextView>(R.id.txt_service_detail_description)

        imgService.setImageResource(R.drawable.banner_1)
        txtTitle.text = "Không tìm thấy dịch vụ"
        txtCategory.text = "-"
        txtAuthor.text = "SpaLab"
        txtDate.text = "-"
        txtCommentCount.text = "0 bình luận"
        txtDescription.text = "Dịch vụ bạn chọn hiện không tồn tại hoặc đã bị xóa."
    }
}
