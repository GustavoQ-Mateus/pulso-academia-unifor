package br.unifor.pulso.historico

import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import br.unifor.pulso.R
import br.unifor.pulso.comum.configurarNavegacao
import br.unifor.pulso.dados.Firebase
import br.unifor.pulso.databinding.ItemSessaoBinding
import br.unifor.pulso.databinding.TelaHistoricoBinding
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit

data class TreinoFeito(val treino: String, val detalhe: String, val data: Long)
class TelaHistorico : AppCompatActivity() {

    private lateinit var binding: TelaHistoricoBinding
    private val historico = mutableListOf<TreinoFeito>()
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = TelaHistoricoBinding.inflate(layoutInflater)
        setContentView(binding.root)
        configurarNavegacao(this, binding.navegacao, R.id.navTreinos)
        binding.botaoTreinoDeHoje.setOnClickListener { finish() }
        carregarHistorico()
    }
    private fun carregarHistorico() {
        Firebase.banco.collection("usuarios").document(Firebase.idUsuario).collection("historico").get()
            .addOnSuccessListener { resultado ->
                historico.clear()
                for (documento in resultado.documents) {
                    val feito = TreinoFeito(
                        documento.getString("treino") ?: "",
                        documento.getString("detalhe") ?: "",
                        documento.getLong("data") ?: 0,
                    )
                    historico.add(feito)
                }
                historico.sortByDescending { it.data }
                mostrarHistorico()
            }
            .addOnFailureListener { mostrarHistorico()}
    }

    private fun mostrarHistorico() {
        if (historico.isEmpty()) {
            binding.comSessoes.visibility = View.GONE
            binding.semSessoes.visibility = View.VISIBLE
            return
        }
        binding.comSessoes.visibility = View.VISIBLE
        binding.semSessoes.visibility = View.GONE

        val dias = diasSeguidos()
        binding.textoSequencia.text =
            resources.getQuantityString(R.plurals.dias_seguidos, dias, dias)
        binding.listaSessoes.removeAllViews()

        var ultimoPeriodo = ""
        for (feito in historico) {
            val periodo = periodo(feito.data)
            if (periodo != ultimoPeriodo) {
                val titulo = layoutInflater.inflate(R.layout.item_titulo_periodo, binding.listaSessoes, false) as TextView
                titulo.text = periodo
                binding.listaSessoes.addView(titulo)
                ultimoPeriodo = periodo
            }
            val item = ItemSessaoBinding.inflate(layoutInflater, binding.listaSessoes, true)
            item.textoTreino.text = feito.treino
            item.textoDetalhe.text = feito.detalhe
            item.textoQuando.text = quando(feito.data)
        }
    }

    private fun dia(data: Long): LocalDate {
        return Instant.ofEpochMilli(data).atZone(ZoneId.systemDefault()).toLocalDate()
    }

    private fun diasAtras(data: Long): Long {
        return ChronoUnit.DAYS.between(dia(data), LocalDate.now())
    }

    private fun periodo(data: Long): String {
        val dias = diasAtras(data)
        if (dias == 0L) return "HOJE"
        if (dias == 1L) return "ONTEM"
        if (dias < 7) return "ESTA SEMANA"
        return "ANTERIORES"
    }


    private fun quando(data: Long): String {
        if (diasAtras(data) <= 1) {
            return Instant.ofEpochMilli(data).atZone(ZoneId.systemDefault()).format(DateTimeFormatter.ofPattern("HH:mm"))
        }
        val semana = listOf("Seg", "Ter", "Qua", "Qui", "Sex", "Sáb", "Dom")
        return semana[dia(data).dayOfWeek.value - 1]
    }

    private fun diasSeguidos(): Int {
        val diasComTreino = mutableListOf<LocalDate>()
        for (feito in historico) {
            diasComTreino.add(dia(feito.data))
        }

        var dia = LocalDate.now()
        var total = 0
        while (diasComTreino.contains(dia)) {
            total = total + 1
            dia = dia.minusDays(1)
        }
        return total
    }



}