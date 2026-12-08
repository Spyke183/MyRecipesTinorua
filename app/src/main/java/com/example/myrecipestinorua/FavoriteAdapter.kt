package com.example.myrecipestinorua

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.myrecipestinorua.data.db.FavoriteEntity
import com.example.myrecipestinorua.databinding.FavoriteItemBinding
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class FavoriteAdapter(private val favorites: ArrayList<FavoriteEntity>) : RecyclerView.Adapter<FavoriteAdapter.FavoriteViewHolder>() {

    private var onFavoriteItemClickedListener: OnFavoriteItemClickedListener? = null

    private val dateFormat = SimpleDateFormat("dd/MM/yyyy", Locale.FRANCE)
    private val timeFormat = SimpleDateFormat("HH:mm", Locale.FRANCE)

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ) = FavoriteViewHolder(
        FavoriteItemBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
    )

    override fun onBindViewHolder(holder: FavoriteViewHolder, position: Int) =
        holder.bind(favorites[position])

    override fun getItemCount(): Int = favorites.size

    inner class FavoriteViewHolder(private val binding: FavoriteItemBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(favorite: FavoriteEntity) {
            val date = Date(favorite.addedAt)
            binding.favorite = favorite
            binding.addedAt = binding.root.context.getString(
                R.string.favorite_added_at,
                dateFormat.format(date),
                timeFormat.format(date)
            )
            binding.favoriteItemCl.setOnClickListener {
                onFavoriteItemClickedListener?.onFavoriteItemClicked(favorite)
            }
            binding.deleteIb.setOnClickListener {
                onFavoriteItemClickedListener?.onFavoriteDeleteClicked(favorite)
            }
            binding.executePendingBindings()
        }
    }

    fun setFavoriteItemClickedListener(listener: OnFavoriteItemClickedListener) {
        this.onFavoriteItemClickedListener = listener
    }
}
