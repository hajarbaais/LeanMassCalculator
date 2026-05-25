package com.example.leanmasscalculator.activity

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.example.leanmasscalculator.R
import com.example.leanmasscalculator.database.DatabaseHelper
import com.example.leanmasscalculator.utils.Config
import com.example.leanmasscalculator.utils.LbmCalculator

class MainActivity : AppCompatActivity() {

    private lateinit var rbHomme: RadioButton
    private lateinit var etPoids: EditText
    private lateinit var etTaille: EditText
    private lateinit var btnCalculer: Button
    private lateinit var btnHistorique: Button
    private lateinit var layoutResultat: LinearLayout
    private lateinit var ivIcone: ImageView
    private lateinit var tvResultat: TextView
    private lateinit var tvStatut: TextView
    private lateinit var db: DatabaseHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        db = DatabaseHelper(this)

        rbHomme        = findViewById(R.id.rbHomme)
        etPoids        = findViewById(R.id.etPoids)
        etTaille       = findViewById(R.id.etTaille)
        btnCalculer    = findViewById(R.id.btnCalculer)
        btnHistorique  = findViewById(R.id.btnHistorique)
        layoutResultat = findViewById(R.id.layoutResultat)
        ivIcone        = findViewById(R.id.ivIcone)
        tvResultat     = findViewById(R.id.tvResultat)
        tvStatut       = findViewById(R.id.tvStatut)

        btnCalculer.setOnClickListener {
            val poidsStr  = etPoids.text.toString().trim()
            val tailleStr = etTaille.text.toString().trim()

            if (poidsStr.isEmpty() || tailleStr.isEmpty()) {
                Toast.makeText(this, "Remplis tous les champs", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val poids  = poidsStr.toDouble()
            val taille = tailleStr.toDouble()
            val sexe   = if (rbHomme.isChecked) "Homme" else "Femme"
            val lbm    = LbmCalculator.calculate(sexe, poids, taille)
            val seuil  = if (sexe == "Homme") Config.LBM_MIN_HOMME else Config.LBM_MIN_FEMME
            val userId = getSharedPreferences("LeanMassPrefs", MODE_PRIVATE)
                .getInt("userId", -1)

            layoutResultat.visibility = View.VISIBLE
            tvResultat.text = String.format("LBM : %.2f kg", lbm)

            if (lbm >= seuil) {
                ivIcone.setImageResource(android.R.drawable.checkbox_on_background)
                tvStatut.text = "Résultat satisfaisant ✅"
                tvStatut.setTextColor(Color.parseColor("#2E7D32"))
            } else {
                ivIcone.setImageResource(android.R.drawable.ic_dialog_alert)
                tvStatut.text = "Résultat à surveiller ⚠️"
                tvStatut.setTextColor(Color.parseColor("#F57F17"))
            }

            if (userId != -1) {
                db.insertRecord(userId, sexe, poids, taille, lbm)
            }
        }

        btnHistorique.setOnClickListener {
            startActivity(Intent(this, HistoryActivity::class.java))
        }
    }
}