package br.unifor.pulso.avaliacao

import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import br.unifor.pulso.R
import br.unifor.pulso.comum.configurarNavegacao
import br.unifor.pulso.comum.formatarCarga
import br.unifor.pulso.dados.Firebase
import br.unifor.pulso.databinding.ItemDobraBinding
import br.unifor.pulso.databinding.TelaAvaliacaoFisicaBinding

class Avaliacao(
    val mes: String,
    val peso: Double,
    val altura: Double,
    val gordura: Long,
    val triceps: Long,
    val subescapular: Long,
    val suprailiaca: Long,
    val abdominal: Long,
    val data: Long,
)

class TelaAvaliacaoFisica : AppCompatActivity() {

    private lateinit var binding: TelaAvaliacaoFisicaBinding

    private val avaliacoes = mutableListOf<Avaliacao>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = TelaAvaliacaoFisicaBinding.inflate(layoutInflater)
        setContentView(binding.root)
        configurarNavegacao(this, binding.navegacao, R.id.navPerfil)

        binding.botaoVoltar.setOnClickListener { finish() }
        binding.medidaPeso.textoRotulo.setText(R.string.peso)
        binding.medidaAltura.textoRotulo.setText(R.string.altura)
        binding.medidaImc.textoRotulo.setText(R.string.imc)
        binding.medidaGordura.textoRotulo.setText(R.string.gordura)

        carregarAvaliacoes()
    }

    private fun carregarAvaliacoes() {
        Firebase.banco.collection("usuarios").document(Firebase.idUsuario).collection("avaliacoes").get()
            .addOnSuccessListener { resultado ->
                avaliacoes.clear()
                for (documento in resultado.documents) {
                    val avaliacao = Avaliacao(
                        documento.getString("mes") ?: "",
                        documento.getDouble("peso") ?: 0.0,
                        documento.getDouble("altura") ?: 0.0,
                        documento.getLong("gordura") ?: 0,
                        documento.getLong("triceps") ?: 0,
                        documento.getLong("subescapular") ?: 0,
                        documento.getLong("suprailiaca") ?: 0,
                        documento.getLong("abdominal") ?: 0,
                        documento.getLong("data") ?: 0,
                    )
                    avaliacoes.add(avaliacao)
                }
                avaliacoes.sortBy { it.data }

                if (avaliacoes.isNotEmpty()) {
                    mostrarAvaliacoes()
                }
            }
    }

    private fun mostrarAvaliacoes() {
        val ultima = avaliacoes[avaliacoes.size - 1]
        val imc = ultima.peso / (ultima.altura * ultima.altura)

        binding.medidaPeso.textoValor.text = formatarCarga(ultima.peso) + " kg"
        binding.medidaAltura.textoValor.text = formatarCarga(ultima.altura) + " m"
        binding.medidaImc.textoValor.text = String.format("%.1f", imc).replace('.', ',')
        binding.medidaGordura.textoValor.text = "${ultima.gordura}%"

        val evolucaoDoPeso = mutableListOf<Pair<String, Double>>()
        for (avaliacao in avaliacoes) {
            evolucaoDoPeso.add(Pair(avaliacao.mes, avaliacao.peso))
        }
        binding.grafico.mostrar(evolucaoDoPeso)

        val dobrasCutaneas = listOf(
            Pair("Tríceps", ultima.triceps),
            Pair("Subescapular", ultima.subescapular),
            Pair("Suprailíaca", ultima.suprailiaca),
            Pair("Abdominal", ultima.abdominal),
        )

        binding.listaDobras.removeAllViews()
        for (dobra in dobrasCutaneas) {
            val linha = ItemDobraBinding.inflate(layoutInflater, binding.listaDobras, true)
            linha.textoNome.text = dobra.first
            linha.textoValor.text = "${dobra.second} mm"
            if (dobra == dobrasCutaneas[0]) {
                linha.divisor.visibility = View.GONE
            }
        }
    }
}
