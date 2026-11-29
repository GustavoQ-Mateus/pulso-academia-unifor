package br.unifor.pulso.pagamento

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.appcompat.app.AppCompatActivity
import br.unifor.pulso.R
import br.unifor.pulso.databinding.TelaPagamentoPixBinding

class TelaPagamentoPix : AppCompatActivity() {

    private val espera = Handler(Looper.getMainLooper())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val binding = TelaPagamentoPixBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.botaoVoltar.setOnClickListener { finish() }

        binding.botaoCopiar.setOnClickListener {
            val areaDeTransferencia = getSystemService(CLIPBOARD_SERVICE) as ClipboardManager
            areaDeTransferencia.setPrimaryClip(ClipData.newPlainText("Pix", getString(R.string.codigo_pix)))
        }

        espera.postDelayed({
            val confirmado = Intent(this, TelaPagamentoConfirmado::class.java)
            confirmado.putExtra("metodo", "Pix")
            startActivity(confirmado)
            finish()
        }, 4000)
    }

    override fun onDestroy() {
        super.onDestroy()
        espera.removeCallbacksAndMessages(null)
    }
}
