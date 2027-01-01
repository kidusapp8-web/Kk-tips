package com.kktips.app.data

data class NewsItem(
    val id: String = "",
    val title: String = "",
    val description: String = "",
    val imageUrl: String = "",
    val link: String = "",
    val category: String = "",
    val createdAt: Long = 0L,
    val isLive: Boolean = false
)

data class Category(
    val id: String = "",
    val name: String = "",
    val imageUrl: String = ""
)
