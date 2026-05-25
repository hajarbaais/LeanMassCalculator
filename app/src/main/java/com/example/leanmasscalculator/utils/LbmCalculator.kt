package com.example.leanmasscalculator.utils

object LbmCalculator {
    fun calculate(sexe: String, poids: Double, taille: Double): Double {
        return if (sexe == "Homme") {
            (0.407 * poids) + (0.267 * taille) - 19.2
        } else {
            (0.252 * poids) + (0.473 * taille) - 48.3
        }
    }
}