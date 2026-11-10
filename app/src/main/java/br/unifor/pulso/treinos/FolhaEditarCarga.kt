package br.unifor.pulso.treinos

import android.view.View
import androidx.appcompat.app.AppCompatActivity
import br.unifor.pulso.R
import br.unifor.pulso.comum.formatarCarga
import br.unifor.pulso.dados.Exercicio
import br.unifor.pulso.databinding.FolhaEditarCargaBinding
import com.google.android.material.bottomsheet.BottomSheetDialog

class FolhaEditarCarga(
    private val tela: AppCompatActivity,
    private val exercicio: Exercicio,
    private val aoSalvar: () -> Unit,
) {

    private val dialogo = BottomSheetDialog(tela)
    private val folha = FolhaEditarCargaBinding.inflate(tela.layoutInflater)
    private var carga = exercicio.carga
    fun mostrar() {
        dialogo.setContentView(folha.root)

        folha.textoDetalhe.text = tela.getString(R.string.detalhe_exercicio_carga, exercicio.nome, exercicio.grupo, exercicio.series, exercicio.repeticoes)
        folha.textoUltimaCarga.text = tela.getString(R.string.ultima_carga, formatarCarga(exercicio.carga), "há 3 dias")
        folha.campoCarga.setText(formatarCarga(carga))

        folha.botaoMenos.setOnClickListener { 
            somar(-1.0) 
        }
        folha.botaoMais.setOnClickListener { 
            somar(1.0) 
            }
        folha.atalhoMenos2.setOnClickListener { 
            somar(-2.5) 
            }
        folha.atalhoMais2.setOnClickListener { 
            somar(2.5) 
            }
        folha.atalhoMais5.setOnClickListener { 
            somar(5.0) 
            }
        folha.botaoSalvar.setOnClickListener { 
            salvar() 
        }

        dialogo.show()
    }

    private fun lerCampo(): Double {
        return folha.campoCarga.text.toString().replace(',', '.').toDoubleOrNull() ?: 0.0
    }

    private fun somar(valor: Double) {
        carga = lerCampo() + valor
        folha.campoCarga.setText(formatarCarga(carga))
    }

    private fun salvar() {
        carga = lerCampo()
        if (carga > 500) {
            folha.campoCarga.setTextColor(tela.getColor(R.color.erro))
            folha.textoErro.visibility = View.VISIBLE
            return
        }
        exercicio.carga = carga
        dialogo.dismiss()
        aoSalvar()

    }
}
