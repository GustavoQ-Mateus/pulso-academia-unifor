package br.unifor.pulso.pagamento

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import br.unifor.pulso.R
import br.unifor.pulso.comum.formatarReais
import br.unifor.pulso.dados.Firebase
import br.unifor.pulso.dados.carregarPlano
import br.unifor.pulso.databinding.ItemLinhaReciboBinding
import br.unifor.pulso.databinding.TelaPagamentoConfirmadoBinding
import br.unifor.pulso.inicio.TelaInicio
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class TelaPagamentoConfirmado : AppCompatActivity() {

    private lateinit var binding: TelaPagamentoConfirmadoBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = TelaPagamentoConfirmadoBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val metodo = intent.getStringExtra("metodo") ?: "Pix"
        val hoje = Calendar.getInstance()
        val data = SimpleDateFormat("dd/MM/yyyy · HH:mm", Locale.getDefault()).format(hoje.time)

        val renovacao = Calendar.getInstance()
        renovacao.add(Calendar.MONTH, 1)
        val dataDaRenovacao = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(renovacao.time)

        binding.linhaPlano.divisor.visibility = View.GONE
        preencher(binding.linhaPlano, R.string.plano, "")
        preencher(binding.linhaValor, R.string.valor, "")
        preencher(binding.linhaMetodo, R.string.metodo, metodo)
        preencher(binding.linhaData, R.string.data, data)
        preencher(binding.linhaTransacao, R.string.id_transacao, "...")

        binding.botaoVoltarInicio.setOnClickListener {
            val intent = Intent(this, TelaInicio::class.java)
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
            startActivity(intent)
        }

        carregarPlano { nome, valor ->
            binding.linhaPlano.textoValor.text = nome
            binding.linhaValor.textoValor.text = formatarReais(valor)
            salvarPagamento(nome, formatarReais(valor), metodo, data, dataDaRenovacao)
        }
    }

    private fun salvarPagamento(plano: String, valor: String, metodo: String, data: String, dataDaRenovacao: String) {
        val usuario = Firebase.banco.collection("usuarios").document(Firebase.idUsuario)
        val pagamento = hashMapOf(
            "plano" to plano,
            "valor" to valor,
            "metodo" to metodo,
            "data" to data,
        )

        usuario.collection("pagamentos").add(pagamento)
            .addOnSuccessListener { referencia ->
                binding.linhaTransacao.textoValor.text = "#" + referencia.id.take(9).uppercase()
                usuario.update("renovacaoDoPlano", dataDaRenovacao)
            }
    }

    private fun preencher(linha: ItemLinhaReciboBinding, rotulo: Int, valor: String) {
        linha.textoRotulo.setText(rotulo)
        linha.textoValor.text = valor
    }
}
