package br.unifor.pulso.comum

import android.content.res.ColorStateList
import android.view.View
import android.widget.TextView
import br.unifor.pulso.R
import com.google.android.material.snackbar.Snackbar

fun mostrarToast(tela: View, texto: String, acimaDe: View?, icone: Int = R.drawable.icone_circulo_visto, corDoIcone: Int = R.color.azul_claro) {
    val snackbar = Snackbar.make(tela, texto, Snackbar.LENGTH_SHORT)
    snackbar.setAnchorView(acimaDe)

    val textoDoAviso = snackbar.view.findViewById<TextView>(com.google.android.material.R.id.snackbar_text)
    textoDoAviso.setCompoundDrawablesRelativeWithIntrinsicBounds(icone, 0, 0, 0)
    textoDoAviso.compoundDrawablePadding = 24
    textoDoAviso.compoundDrawableTintList = ColorStateList.valueOf(tela.context.getColor(corDoIcone))

    snackbar.show()
}
