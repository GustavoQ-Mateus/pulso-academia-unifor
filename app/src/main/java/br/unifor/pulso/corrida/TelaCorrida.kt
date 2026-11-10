package br.unifor.pulso.corrida

import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import br.unifor.pulso.R
import br.unifor.pulso.databinding.ItemEstatisticaCorridaBinding
import br.unifor.pulso.databinding.ItemEstatisticaResumoBinding
import br.unifor.pulso.databinding.TelaCorridaBinding

class TelaCorrida : AppCompatActivity() {

    private lateinit var binding: TelaCorridaBinding
    private var pausada = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = TelaCorridaBinding.inflate(layoutInflater)
        setContentView(binding.root)

        preencher(binding.estatisticaDistancia, "1,86 km", R.string.distancia)
        preencher(binding.estatisticaRitmo, "6:05 /km", R.string.ritmo_atual)
        preencher(binding.estatisticaCalorias, "142 kcal", R.string.calorias)

        preencher(binding.resumoDistancia, R.string.distancia, "3,42 km")
        preencher(binding.resumoRitmo, R.string.ritmo_medio, "6:12 /km")
        preencher(binding.resumoTempo, R.string.tempo, "21:15")
        preencher(binding.resumoCalorias, R.string.calorias, "268 kcal")

        binding.botaoPausar.setOnClickListener {
            pausada = !pausada
            if (pausada) {
                binding.botaoPausar.setImageResource(R.drawable.icone_reproduzir)
            } else {
                binding.botaoPausar.setImageResource(R.drawable.icone_pausar)
            }
        }

        binding.botaoFinalizar.setOnLongClickListener {
            mostrarResumo()
            true
        }

        binding.botaoVoltar.setOnClickListener { finish() }
    }

    private fun mostrarResumo() {
        binding.mapa.setImageResource(R.drawable.mapa_campus)
        binding.emAndamento.visibility = View.GONE
        binding.resumo.visibility = View.VISIBLE
    }

    private fun preencher(item: ItemEstatisticaCorridaBinding, valor: String, rotulo: Int) {
        item.textoValor.text = valor
        item.textoRotulo.setText(rotulo)
    }

    private fun preencher(item: ItemEstatisticaResumoBinding, rotulo: Int, valor: String) {
        item.textoRotulo.setText(rotulo)
        item.textoValor.text = valor
    }
}
