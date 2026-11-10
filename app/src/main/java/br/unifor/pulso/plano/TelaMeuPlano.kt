package br.unifor.pulso.plano

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import br.unifor.pulso.R
import br.unifor.pulso.dados.DadosMockados
import br.unifor.pulso.databinding.TelaMeuPlanoBinding
import br.unifor.pulso.pagamento.TelaMetodoPagamento

class TelaMeuPlano : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val binding = TelaMeuPlanoBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.botaoVoltar.setOnClickListener { finish() }
        binding.botaoRenovar.setOnClickListener {
            startActivity(Intent(this, TelaMetodoPagamento::class.java))
        }
        binding.textoStatus.text = getString(R.string.status_plano, DadosMockados.renovacaoDoPlano)
    }
}
