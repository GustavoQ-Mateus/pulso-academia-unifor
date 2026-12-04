package br.unifor.pulso.pagamento

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import br.unifor.pulso.R
import br.unifor.pulso.comum.formatarReais
import br.unifor.pulso.dados.carregarPlano
import br.unifor.pulso.databinding.ItemFormaPagamentoBinding
import br.unifor.pulso.databinding.TelaMetodoPagamentoBinding

class TelaMetodoPagamento : AppCompatActivity() {

    private lateinit var binding: TelaMetodoPagamentoBinding
    private var escolhida = "pix"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = TelaMetodoPagamentoBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.botaoVoltar.setOnClickListener { finish() }

        preencher(binding.opcaoPix, R.drawable.icone_qr_code, R.string.pix, R.string.pix_descricao)
        preencher(binding.opcaoBoleto, R.drawable.icone_codigo_barras, R.string.boleto, R.string.boleto_descricao)
        preencher(binding.opcaoCartao, R.drawable.icone_cartao, R.string.cartao_credito, R.string.cartao_descricao)

        binding.opcaoPix.root.setOnClickListener { escolher("pix") }
        binding.opcaoBoleto.root.setOnClickListener { escolher("boleto") }
        binding.opcaoCartao.root.setOnClickListener { escolher("cartao") }
        escolher("pix")

        carregarPlano { nome, valor ->
            binding.textoNomePlano.text = getString(R.string.plano_resumo, nome)
            binding.textoValor.text = formatarReais(valor)
        }

        binding.botaoContinuar.setOnClickListener {
            if (escolhida == "pix") {
                startActivity(Intent(this, TelaPagamentoPix::class.java))
            }
            if (escolhida == "boleto") {
                val confirmado = Intent(this, TelaPagamentoConfirmado::class.java)
                confirmado.putExtra("metodo", "Boleto")
                startActivity(confirmado)
            }
            if (escolhida == "cartao") {
                startActivity(Intent(this, TelaProcessandoPagamento::class.java))
            }
        }
    }

    private fun preencher(opcao: ItemFormaPagamentoBinding, icone: Int, titulo: Int, descricao: Int) {
        opcao.icone.setImageResource(icone)
        opcao.textoTitulo.setText(titulo)
        opcao.textoDescricao.setText(descricao)
    }

    private fun escolher(forma: String) {
        escolhida = forma
        marcar(binding.opcaoPix, forma == "pix")
        marcar(binding.opcaoBoleto, forma == "boleto")
        marcar(binding.opcaoCartao, forma == "cartao")
    }

    private fun marcar(opcao: ItemFormaPagamentoBinding, marcada: Boolean) {
        opcao.radio.isChecked = marcada
        if (marcada) {
            opcao.root.strokeColor = getColor(R.color.anil)
            opcao.root.strokeWidth = 4
        } else {
            opcao.root.strokeColor = getColor(R.color.borda)
            opcao.root.strokeWidth = 3
        }
    }
}
