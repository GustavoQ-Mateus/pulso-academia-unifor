package br.unifor.pulso.agenda

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import br.unifor.pulso.R
import br.unifor.pulso.comum.configurarNavegacao
import br.unifor.pulso.dados.Firebase
import br.unifor.pulso.databinding.ItemCompromissoBinding
import br.unifor.pulso.databinding.ItemDiaSemanaBinding
import br.unifor.pulso.databinding.TelaAgendaBinding

data class Compromisso(val hora: String, val titulo: String, val detalhe: String)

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
        carregarCompromissos()
    }

    private fun carregarCompromissos() {
        Firebase.banco.collection("aulas").get()
            .addOnSuccessListener { resultado ->
                val compromissos = mutableListOf<Compromisso>()

                for (documento in resultado.documents) {
                    val inscritos = documento.get("inscritos") as? List<*> ?: listOf<String>()
                    if (inscritos.contains(Firebase.idUsuario)) {
                        val horario = documento.getString("horario") ?: ""
                        val servico = documento.getString("servico") ?: ""
                        val instrutor = documento.getString("instrutor") ?: ""
                        val sala = documento.getString("sala") ?: ""
                        compromissos.add(Compromisso(horario.substringBefore(" "), "Aula de " + servico, "Instrutor " + instrutor + " · " + sala))
                    }
                }

                mostrarCompromissos(compromissos)
            }
    }

    private fun mostrarCompromissos(compromissos: List<Compromisso>) {
        binding.listaCompromissos.removeAllViews()

        for (compromisso in compromissos) {
            val item = ItemCompromissoBinding.inflate(layoutInflater, binding.listaCompromissos, true)
            item.textoHora.text = compromisso.hora
            item.textoTitulo.text = compromisso.titulo
            item.textoDetalhe.text = compromisso.detalhe
            item.icone.setBackgroundResource(R.drawable.fundo_quadrado_azul)
            item.icone.setImageResource(R.drawable.icone_calendario)
            item.icone.setColorFilter(getColor(R.color.anil))
        }
    }
}
