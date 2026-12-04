package br.unifor.pulso.pagamento

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import br.unifor.pulso.R
import br.unifor.pulso.comum.formatarReais
import br.unifor.pulso.dados.carregarPlano
import br.unifor.pulso.databinding.TelaProcessandoPagamentoBinding

class TelaProcessandoPagamento : AppCompatActivity() {

    private lateinit var binding: TelaProcessandoPagamentoBinding
    private val espera = Handler(Looper.getMainLooper())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = TelaProcessandoPagamentoBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.linhaMetodo.divisor.visibility = View.GONE
        binding.linhaMetodo.textoRotulo.setText(R.string.metodo)
        binding.linhaMetodo.textoValor.setText(R.string.cartao_final)
        binding.linhaValor.textoRotulo.setText(R.string.valor)
        carregarPlano { _, valor ->
            binding.linhaValor.textoValor.text = formatarReais(valor)
            binding.textoCartaoValor.text = getString(R.string.cartao_com_valor, formatarReais(valor))
        }
        binding.linhaMotivo.textoRotulo.setText(R.string.motivo)
        binding.linhaMotivo.textoValor.setText(R.string.saldo_insuficiente)
        binding.linhaMotivo.textoValor.setTextColor(getColor(R.color.erro))

        binding.botaoTentarNovamente.setOnClickListener { processar() }
        binding.botaoPagarComPix.setOnClickListener {
            startActivity(Intent(this, TelaPagamentoPix::class.java))
            finish()
        }

        processar()
    }

    override fun onDestroy() {
        super.onDestroy()
        espera.removeCallbacksAndMessages(null)
    }

    private fun processar() {
        binding.processando.visibility = View.VISIBLE
        binding.recusado.visibility = View.GONE

        espera.postDelayed({
            binding.processando.visibility = View.GONE
            binding.recusado.visibility = View.VISIBLE
        }, 2500)
    }
}
