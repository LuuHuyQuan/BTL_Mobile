package com.example.project_spalab.ui
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.project_spalab.R
class BannerAdapter(private val items: List<BannerItem>) :
    RecyclerView.Adapter<BannerAdapter.BannerViewHolder>() {
    inner class BannerViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val img: ImageView = view.findViewById(R.id.img_banner)
        val layoutContent: LinearLayout = view.findViewById(R.id.layout_content)
        val title: TextView = view.findViewById(R.id.txt_banner_title)
        val text: TextView = view.findViewById(R.id.txt_banner_text)
        val desc: TextView = view.findViewById(R.id.txt_banner_desc)
    }
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BannerViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_banner, parent, false)
        return BannerViewHolder(view)

    }
    override fun onBindViewHolder(holder: BannerViewHolder, position: Int) {
        val item = items[position]
        holder.img.setImageResource(item.imageRes)
        holder.title.text = item.title
        holder.text.text = item.text
        holder.desc.text = item.description
        val params = holder.layoutContent.layoutParams as FrameLayout.LayoutParams
        params.gravity = if (item.textAlign == TextAlign.LEFT) {
            Gravity.START or Gravity.CENTER_VERTICAL
        } else {
            Gravity.END or Gravity.CENTER_VERTICAL
        }
        holder.layoutContent.layoutParams = params
    }
    override fun getItemCount() = items.size
}