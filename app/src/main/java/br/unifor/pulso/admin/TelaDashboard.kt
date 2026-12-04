package br.unifor.pulso.admin

import android.content.Intent
import android.net.ConnectivityManager
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import br.unifor.pulso.R
import br.unifor.pulso.aparelhos.TelaAparelhos
import br.unifor.pulso.comum.configurarNavegacaoAdmin
import br.unifor.pulso.dados.Firebase
import br.unifor.pulso.databinding.ItemIndicadorBinding
import br.unifor.pulso.databinding.ItemServicoProcuradoBinding
import br.unifor.pulso.databinding.TelaDashboardBinding
import br.unifor.pulso.relatorio.TelaRelatorio

class TelaDashboard : AppCompatActivity() {

    private lateinit var binding: TelaDashboardBinding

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

        preencher(binding.indicadorUsuarios, R.string.usuarios, R.drawable.icone_grupo)
        preencher(binding.indicadorAparelhos, R.string.aparelhos, R.drawable.icone_chave)
        preencher(binding.indicadorAulas, R.string.total_de_aulas, R.drawable.icone_calendario)
        binding.aulaFuncional.divisor.visibility = View.GONE

        binding.botaoTentar.setOnClickListener { conferirInternet() }
        binding.botaoTentarNovamente.setOnClickListener { conferirInternet() }
    }

    override fun onResume() {
        super.onResume()
        conferirInternet()
    }

    private fun conferirInternet() {
        val conexao = getSystemService(CONNECTIVITY_SERVICE) as ConnectivityManager

        if (conexao.activeNetwork != null) {
            binding.indicadores.visibility = View.VISIBLE
            binding.bannerIndisponivel.visibility = View.GONE
            binding.erroIndicadores.visibility = View.GONE
            carregarProfessor()
            carregarIndicadores()
        } else {
            mostrarErro()
        }
    }

    private fun mostrarErro() {
        binding.indicadores.visibility = View.GONE
        binding.bannerIndisponivel.visibility = View.VISIBLE
        binding.erroIndicadores.visibility = View.VISIBLE
    }

    private fun carregarProfessor() {
        Firebase.banco.collection("usuarios").document(Firebase.idUsuario).get()
            .addOnSuccessListener { documento ->
                val nome = documento.getString("nome") ?: ""
                binding.textoNomeProfessor.text = nome
                binding.textoIniciaisProfessor.text = iniciais(nome)
            }
    }

    private fun carregarIndicadores() {
        Firebase.banco.collection("usuarios").get()
            .addOnSuccessListener { resultado ->
                var alunos = 0
                for (documento in resultado.documents) {
                    val professor = documento.getBoolean("professor") ?: false
                    if (!professor) {
                        alunos = alunos + 1
                    }
                }
                binding.indicadorUsuarios.textoNumero.text = alunos.toString()
            }
            .addOnFailureListener { mostrarErro() }

        Firebase.banco.collection("aparelhos").get()
            .addOnSuccessListener { resultado ->
                binding.indicadorAparelhos.textoNumero.text = resultado.documents.size.toString()
            }

        Firebase.banco.collection("aulas").get()
            .addOnSuccessListener { resultado ->
                binding.indicadorAulas.textoNumero.text = resultado.documents.size.toString()

                val aulasDoDia = mutableListOf<Pair<String, String>>()
                val servicos = mutableListOf<Pair<String, Int>>()
                for (documento in resultado.documents) {
                    val servico = documento.getString("servico") ?: ""
                    val inscritos = documento.get("inscritos") as? List<*> ?: listOf<String>()
                    aulasDoDia.add(Pair(servico, documento.getString("horario") ?: ""))
                    servicos.add(Pair(servico, inscritos.size))
                }
                servicos.sortByDescending { it.second }

                mostrarAulasDoDia(aulasDoDia)
                mostrarServicos(servicos)
            }
    }

    private fun mostrarAulasDoDia(aulas: List<Pair<String, String>>) {
        binding.aulaFuncional.root.visibility = View.GONE
        binding.aulaLutas.root.visibility = View.GONE

        if (aulas.size > 0) {
            binding.aulaFuncional.root.visibility = View.VISIBLE
            binding.aulaFuncional.textoRotulo.text = aulas[0].first
            binding.aulaFuncional.textoValor.text = aulas[0].second
        }
        if (aulas.size > 1) {
            binding.aulaLutas.root.visibility = View.VISIBLE
            binding.aulaLutas.textoRotulo.text = aulas[1].first
            binding.aulaLutas.textoValor.text = aulas[1].second
        }
    }

    private fun mostrarServicos(servicos: List<Pair<String, Int>>) {
        binding.listaServicos.removeAllViews()
        if (servicos.isEmpty()) {
            return
        }

        val maior = servicos[0].second
        for (servico in servicos.take(4)) {
            val linha = ItemServicoProcuradoBinding.inflate(layoutInflater, binding.listaServicos, true)
            linha.textoServico.text = servico.first
            if (maior > 0) {
                linha.barra.progress = servico.second * 100 / maior
            } else {
                linha.barra.progress = 0
            }
        }
    }

    private fun preencher(cartao: ItemIndicadorBinding, rotulo: Int, icone: Int) {
        cartao.textoRotulo.setText(rotulo)
        cartao.icone.setImageResource(icone)
        cartao.textoNumero.text = "-"
        cartao.textoVariacao.text = ""
    }

    private fun iniciais(nome: String): String {
        val partes = nome.trim().split(" ")
        if (partes.size == 1) {
            return partes[0].take(1).uppercase()
        }
        return (partes[0].take(1) + partes[partes.size - 1].take(1)).uppercase()
    }
}
