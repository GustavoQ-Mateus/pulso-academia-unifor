package br.unifor.pulso.notificacoes

import android.os.Bundle
import android.text.format.DateUtils
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import br.unifor.pulso.R
import br.unifor.pulso.comum.configurarNavegacao
import br.unifor.pulso.dados.Firebase
import br.unifor.pulso.databinding.ItemNotificacaoBinding
import br.unifor.pulso.databinding.TelaNotificacoesBinding

data class Notificacao(val id: String, val titulo: String, val descricao: String, val data: Long, val tipo: String, val lida: Boolean)

class TelaNotificacoes : AppCompatActivity() {

    private lateinit var binding: TelaNotificacoesBinding
    private val notificacoes = mutableListOf<Notificacao>()
    private var soNaoLidas = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = TelaNotificacoesBinding.inflate(layoutInflater)
        setContentView(binding.root)

        configurarNavegacao(this, binding.navegacao, R.id.navNotificacoes)

        binding.chipTodas.setOnClickListener {
            soNaoLidas = false
            mostrarNotificacoes()
        }
        binding.chipNaoLidas.setOnClickListener {
            soNaoLidas = true
            mostrarNotificacoes()
        }
    }

    override fun onResume() {
        super.onResume()
        carregarNotificacoes()
    }

    private fun carregarNotificacoes() {
        Firebase.banco.collection("usuarios").document(Firebase.idUsuario).collection("notificacoes").get()
            .addOnSuccessListener { resultado ->
                notificacoes.clear()
                for (documento in resultado.documents) {
                    val notificacao = Notificacao(
                        documento.id,
                        documento.getString("titulo") ?: "",
                        documento.getString("descricao") ?: "",
                        documento.getLong("data") ?: 0,
                        documento.getString("tipo") ?: "",
                        documento.getBoolean("lida") ?: false,
                    )
                    notificacoes.add(notificacao)
                }
                notificacoes.sortByDescending { it.data }
                mostrarNotificacoes()
            }
    }

    private fun mostrarNotificacoes() {
        binding.listaNotificacoes.removeAllViews()

        val visiveis = mutableListOf<Notificacao>()
        for (notificacao in notificacoes) {
            if (!soNaoLidas || !notificacao.lida) {
                visiveis.add(notificacao)
            }
        }

        if (visiveis.isEmpty()) {
            binding.areaLista.visibility = View.GONE
            binding.estadoVazio.visibility = View.VISIBLE
            return
        }
        binding.areaLista.visibility = View.VISIBLE
        binding.estadoVazio.visibility = View.GONE

        for (notificacao in visiveis) {
            val item = ItemNotificacaoBinding.inflate(layoutInflater, binding.listaNotificacoes, true)
            item.textoTitulo.text = notificacao.titulo
            item.textoDescricao.text = notificacao.descricao
            item.textoTempo.text = DateUtils.getRelativeTimeSpanString(notificacao.data)

            if (notificacao.tipo == "treino") {
                item.icone.setImageResource(R.drawable.icone_halter)
            } else if (notificacao.tipo == "aula") {
                item.icone.setImageResource(R.drawable.icone_informacao)
            } else {
                item.icone.setImageResource(R.drawable.icone_circulo)
            }

            if (notificacao.lida) {
                item.root.setBackgroundResource(R.drawable.fundo_caixa)
                item.icone.setColorFilter(getColor(R.color.texto_secundario))
                item.pontoNaoLida.visibility = View.INVISIBLE
            } else {
                item.icone.setBackgroundResource(R.drawable.fundo_circulo_anil)
                item.icone.setColorFilter(getColor(R.color.branco))
                item.root.setOnClickListener { marcarComoLida(notificacao) }
            }
        }
    }

    private fun marcarComoLida(notificacao: Notificacao) {
        Firebase.banco.collection("usuarios").document(Firebase.idUsuario)
            .collection("notificacoes").document(notificacao.id)
            .update("lida", true)
            .addOnSuccessListener { carregarNotificacoes() }
    }
}
