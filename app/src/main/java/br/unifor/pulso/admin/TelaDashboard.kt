package br.unifor.pulso.admin

import android.content.Intent
import android.net.ConnectivityManager
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import br.unifor.pulso.R
import br.unifor.pulso.aparelhos.TelaAparelhos
import br.unifor.pulso.comum.configurarNavegacaoAdmin
import br.unifor.pulso.databinding.ItemIndicadorBinding
import br.unifor.pulso.databinding.ItemServicoProcuradoBinding
import br.unifor.pulso.databinding.TelaDashboardBinding
import br.unifor.pulso.relatorio.TelaRelatorio

class TelaDashboard : AppCompatActivity() {

    private lateinit var binding: TelaDashboardBinding

    private val servicos = listOf(
        Pair("Musculação", 100),
        Pair("Circuito Funcional", 82),
        Pair("Pilates", 64),
        Pair("Lutas", 50),
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = TelaDashboardBinding.inflate(layoutInflater)
        setContentView(binding.root)

        configurarNavegacaoAdmin(this, binding.navegacao, R.id.navAdminInicio)

        binding.indicadorAparelhos.root.setOnClickListener {
            startActivity(Intent(this, TelaAparelhos::class.java))
        }
        binding.listaServicos.setOnClickListener {
            startActivity(Intent(this, TelaRelatorio::class.java))
        }

        binding.aulaFuncional.divisor.visibility = View.GONE
        binding.aulaFuncional.textoRotulo.text = "Circuito Funcional"
        binding.aulaFuncional.textoValor.text = "08:00 - 09:00"
        binding.aulaLutas.textoRotulo.text = "Lutas"
        binding.aulaLutas.textoValor.text = "13:00 - 15:00"

        preencher(binding.indicadorUsuarios, R.string.usuarios, R.drawable.icone_grupo, "1.230", "+18% vs mês ant.")
        preencher(binding.indicadorAparelhos, R.string.aparelhos, R.drawable.icone_chave, "102", "+7% vs mês ant.")
        preencher(binding.indicadorAulas, R.string.total_de_aulas, R.drawable.icone_calendario, "36", "+7% vs mês ant.")

        for (servico in servicos) {
            val linha = ItemServicoProcuradoBinding.inflate(layoutInflater, binding.listaServicos, true)
            linha.textoServico.text = servico.first
            linha.barra.progress = servico.second
        }

        binding.botaoTentar.setOnClickListener { conferirInternet() }
        binding.botaoTentarNovamente.setOnClickListener { conferirInternet() }

        conferirInternet()
    }

    private fun conferirInternet() {
        val conexao = getSystemService(CONNECTIVITY_SERVICE) as ConnectivityManager

        if (conexao.activeNetwork != null) {
            binding.indicadores.visibility = View.VISIBLE
            binding.bannerIndisponivel.visibility = View.GONE
            binding.erroIndicadores.visibility = View.GONE
        } else {
            binding.indicadores.visibility = View.GONE
            binding.bannerIndisponivel.visibility = View.VISIBLE
            binding.erroIndicadores.visibility = View.VISIBLE
        }
    }

    private fun preencher(cartao: ItemIndicadorBinding, rotulo: Int, icone: Int, numero: String, variacao: String) {
        cartao.textoRotulo.setText(rotulo)
        cartao.icone.setImageResource(icone)
        cartao.textoNumero.text = numero
        cartao.textoVariacao.text = variacao
    }
}
