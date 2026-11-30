package br.unifor.pulso.aparelhos

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.core.widget.doAfterTextChanged
import br.unifor.pulso.R
import br.unifor.pulso.comum.configurarNavegacaoAdmin
import br.unifor.pulso.dados.Aparelho
import br.unifor.pulso.dados.Firebase
import br.unifor.pulso.databinding.FolhaStatusAparelhoBinding
import br.unifor.pulso.databinding.ItemAparelhoBinding
import br.unifor.pulso.databinding.ItemFormaPagamentoBinding
import br.unifor.pulso.databinding.TelaAparelhosBinding
import br.unifor.pulso.novoaparelho.TelaNovoAparelho
import com.google.android.material.bottomsheet.BottomSheetDialog

class TelaAparelhos : AppCompatActivity() {

    private lateinit var binding: TelaAparelhosBinding
    private val aparelhos = mutableListOf<Aparelho>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = TelaAparelhosBinding.inflate(layoutInflater)
        setContentView(binding.root)

        configurarNavegacaoAdmin(this, binding.navegacao, R.id.navAdminInicio)

        binding.botaoAdicionar.setOnClickListener {
            startActivity(Intent(this, TelaNovoAparelho::class.java))
        }
        binding.campoBusca.doAfterTextChanged { mostrarAparelhos() }
    }

    override fun onResume() {
        super.onResume()
        carregarAparelhos()
    }

    private fun carregarAparelhos() {
        Firebase.banco.collection("aparelhos").get()
            .addOnSuccessListener { resultado ->
                aparelhos.clear()
                for (documento in resultado.documents) {
                    val aparelho = Aparelho(
                        id = documento.id,
                        nome = documento.getString("nome") ?: "",
                        tipo = documento.getString("tipo") ?: "",
                        patrimonio = documento.getString("patrimonio") ?: "",
                        operacional = documento.getBoolean("operacional") ?: true,
                    )
                    aparelhos.add(aparelho)
                }
                mostrarAparelhos()
            }
    }

    private fun mostrarAparelhos() {
        val busca = binding.campoBusca.text.toString().trim()
        binding.listaAparelhos.removeAllViews()

        for (aparelho in aparelhos) {
            if (!aparelho.nome.contains(busca, ignoreCase = true)) {
                continue
            }

            val cartao = ItemAparelhoBinding.inflate(layoutInflater, binding.listaAparelhos, true)
            cartao.textoNome.text = aparelho.nome
            cartao.textoTipo.text = aparelho.tipo

            if (aparelho.operacional) {
                cartao.seloStatus.setText(R.string.operacional)
                cartao.seloStatus.setTextColor(getColor(R.color.anil))
                cartao.seloStatus.setBackgroundResource(R.drawable.fundo_selo_ok)
                cartao.seloStatus.setCompoundDrawablesRelativeWithIntrinsicBounds(R.drawable.ponto_anil_pequeno, 0, 0, 0)
            } else {
                cartao.seloStatus.setText(R.string.manutencao)
                cartao.seloStatus.setTextColor(getColor(R.color.erro))
                cartao.seloStatus.setBackgroundResource(R.drawable.fundo_selo_erro)
                cartao.seloStatus.setCompoundDrawablesRelativeWithIntrinsicBounds(R.drawable.ponto_vermelho, 0, 0, 0)
            }

            cartao.seloStatus.setOnClickListener { alterarStatus(aparelho) }
        }
    }

    private fun alterarStatus(aparelho: Aparelho) {
        val dialogo = BottomSheetDialog(this)
        val folha = FolhaStatusAparelhoBinding.inflate(layoutInflater)
        dialogo.setContentView(folha.root)

        folha.textoDetalhe.text = getString(R.string.detalhe_aparelho, aparelho.nome, aparelho.tipo, aparelho.patrimonio)
        folha.opcaoOperacional.icone.visibility = View.GONE
        folha.opcaoOperacional.textoTitulo.setText(R.string.operacional)
        folha.opcaoOperacional.textoDescricao.setText(R.string.operacional_descricao)
        folha.opcaoManutencao.icone.visibility = View.GONE
        folha.opcaoManutencao.textoTitulo.setText(R.string.manutencao)
        folha.opcaoManutencao.textoDescricao.setText(R.string.manutencao_descricao)

        var operacional = aparelho.operacional
        marcar(folha, operacional)

        folha.opcaoOperacional.root.setOnClickListener {
            operacional = true
            marcar(folha, true)
        }
        folha.opcaoManutencao.root.setOnClickListener {
            operacional = false
            marcar(folha, false)
        }

        folha.botaoFechar.setOnClickListener { dialogo.dismiss() }
        folha.botaoSalvar.setOnClickListener {
            folha.botaoSalvar.isEnabled = false
            Firebase.banco.collection("aparelhos").document(aparelho.id)
                .update("operacional", operacional)
                .addOnSuccessListener {
                    dialogo.dismiss()
                    carregarAparelhos()
                }
        }

        dialogo.show()
    }

    private fun marcar(folha: FolhaStatusAparelhoBinding, operacional: Boolean) {
        desmarcar(folha.opcaoOperacional)
        desmarcar(folha.opcaoManutencao)

        if (operacional) {
            folha.opcaoOperacional.radio.isChecked = true
            folha.opcaoOperacional.root.strokeColor = getColor(R.color.anil)
        } else {
            folha.opcaoManutencao.radio.isChecked = true
            folha.opcaoManutencao.radio.buttonTintList = getColorStateList(R.color.erro)
            folha.opcaoManutencao.root.setCardBackgroundColor(getColor(R.color.erro_suave))
            folha.opcaoManutencao.root.strokeColor = getColor(R.color.erro)
            folha.opcaoManutencao.textoTitulo.setTextColor(getColor(R.color.erro))
        }
    }

    private fun desmarcar(opcao: ItemFormaPagamentoBinding) {
        opcao.radio.isChecked = false
        opcao.radio.buttonTintList = getColorStateList(R.color.anil)
        opcao.root.setCardBackgroundColor(getColor(R.color.branco))
        opcao.root.strokeColor = getColor(R.color.borda)
        opcao.textoTitulo.setTextColor(getColor(R.color.texto_primario))
    }
}
