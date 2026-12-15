package com.example.chempik.model

data class Combat(
    val id: Int,
    val player1: String,
    val player2: String?,
    val lvl2: Int?,
    val gameName: String,
    val status: String,
    val price: String,
    val category: String = "image"
)

data class PopularPlayer(
    val name: String,
    val echelon: String,
    val status: String,
    val categories: String,
    val earned: String? = null,
    val staked: String? = null
)
