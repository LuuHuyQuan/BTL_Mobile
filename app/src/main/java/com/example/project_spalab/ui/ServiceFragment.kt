package com.example.project_spalab.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.project_spalab.MainActivity
import com.example.project_spalab.R
import com.example.project_spalab.viewmodel.ServiceViewModel

class ServiceFragment : Fragment() {

    private lateinit var viewModel: ServiceViewModel
    private lateinit var rvServices: RecyclerView
    private lateinit var btnViewAll: TextView

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_service, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewModel = ViewModelProvider(this)[ServiceViewModel::class.java]

        rvServices = view.findViewById(R.id.rv_services)
        rvServices.layoutManager = LinearLayoutManager(context)

        val adapter = ServiceAdapter(emptyList()) { serviceItem ->
            (activity as? MainActivity)?.navigateToServiceDetail(serviceItem.id)
        }
        rvServices.adapter = adapter

        viewModel.allServices.observe(viewLifecycleOwner) { services ->
            val items = if (services.isNotEmpty()) {
                services.map {
                    ServiceItem(
                        id = it.id,
                        imageRes = it.imageRes,
                        imageUrl = it.imageUrl,
                        title = it.title,
                        description = it.description,
                        author = it.author,
                        category = it.category,
                        date = it.dateText,
                        commentCount = it.commentCount
                    )
                }
            } else {
                listOf(
                    ServiceItem(title = "Facial Care Treatment", description = "Liệu trình chăm sóc da mặt", author = "SpaLab", category = "Face Care", date = "Jun 29 2023", commentCount = 2, imageRes = R.drawable.banner_1),
                    ServiceItem(title = "Body Relax Massage", description = "Massage thư giãn toàn thân", author = "SpaLab", category = "Body Care", date = "Jul 02 2023", commentCount = 3, imageRes = R.drawable.banner_2)
                )
            }
            adapter.submitList(items)
        }

        btnViewAll = view.findViewById(R.id.btn_view_all)
        btnViewAll.setOnClickListener {
            (activity as? MainActivity)?.navigateToShop()
        }
    }
}
