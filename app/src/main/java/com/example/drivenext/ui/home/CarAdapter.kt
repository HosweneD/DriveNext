package com.example.drivenext.ui.home

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import coil.load
import com.example.drivenext.R
import com.example.drivenext.domain.Car

// RecyclerView сам не знает, как выглядит строка списка.
// Adapter — "поставщик" карточек: создаёт их (ViewHolder) и наполняет данными.
class CarAdapter : RecyclerView.Adapter<CarAdapter.CarViewHolder>() {

    // Внутренний список машин; submit() заменяет его и перерисовывает список.
    private val cars = mutableListOf<Car>()

    // @Suppress подавляет предупреждение о notifyDataSetChanged:
    // в нашем случае список заменяется целиком, точечные обновления не нужны.
    fun submit(newCars: List<Car>) {
        cars.clear()
        cars.addAll(newCars)
        notifyDataSetChanged()
    }

    // Вызывается, когда списку нужна ещё одна карточка "впрок".
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CarViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_car, parent, false)
        return CarViewHolder(view)
    }

    // Вызывается для видимой позиции: наполняем карточку данными машины.
    override fun onBindViewHolder(holder: CarViewHolder, position: Int) {
        holder.bind(cars[position])
    }

    override fun getItemCount(): Int = cars.size

    // ViewHolder хранит ссылки на view одной карточки, чтобы не искать
    // их через findViewById при каждой прокрутке.
    // inner убран: класс не обращается к членам внешнего CarAdapter.
    class CarViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        private val tvModel = view.findViewById<TextView>(R.id.tvModel)
        private val tvBrand = view.findViewById<TextView>(R.id.tvBrand)
        private val tvPrice = view.findViewById<TextView>(R.id.tvPrice)
        private val tvTransmission = view.findViewById<TextView>(R.id.tvTransmission)
        private val tvFuel = view.findViewById<TextView>(R.id.tvFuel)
        private val ivCar = view.findViewById<ImageView>(R.id.ivCar)

        fun bind(car: Car) {
            tvModel.text = car.model
            tvBrand.text = car.brand
            // getString(R.string.price_format, ...) подставит число вместо %d: "2500₽"
            tvPrice.text = itemView.context.getString(R.string.price_format, car.pricePerDay)
            tvTransmission.text = car.transmission
            tvFuel.text = car.fuel

            val url = car.imageUrl
            if (url != null) {
                ivCar.load(url) {
                    crossfade(true)
                    placeholder(R.drawable.ic_car_placeholder)
                    error(R.drawable.ic_car_placeholder)
                }
            } else {
                ivCar.setImageResource(R.drawable.ic_car_placeholder)
            }
        }
    }
}