package com.ressoclone.app.ui.podcast


data class PodcastGenre(
    val id: String,
    val name: String,
    val icon: String? = null,
    val showCount: Int = 0
)
