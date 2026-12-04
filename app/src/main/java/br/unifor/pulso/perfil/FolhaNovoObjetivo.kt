package br.unifor.pulso.perfil

import androidx.appcompat.app.AppCompatActivity
import androidx.core.widget.doAfterTextChanged
import br.unifor.pulso.R
import br.unifor.pulso.databinding.FolhaNovoObjetivoBinding
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.chip.Chip

class FolhaNovoObjetivo(
    private val tela: AppCompatActivity,
    private val aoAdicionar: (Objetivo) -> Unit,
) {

    private val dialogo = BottomSheetDialog(tela)
    private val folha = FolhaNovoObjetivoBinding.inflate(tela.layoutInflater)

    fun mostrar() {
        dialogo.setContentView(folha.root)
        folha.botaoFechar.setOnClickListener { dialogo.dismiss() }

        folha.campoNome.doAfterTextChanged { liberarBotao() }
        folha.campoValorAtual.doAfterTextChanged { liberarBotao() }
        folha.campoMeta.doAfterTextChanged { liberarBotao() }

        folha.campoNome.setOnFocusChangeListener { _, focado ->
            if (!focado && folha.campoNome.text.isNullOrEmpty()) {
                folha.layoutNome.error = tela.getString(R.string.erro_nome_objetivo)
            }
        }
        folha.campoValorAtual.setOnFocusChangeListener { _, focado ->
            if (!focado && folha.campoValorAtual.text.isNullOrEmpty()) {
                folha.layoutValorAtual.error = tela.getString(R.string.erro_valor_atual)
            }
        }
        folha.campoMeta.setOnFocusChangeListener { _, focado ->
            if (!focado && folha.campoMeta.text.isNullOrEmpty()) {
                folha.layoutMeta.error = tela.getString(R.string.erro_meta)
            }
        }

        folha.botaoAdicionar.setOnClickListener { adicionar() }

        dialogo.show()
    }

    private fun liberarBotao() {
        val nome = folha.campoNome.text.toString()
        val atual = folha.campoValorAtual.text.toString()
        val meta = folha.campoMeta.text.toString()

        if (nome.isNotEmpty()) folha.layoutNome.error = null
        if (atual.isNotEmpty()) folha.layoutValorAtual.error = null
        if (meta.isNotEmpty()) folha.layoutMeta.error = null

        folha.botaoAdicionar.isEnabled = nome.isNotEmpty() && atual.isNotEmpty() && meta.isNotEmpty()
    }

    private fun adicionar() {
        val unidade = folha.root.findViewById<Chip>(folha.grupoUnidades.checkedChipId).text.toString()
        val atual = folha.campoValorAtual.text.toString()
        val meta = folha.campoMeta.text.toString()
        val faixa = tela.getString(R.string.faixa_objetivo, atual, meta, unidade)

        aoAdicionar(Objetivo(folha.campoNome.text.toString(), faixa, 0, folha.campoPrazo.text.toString().trim()))
        dialogo.dismiss()
    }
}
