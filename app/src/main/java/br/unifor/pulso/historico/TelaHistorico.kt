package br.unifor.pulso.historico

import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import br.unifor.pulso.R
import br.unifor.pulso.comum.configurarNavegacao
import br.unifor.pulso.databinding.ItemSessaoBinding
import br.unifor.pulso.databinding.TelaHistoricoBinding

data class TreinoFeito(val periodo: String, val treino: String, val detalhe: String, val quando: String)

class TelaHistorico : AppCompatActivity() {

    private lateinit var binding: TelaHistoricoBinding

    private val historico = mutableListOf<TreinoFeito>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = TelaHistoricoBinding.inflate(layoutInflater)
        setContentView(binding.root)

        configurarNavegacao(this, binding.navegacao, R.id.navTreinos)
        binding.botaoTreinoDeHoje.setOnClickListener { finish() }

        if (historico.isEmpty()) {
            binding.comSessoes.visibility = View.GONE
            binding.semSessoes.visibility = View.VISIBLE
            return
        }

        binding.textoSequencia.text = resources.getQuantityString(R.plurals.dias_seguidos, 5, 5)

        var ultimoPeriodo = ""
        for (feito in historico) {
            if (feito.periodo != ultimoPeriodo) {
                val titulo = layoutInflater.inflate(R.layout.item_titulo_periodo, binding.listaSessoes, false) as TextView
                titulo.text = feito.periodo
                binding.listaSessoes.addView(titulo)
                ultimoPeriodo = feito.periodo
            }

            val item = ItemSessaoBinding.inflate(layoutInflater, binding.listaSessoes, true)
            item.textoTreino.text = feito.treino
            item.textoDetalhe.text = feito.detalhe
            item.textoQuando.text = feito.quando
            
        }
    }
}
