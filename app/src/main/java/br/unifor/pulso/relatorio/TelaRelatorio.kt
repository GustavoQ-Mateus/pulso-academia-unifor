package br.unifor.pulso.relatorio

import android.os.Bundle
import android.view.View
import android.widget.LinearLayout
import androidx.appcompat.app.AppCompatActivity
import br.unifor.pulso.R
import br.unifor.pulso.comum.configurarNavegacaoAdmin
import br.unifor.pulso.databinding.ItemBarraGraficoBinding
import br.unifor.pulso.databinding.ItemLinhaReciboBinding
import br.unifor.pulso.databinding.TelaRelatorioBinding

class TelaRelatorio : AppCompatActivity() {

    private val checkins = listOf(
        Pair("S", 50),
        Pair("T", 84),
        Pair("Q", 70),
        Pair("Q", 94),
        Pair("S", 80),
        Pair("S", 40),
        Pair("D", 20),
    )

    private val maisFrequentes = listOf(
        Pair("Carla Luz", 22),
        Pair("Matheus Lima", 19),
        Pair("Arthur Diógenes", 17),
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val binding = TelaRelatorioBinding.inflate(layoutInflater)
        setContentView(binding.root)

        configurarNavegacaoAdmin(this, binding.navegacao, R.id.navAdminInicio)
        binding.botaoVoltar.setOnClickListener { finish() }

        val densidade = resources.displayMetrics.density
        for (dia in checkins) {
            val coluna = ItemBarraGraficoBinding.inflate(layoutInflater, binding.grafico, true)
            coluna.textoDia.text = dia.first
            coluna.barra.layoutParams.height = (dia.second * densidade).toInt()
        }

        for (aluno in maisFrequentes) {
            val linha = ItemLinhaReciboBinding.inflate(layoutInflater, binding.listaAlunos, false)
            linha.divisor.visibility = View.GONE
            linha.root.setBackgroundResource(R.drawable.fundo_caixa)
            linha.textoRotulo.text = aluno.first
            linha.textoRotulo.setTextColor(getColor(R.color.texto_primario))
            linha.textoValor.text = getString(R.string.sessoes, aluno.second)
            linha.textoValor.setTextColor(getColor(R.color.anil))

            val margem = linha.root.layoutParams as LinearLayout.LayoutParams
            margem.topMargin = (8 * densidade).toInt()
            binding.listaAlunos.addView(linha.root)
        }
    }
}
