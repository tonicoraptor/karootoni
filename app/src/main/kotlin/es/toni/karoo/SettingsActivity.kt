package es.toni.karoo

import android.app.Activity
import android.os.Bundle
import android.text.InputType
import android.view.Gravity
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast

/** Pantalla mínima para ajustar CP, W' y minutos de calentamiento desde el propio Karoo. */
class SettingsActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val prefs = Prefs(this)
        val pad = (16 * resources.displayMetrics.density).toInt()
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(pad, pad, pad, pad)
        }

        fun field(label: String, value: Int): EditText {
            root.addView(TextView(this).apply { text = label; textSize = 18f })
            val e = EditText(this).apply {
                inputType = InputType.TYPE_CLASS_NUMBER
                setText(value.toString())
                textSize = 22f
            }
            root.addView(e)
            return e
        }

        val cp = field("CP / FTP (W)", prefs.cp)
        val wp = field("W' (J)", prefs.wPrime)
        val wu = field("Calentamiento sin contar en el desacople (min)", prefs.warmupMin)

        root.addView(Button(this).apply {
            text = "Guardar"
            gravity = Gravity.CENTER
            setOnClickListener {
                prefs.cp = cp.text.toString().toIntOrNull() ?: prefs.cp
                prefs.wPrime = wp.text.toString().toIntOrNull() ?: prefs.wPrime
                prefs.warmupMin = wu.text.toString().toIntOrNull() ?: prefs.warmupMin
                Toast.makeText(this@SettingsActivity, "Guardado. Se aplica en la próxima salida.", Toast.LENGTH_LONG).show()
                finish()
            }
        })
        setContentView(root)
    }
}
