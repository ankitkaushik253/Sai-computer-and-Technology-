package com.example.ui.util

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import androidx.annotation.DrawableRes
import com.example.R

object ShareUtils {

    fun shareText(context: Context, subject: String, text: String) {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, subject)
            putExtra(Intent.EXTRA_TEXT, text)
        }
        val chooser = Intent.createChooser(intent, "Share via")
        context.startActivity(chooser)
    }

    fun copyToClipboard(context: Context, label: String, text: String) {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText(label, text))
    }

    @DrawableRes
    fun drawableForKey(imageKey: String): Int = when (imageKey) {
        "hero" -> R.drawable.img_hero_banner
        "csc_services" -> R.drawable.img_csc_services
        "products_gear" -> R.drawable.img_products_gear
        "tech_news" -> R.drawable.img_tech_news
        else -> R.drawable.img_tech_news
    }
}
