package br.unifor.pulso.agenda

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import br.unifor.pulso.R
import br.unifor.pulso.comum.configurarNavegacao
import br.unifor.pulso.dados.DadosMockados
import br.unifor.pulso.databinding.ItemCompromissoBinding
import br.unifor.pulso.databinding.ItemDiaSemanaBinding
import br.unifor.pulso.databinding.TelaAgendaBinding

data class Compromisso(val hora: String, val titulo: String, val detalhe: String, val ehTreino: Boolean)

class TelaAgenda : AppCompatActivity() {

    private lateinit var binding: TelaAgendaBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = TelaAgendaBinding.inflate(layoutInflater)
        setContentView(binding.root)

        configurarNavegacao(this, binding.navegacao, R.id.navAulas)

        val letras = listOf("S", "T", "Q", "Q", "S", "S", "D")
        for (i in letras.indices) {
            val dia = ItemDiaSemanaBinding.inflate(layoutInflater, binding.listaDias, true)
            val numero = 16 + i
            dia.textoLetra.text = letras[i]
            dia.textoNumero.text = numero.toString()

            if (numero == 19) {
                dia.textoNumero.setBackgroundResource(R.drawable.fundo_circulo_anil)
                dia.textoNumero.setTextColor(getColor(R.color.branco))
            }
        }

    }

    override fun onResume() {
        super.onResume()
        binding.listaCompromissos.removeAllViews()

        val compromissos = mutableListOf(Compromisso("07:00", "Treino de Perna", "Musculação · 48 min estimado", true))
        for (aula in DadosMockados.aulas) {
            if (aula.inscrito) {
                val hora = aula.horario.substringBefore(" ")
                compromissos.add(Compromisso(hora, "Aula de " + aula.servico, "Instrutor " + aula.instrutor + " · " + aula.sala, false))
            }
        }

        for (compromisso in compromissos) {
            val item = ItemCompromissoBinding.inflate(layoutInflater, binding.listaCompromissos, true)
            item.textoHora.text = compromisso.hora
            item.textoTitulo.text = compromisso.titulo
            item.textoDetalhe.text = compromisso.detalhe

            if (compromisso.ehTreino) {
                item.icone.setBackgroundResource(R.drawable.fundo_quadrado_anil)
                item.icone.setImageResource(R.drawable.icone_halter)
                item.icone.setColorFilter(getColor(R.color.branco))
            } else {
                item.icone.setBackgroundResource(R.drawable.fundo_quadrado_azul)
                item.icone.setImageResource(R.drawable.icone_calendario)
                item.icone.setColorFilter(getColor(R.color.anil))
            }
        }
    }
}
