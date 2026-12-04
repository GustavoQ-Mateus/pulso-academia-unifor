package br.unifor.pulso.corrida

import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import br.unifor.pulso.R
import br.unifor.pulso.dados.Firebase
import br.unifor.pulso.databinding.ItemEstatisticaCorridaBinding
import br.unifor.pulso.databinding.ItemEstatisticaResumoBinding
import br.unifor.pulso.databinding.TelaCorridaBinding
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class TelaCorrida : AppCompatActivity() {

    private lateinit var binding: TelaCorridaBinding
    private var pausada = false
    private val inicio = System.currentTimeMillis()

    private val minutosPorKm = 6.2
    private val caloriasPorKm = 78

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = TelaCorridaBinding.inflate(layoutInflater)
        setContentView(binding.root)

        preencher(binding.estatisticaDistancia, "0,00 km", R.string.distancia)
        preencher(binding.estatisticaRitmo, "6:12 /km", R.string.ritmo_atual)
        preencher(binding.estatisticaCalorias, "0 kcal", R.string.calorias)

        binding.botaoPausar.setOnClickListener {
            pausada = !pausada
            if (pausada) {
                binding.botaoPausar.setImageResource(R.drawable.icone_reproduzir)
            } else {
                binding.botaoPausar.setImageResource(R.drawable.icone_pausar)
            }
        }

        binding.botaoFinalizar.setOnLongClickListener {
            finalizar()
            true
        }

        binding.botaoVoltar.setOnClickListener { finish() }

        carregarAluno()
    }

    private fun carregarAluno() {
        Firebase.banco.collection("usuarios").document(Firebase.idUsuario).get()
            .addOnSuccessListener { documento ->
                val nome = documento.getString("nome") ?: ""
                binding.textoNomeAluno.text = nome
                binding.textoIniciaisAluno.text = iniciais(nome)
            }
    }

    private fun finalizar() {
        val segundos = (System.currentTimeMillis() - inicio) / 1000
        val distancia = segundos / 60.0 / minutosPorKm
        val calorias = (distancia * caloriasPorKm).toInt()

        val tempo = String.format("%02d:%02d", segundos / 60, segundos % 60)
        val textoDistancia = String.format("%.2f km", distancia).replace('.', ',')

        val corrida = hashMapOf(
            "distancia" to distancia,
            "tempo" to tempo,
            "ritmo" to "6:12 /km",
            "calorias" to calorias,
            "data" to System.currentTimeMillis(),
        )
        Firebase.banco.collection("usuarios").document(Firebase.idUsuario).collection("corridas").add(corrida)

        preencher(binding.resumoDistancia, R.string.distancia, textoDistancia)
        preencher(binding.resumoRitmo, R.string.ritmo_medio, "6:12 /km")
        preencher(binding.resumoTempo, R.string.tempo, tempo)
        preencher(binding.resumoCalorias, R.string.calorias, "$calorias kcal")

        val data = SimpleDateFormat("dd 'de' MMMM 'de' yyyy", Locale("pt", "BR")).format(Date())
        binding.textoDataCorrida.text = data + " · Campus Unifor"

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

    private fun iniciais(nome: String): String {
        val partes = nome.trim().split(" ")
        if (partes.size == 1) {
            return partes[0].take(1).uppercase()
        }
        return (partes[0].take(1) + partes[partes.size - 1].take(1)).uppercase()
    }
}
