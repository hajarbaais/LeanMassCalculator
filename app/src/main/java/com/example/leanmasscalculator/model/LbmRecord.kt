package com.example.leanmasscalculator.model

data class LbmRecord(
    val id: Int = 0,
    val userId: Int,
    val sexe: String,
    val poids: Double,
    val taille: Double,
    val lbm: Double,
    val date: String
)