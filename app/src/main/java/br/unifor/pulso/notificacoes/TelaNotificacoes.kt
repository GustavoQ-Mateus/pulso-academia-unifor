package br.unifor.pulso.notificacoes

import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import br.unifor.pulso.R
import br.unifor.pulso.comum.configurarNavegacao
import br.unifor.pulso.databinding.ItemNotificacaoBinding
import br.unifor.pulso.databinding.TelaNotificacoesBinding

data class Notificacao(val titulo: String, val descricao: String, val tempo: String, val icone: Int, val lida: Boolean)

class TelaNotificacoes : AppCompatActivity() {

    private lateinit var binding: TelaNotificacoesBinding

    private val notificacoes = listOf(
        Notificacao("Treino de perna hoje", "Faça seu exercício diário", "Há 2 horas", R.drawable.icone_halter, false),
        Notificacao("Treino de peito hoje", "Faça seu exercício diário", "Há 1 dia", R.drawable.icone_halter, true),
        Notificacao("Treino de costas hoje", "Faça seu exercício diário", "Há 2 dias", R.drawable.icone_halter, true),
        Notificacao("Conheça o Funcional", "Faça uma aula experimental", "Há 2 dias", R.drawable.icone_informacao, false),
        Notificacao("Verifique sua conta", "Verificação de conta", "Há 3 dias", R.drawable.icone_circulo, true),
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = TelaNotificacoesBinding.inflate(layoutInflater)
        setContentView(binding.root)

        configurarNavegacao(this, binding.navegacao, R.id.navNotificacoes)

        binding.chipTodas.setOnClickListener {
            binding.areaLista.visibility = View.VISIBLE
            binding.estadoVazio.visibility = View.GONE
        }
        binding.chipNaoLidas.setOnClickListener {
            binding.areaLista.visibility = View.GONE
            binding.estadoVazio.visibility = View.VISIBLE
        }

        for (notificacao in notificacoes) {
            val item = ItemNotificacaoBinding.inflate(layoutInflater, binding.listaNotificacoes, true)
            item.textoTitulo.text = notificacao.titulo
            item.textoDescricao.text = notificacao.descricao
            item.textoTempo.text = notificacao.tempo
            item.icone.setImageResource(notificacao.icone)

            if (notificacao.lida) {
                item.root.setBackgroundResource(R.drawable.fundo_caixa)
                item.icone.setColorFilter(getColor(R.color.texto_secundario))
                item.pontoNaoLida.visibility = View.INVISIBLE
            } else {
                item.icone.setBackgroundResource(R.drawable.fundo_circulo_anil)
                item.icone.setColorFilter(getColor(R.color.branco))
            }
        }
    }
}
