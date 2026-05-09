package com.shaalevikas.app.utils

import android.content.Context
import android.view.View
import android.widget.Toast
import com.google.android.material.snackbar.Snackbar
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.*

/**
 * Extension functions and utility helpers for Shaale-Vikas.
 *
 * @author Ankit Singh (1MV22EC021)
 */

fun View.show() { visibility = View.VISIBLE }
fun View.hide() { visibility = View.GONE }
fun View.invisible() { visibility = View.INVISIBLE }

fun Context.toast(msg: String) =
    Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()

fun View.snack(msg: String, duration: Int = Snackbar.LENGTH_SHORT) =
    Snackbar.make(this, msg, duration).show()

fun Double.formatCurrency(): String {
    val format = NumberFormat.getCurrencyInstance(Locale("en", "IN"))
    return format.format(this)
}

fun Long.formatDate(): String {
    val sdf = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
    return sdf.format(Date(this))
}

fun Long.formatDateTime(): String {
    val sdf = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault())
    return sdf.format(Date(this))
}

fun Int.categoryEmoji(): String = when (this) {
    0 -> "🏫"   // Classroom
    1 -> "🚿"   // Sanitation
    2 -> "💡"   // Electricity
    3 -> "💧"   // Water
    4 -> "📚"   // Library
    5 -> "⚽"   // Sports
    6 -> "💻"   // Computer Lab
    else -> "🔧" // Other
}

fun String.categoryEmoji(): String = when (this) {
    "Classroom"    -> "🏫"
    "Sanitation"   -> "🚿"
    "Electricity"  -> "💡"
    "Water"        -> "💧"
    "Library"      -> "📚"
    "Sports"       -> "⚽"
    "Computer Lab" -> "💻"
    else           -> "🔧"
}

fun String.priorityColor(context: Context): Int {
    return when (this) {
        "Low"      -> context.getColor(com.shaalevikas.app.R.color.priority_low)
        "Medium"   -> context.getColor(com.shaalevikas.app.R.color.priority_medium)
        "High"     -> context.getColor(com.shaalevikas.app.R.color.priority_high)
        "Critical" -> context.getColor(com.shaalevikas.app.R.color.priority_critical)
        else       -> context.getColor(com.shaalevikas.app.R.color.priority_medium)
    }
}
