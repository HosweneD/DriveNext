package com.example.drivenext.ui.home

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import coil.load
import com.example.drivenext.R
import com.example.drivenext.domain.Car

class CarAdapter(
    private val onBook: (Car) -> Unit,
    private val onDetails: (Car) -> Unit
) : ListAdapter<Car, CarAdapter.CarViewHolder>(DIFF) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CarViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_car, parent, false)
        return CarViewHolder(view)
    }

    override fun onBindViewHolder(holder: CarViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class CarViewHolder(view: View) : RecyclerView.ViewHolder(view) {

        private val tvModel: TextView = view.findViewById(R.id.tvModel)
        private val tvBrand: TextView = view.findViewById(R.id.tvBrand)
        private val tvPrice: TextView = view.findViewById(R.id.tvPrice)
        private val tvTransmission: TextView = view.findViewById(R.id.tvTransmission)
        private val tvFuel: TextView = view.findViewById(R.id.tvFuel)
        private val ivCar: ImageView = view.findViewById(R.id.ivCar)
        private val btnBook: View = view.findViewById(R.id.btnBook)
        private val btnDetails: View = view.findViewById(R.id.btnDetails)

        fun bind(car: Car) {
            val ctx = itemView.context
            tvModel.text = car.model
            tvBrand.text = car.brand
            tvPrice.text = ctx.getString(R.string.price_format, car.pricePerDay)
            tvTransmission.text = car.transmission
            tvFuel.text = car.fuel

            if (!car.imageUrl.isNullOrBlank()) {
                ivCar.load(car.imageUrl) { crossfade(true) }
            } else {
                ivCar.setImageResource(R.drawable.ic_car_placeholder)
            }

            btnBook.setOnClickListener { onBook(car) }
            btnDetails.setOnClickListener { onDetails(car) }
        }
    }

    companion object {
        private val DIFF = object : DiffUtil.ItemCallback<Car>() {
            override fun areItemsTheSame(oldItem: Car, newItem: Car): Boolean =
                oldItem.id == newItem.id

            override fun areContentsTheSame(oldItem: Car, newItem: Car): Boolean =
                oldItem == newItem
        }
    }
}