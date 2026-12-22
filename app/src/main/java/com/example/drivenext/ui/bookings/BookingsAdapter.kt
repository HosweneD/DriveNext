package com.example.drivenext.ui.bookings

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.drivenext.R
import com.example.drivenext.domain.Booking
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

class BookingsAdapter(
    private val onItemClick: (Booking) -> Unit
) : ListAdapter<Booking, BookingsAdapter.BookingViewHolder>(DIFF) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BookingViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_booking, parent, false)
        return BookingViewHolder(view)
    }

    override fun onBindViewHolder(holder: BookingViewHolder, position: Int) {
        holder.bind(getItem(position), position == itemCount - 1)
    }

    inner class BookingViewHolder(view: View) : RecyclerView.ViewHolder(view) {

        private val tvTitle: TextView = view.findViewById(R.id.tvBookingTitle)
        private val tvSubtitle: TextView = view.findViewById(R.id.tvBookingSubtitle)
        private val divider: View = view.findViewById(R.id.divider)

        fun bind(booking: Booking, isLast: Boolean) {
            val ctx = itemView.context
            tvTitle.text = booking.carTitle.ifBlank { ctx.getString(R.string.user_name_fallback) }
            tvSubtitle.text = formatSubtitle(ctx, booking)
            divider.visibility = if (isLast) View.GONE else View.VISIBLE

            if (booking.isActive) {
                itemView.isClickable = true
                itemView.setOnClickListener { onItemClick(booking) }
            } else {
                itemView.setOnClickListener(null)
                itemView.isClickable = false
            }
        }

        private fun formatSubtitle(ctx: Context, booking: Booking): String {
            val start = parseDateTime(booking.startDateIso)
            val end = parseDateTime(booking.endDateIso)

            return when {
                booking.isActive -> {
                    if (start != null) {
                        ctx.getString(
                            R.string.booking_start_format,
                            start.format(DATE_TIME_FMT)
                        )
                    } else {
                        ctx.getString(R.string.booking_active)
                    }
                }
                booking.isCancelled -> {
                    val date = end ?: start
                    if (date != null) {
                        ctx.getString(
                            R.string.booking_cancelled_format,
                            date.format(DATE_FMT)
                        )
                    } else {
                        ctx.getString(R.string.booking_cancelled)
                    }
                }
                else -> {
                    val date = end ?: start
                    if (date != null) {
                        ctx.getString(
                            R.string.booking_completed_format,
                            date.format(DATE_FMT)
                        )
                    } else {
                        ctx.getString(R.string.booking_completed)
                    }
                }
            }
        }

        private fun parseDateTime(iso: String?): LocalDateTime? {
            if (iso.isNullOrBlank()) return null
            return try {
                LocalDateTime.parse(iso)
            } catch (_: Exception) {
                try {
                    Instant.parse(iso).atZone(ZoneId.systemDefault()).toLocalDateTime()
                } catch (_: Exception) {
                    try {
                        LocalDate.parse(iso).atStartOfDay()
                    } catch (_: Exception) {
                        null
                    }
                }
            }
        }
    }

    companion object {
        private val RU_LOCALE: Locale = Locale.forLanguageTag("ru")
        private val DATE_TIME_FMT =
            DateTimeFormatter.ofPattern("HH:mm, d MMMM yyyy", RU_LOCALE)
        private val DATE_FMT =
            DateTimeFormatter.ofPattern("d MMMM yyyy", RU_LOCALE)

        private val DIFF = object : DiffUtil.ItemCallback<Booking>() {
            override fun areItemsTheSame(oldItem: Booking, newItem: Booking): Boolean =
                oldItem.id == newItem.id

            override fun areContentsTheSame(oldItem: Booking, newItem: Booking): Boolean =
                oldItem == newItem
        }
    }
}