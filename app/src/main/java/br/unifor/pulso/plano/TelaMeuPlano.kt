package br.unifor.pulso.plano

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import br.unifor.pulso.R
import br.unifor.pulso.comum.formatarReais
import br.unifor.pulso.dados.Firebase
import br.unifor.pulso.dados.carregarPlano
import br.unifor.pulso.databinding.TelaMeuPlanoBinding
import br.unifor.pulso.pagamento.TelaMetodoPagamento

class TelaMeuPlano : AppCompatActivity() {

    private lateinit var binding: TelaMeuPlanoBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = TelaMeuPlanoBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.botaoVoltar.setOnClickListener { finish() }
        binding.botaoRenovar.setOnClickListener {
            startActivity(Intent(this, TelaMetodoPagamento::class.java))
        }
    }

    override fun onResume() {
        super.onResume()
        carregarPlano()
    }

    private fun carregarPlano() {
        carregarPlano { nome, valor ->
            binding.textoNomePlano.text = getString(R.string.plano_titulo, nome.uppercase())
            binding.textoValor.text = getString(R.string.valor_mensal, formatarReais(valor))
        }
        Firebase.banco.collection("usuarios").document(Firebase.idUsuario).get()
            .addOnSuccessListener { documento ->
                val renovacao = documento.getString("renovacaoDoPlano") ?: ""
                if (renovacao.isBlank()) {
                    binding.textoStatus.setText(R.string.sem_plano)
                } else {
                    binding.textoStatus.text = getString(R.string.status_plano, renovacao)
                }
            }
    }
}
