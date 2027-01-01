package com.kktips.app.data

import android.content.Context
import androidx.compose.runtime.mutableStateListOf

class Favorites(context: Context) {
    private val prefs = context.getSharedPreferences("favorites", Context.MODE_PRIVATE)
    val ids = mutableStateListOf<String>().apply {
        addAll(prefs.getStringSet("ids", emptySet()) ?: emptySet())
    }

    fun toggle(id: String) {
        if (ids.contains(id)) ids.remove(id) else ids.add(id)
        prefs.edit().putStringSet("ids", ids.toSet()).apply()
    }

    fun isFav(id: String) = ids.contains(id)
ids.contains(id)
