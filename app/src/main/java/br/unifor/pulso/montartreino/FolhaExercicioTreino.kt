package br.unifor.pulso.montartreino

import android.view.View
import androidx.appcompat.app.AppCompatActivity
import br.unifor.pulso.R
import br.unifor.pulso.comum.formatarCarga
import br.unifor.pulso.databinding.FolhaExercicioTreinoBinding
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout

class FolhaExercicioTreino(
    private val tela: AppCompatActivity,
    private val exercicio: ExercicioDoTreino,
    private val novo: Boolean,
    private val aoSalvar: () -> Unit,
    private val aoRemover: () -> Unit,
) {

    private val dialogo = BottomSheetDialog(tela)
    private val folha = FolhaExercicioTreinoBinding.inflate(tela.layoutInflater)

    fun mostrar() {
        dialogo.setContentView(folha.root)
        folha.textoNome.text = exercicio.nome
        folha.textoGrupo.text = exercicio.grupo

        if (!novo) {
            folha.campoSeries.setText(exercicio.series.toString())
            folha.campoRepeticoes.setText(exercicio.repeticoes.toString())
            folha.campoCarga.setText(formatarCarga(exercicio.carga))
            folha.campoDescanso.setText(exercicio.descanso.toString())
        } else {
            folha.botaoRemover.visibility = View.GONE
        }

        folha.botaoSalvar.setOnClickListener { salvar() }
        folha.botaoRemover.setOnClickListener {
            dialogo.dismiss()
            aoRemover()
        }
        dialogo.show()
    }

    private fun salvar() {
        val series = lerInteiro(folha.layoutSeries, folha.campoSeries, 1, 10)
        val repeticoes = lerInteiro(folha.layoutRepeticoes, folha.campoRepeticoes, 1, 100)
        val descanso = lerInteiro(folha.layoutDescanso, folha.campoDescanso, 0, 600)
        val carga = folha.campoCarga.text.toString().replace(',', '.').toDoubleOrNull()

        folha.layoutCarga.error = null
        if (carga == null || carga < 0 || carga > 500) {
            folha.layoutCarga.error = tela.getString(R.string.erro_carga_invalida)
        }

        if (series == null || repeticoes == null || descanso == null || carga == null || carga < 0 || carga > 500) {
            return
        }

        exercicio.series = series
        exercicio.repeticoes = repeticoes
        exercicio.carga = carga
        exercicio.descanso = descanso
        dialogo.dismiss()
        aoSalvar()
    }

    private fun lerInteiro(layout: TextInputLayout, campo: TextInputEditText, minimo: Int, maximo: Int): Int? {
        val valor = campo.text.toString().toIntOrNull()
        if (valor == null || valor < minimo || valor > maximo) {
            layout.error = "$minimo a $maximo"
            return null
        }
        layout.error = null
        return valor
    }
}
