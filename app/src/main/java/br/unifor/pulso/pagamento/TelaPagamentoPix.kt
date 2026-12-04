package br.unifor.pulso.pagamento

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Intent
import android.os.Bundle
import android.os.CountDownTimer
import android.os.Handler
import android.os.Looper
import androidx.appcompat.app.AppCompatActivity
import br.unifor.pulso.R
import br.unifor.pulso.comum.formatarReais
import br.unifor.pulso.dados.carregarPlano
import br.unifor.pulso.databinding.TelaPagamentoPixBinding

class TelaPagamentoPix : AppCompatActivity() {

    private lateinit var binding: TelaPagamentoPixBinding
    private val espera = Handler(Looper.getMainLooper())
    private var cronometro: CountDownTimer? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = TelaPagamentoPixBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.botaoVoltar.setOnClickListener { finish() }
        binding.botaoCopiar.setOnClickListener { copiarCodigo() }

        carregarPlano { nome, valor ->
            binding.textoNomePlano.text = getString(R.string.plano_academia_nome, nome)
            binding.textoValor.text = formatarReais(valor)
        }

        cronometro = object : CountDownTimer(15 * 60 * 1000L, 1000) {
            override fun onTick(restante: Long) {
                val segundos = restante / 1000
                binding.textoExpira.text = getString(R.string.codigo_expira_em, String.format("%02d:%02d", segundos / 60, segundos % 60))
            }

            override fun onFinish() {
                binding.textoExpira.setText(R.string.codigo_expirado)
                binding.botaoCopiar.isEnabled = false
            }
        }.start()
    }

    override fun onDestroy() {
        super.onDestroy()
        cronometro?.cancel()
        espera.removeCallbacksAndMessages(null)
    }

    private fun copiarCodigo() {
        val areaDeTransferencia = getSystemService(CLIPBOARD_SERVICE) as ClipboardManager
        areaDeTransferencia.setPrimaryClip(ClipData.newPlainText("Pix", getString(R.string.codigo_pix)))

        espera.postDelayed({
            val confirmado = Intent(this, TelaPagamentoConfirmado::class.java)
            confirmado.putExtra("metodo", "Pix")
            startActivity(confirmado)
            finish()
        }, 4000)
    }
}
