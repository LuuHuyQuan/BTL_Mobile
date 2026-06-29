package com.example.project_spalab.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.project_spalab.R
import com.example.project_spalab.data.entity.Service
import com.example.project_spalab.viewmodel.ServiceViewModel

class ServiceManagementFragment : Fragment() {

    private lateinit var viewModel: ServiceViewModel
    private lateinit var adapter: ServiceAdminAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_admin_list_management, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewModel = ViewModelProvider(this)[ServiceViewModel::class.java]

        view.findViewById<TextView>(R.id.txt_title).text = "Quản lý dịch vụ"
        view.findViewById<TextView>(R.id.txt_subtitle).text = "Thêm, sửa, xóa và cập nhật nội dung dịch vụ"
        view.findViewById<Button>(R.id.btn_add_new).text = "Thêm dịch vụ"
        view.findViewById<ImageButton>(R.id.btn_back_admin).setOnClickListener {
            parentFragmentManager.popBackStack()
        }
        view.findViewById<Button>(R.id.btn_add_new).setOnClickListener {
            showServiceDialog()
        }

        val rv = view.findViewById<RecyclerView>(R.id.rv_admin_list)
        rv.layoutManager = LinearLayoutManager(context)
        adapter = ServiceAdminAdapter(
            onEdit = { service -> showServiceDialog(service) },
            onDelete = { service ->
                AlertDialog.Builder(requireContext())
                    .setTitle("Xóa dịch vụ")
                    .setMessage("Xóa dịch vụ '${service.title}'?")
                    .setPositiveButton("Xóa") { _, _ -> viewModel.deleteService(service) }
                    .setNegativeButton("Hủy", null)
                    .show()
            }
        )
        rv.adapter = adapter

        viewModel.allServices.observe(viewLifecycleOwner) { services ->
            adapter.submitList(services)
        }
    }

    private fun showServiceDialog(service: Service? = null) {
        val dialogView = layoutInflater.inflate(R.layout.dialog_service_form, null)
        val etTitle = dialogView.findViewById<EditText>(R.id.et_service_title)
        val etDescription = dialogView.findViewById<EditText>(R.id.et_service_description)
        val etCategory = dialogView.findViewById<EditText>(R.id.et_service_category)
        val etAuthor = dialogView.findViewById<EditText>(R.id.et_service_author)
        val etImageRes = dialogView.findViewById<EditText>(R.id.et_service_image)
        val etImageUrl = dialogView.findViewById<EditText>(R.id.et_service_image_url)
        val etDateText = dialogView.findViewById<EditText>(R.id.et_service_date)
        val etCommentCount = dialogView.findViewById<EditText>(R.id.et_service_comment_count)

        if (service != null) {
            etTitle.setText(service.title)
            etDescription.setText(service.description)
            etCategory.setText(service.category)
            etAuthor.setText(service.author)
            etImageRes.setText(service.imageRes.toString())
            etImageUrl.setText(service.imageUrl.orEmpty())
            etDateText.setText(service.dateText)
            etCommentCount.setText(service.commentCount.toString())
        }

        AlertDialog.Builder(requireContext())
            .setTitle(if (service == null) "Thêm dịch vụ" else "Sửa dịch vụ")
            .setView(dialogView)
            .setPositiveButton("Lưu") { _, _ ->
                val title = etTitle.text.toString().trim()
                val description = etDescription.text.toString().trim()
                val category = etCategory.text.toString().trim()
                val author = etAuthor.text.toString().trim().ifEmpty { "SpaLab" }
                val imageRes = etImageRes.text.toString().trim().toIntOrNull() ?: R.drawable.banner_1
                val imageUrl = etImageUrl.text.toString().trim().ifBlank { null }
                val dateText = etDateText.text.toString().trim()
                val commentCount = etCommentCount.text.toString().trim().toIntOrNull() ?: 0

                if (title.isNotEmpty() && description.isNotEmpty() && category.isNotEmpty()) {
                    val item = Service(
                        id = service?.id ?: 0,
                        title = title,
                        description = description,
                        category = category,
                        author = author,
                        imageRes = imageRes,
                        imageUrl = imageUrl,
                        dateText = dateText,
                        commentCount = commentCount,
                        isActive = true
                    )
                    if (service == null) viewModel.insertService(item) else viewModel.updateService(item)
                }
            }
            .setNegativeButton("Hủy", null)
            .show()
    }
}
