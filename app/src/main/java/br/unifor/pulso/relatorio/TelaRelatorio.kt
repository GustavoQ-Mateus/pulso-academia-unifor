package br.unifor.pulso.relatorio

import android.os.Bundle
import android.view.View
import android.widget.LinearLayout
import androidx.appcompat.app.AppCompatActivity
import br.unifor.pulso.R
import br.unifor.pulso.comum.configurarNavegacaoAdmin
import br.unifor.pulso.dados.Firebase
import br.unifor.pulso.databinding.ItemBarraGraficoBinding
import br.unifor.pulso.databinding.ItemLinhaReciboBinding
import br.unifor.pulso.databinding.TelaRelatorioBinding
import java.util.Calendar

class TelaRelatorio : AppCompatActivity() {

    private lateinit var binding: TelaRelatorioBinding

    private val diasDaSemana = listOf(Calendar.MONDAY, Calendar.TUESDAY, Calendar.WEDNESDAY, Calendar.THURSDAY, Calendar.FRIDAY, Calendar.SATURDAY, Calendar.SUNDAY)
    private val letras = listOf("S", "T", "Q", "Q", "S", "S", "D")
    private val checkins = mutableListOf(0, 0, 0, 0, 0, 0, 0)
    private val sessoesPorAluno = mutableListOf<Pair<String, Int>>()
    private var totalDeAlunos = 0
    private var respostas = 0
    private var alunosAtivosNoMes = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = TelaRelatorioBinding.inflate(layoutInflater)
        setContentView(binding.root)

        configurarNavegacaoAdmin(this, binding.navegacao, R.id.navAdminInicio)
        binding.botaoVoltar.setOnClickListener { finish() }

        carregarAlunos()
    }

    private fun carregarAlunos() {
        Firebase.banco.collection("usuarios").get()
            .addOnSuccessListener { resultado ->
                val alunos = mutableListOf<Pair<String, String>>()
                for (documento in resultado.documents) {
                    val professor = documento.getBoolean("professor") ?: false
                    if (!professor) {
                        alunos.add(Pair(documento.id, documento.getString("nome") ?: ""))
                    }
                }

                if (alunos.isEmpty()) {
                    mostrarRelatorio()
                    return@addOnSuccessListener
                }

                totalDeAlunos = alunos.size
                for (aluno in alunos) {
                    Firebase.banco.collection("usuarios").document(aluno.first).collection("historico").get()
                        .addOnSuccessListener { historico ->
                            contarSessoes(aluno.second, historico.documents.size)
                            var treinouNoMes = false
                            for (sessao in historico.documents) {
                                val data = sessao.getLong("data") ?: 0
                                contarDia(data)
                                if (doMesAtual(data)) {
                                    treinouNoMes = true
                                }
                            }
                            if (treinouNoMes) {
                                alunosAtivosNoMes = alunosAtivosNoMes + 1
                            }
                            receberResposta()
                        }
                        .addOnFailureListener { receberResposta() }
                }
            }
    }

    private fun receberResposta() {
        respostas = respostas + 1
        if (respostas == totalDeAlunos) {
            mostrarRelatorio()
        }
    }

    private fun doMesAtual(data: Long): Boolean {
        val agora = Calendar.getInstance()
        val dia = Calendar.getInstance()
        dia.timeInMillis = data
        return dia.get(Calendar.YEAR) == agora.get(Calendar.YEAR) && dia.get(Calendar.MONTH) == agora.get(Calendar.MONTH)
    }

    private fun contarSessoes(nome: String, quantidade: Int) {
        sessoesPorAluno.add(Pair(nome, quantidade))
    }

    private fun contarDia(data: Long) {
        val calendario = Calendar.getInstance()
        calendario.timeInMillis = data
        val posicao = diasDaSemana.indexOf(calendario.get(Calendar.DAY_OF_WEEK))
        checkins[posicao] = checkins[posicao] + 1
    }

    private fun mostrarRelatorio() {
        var adesao = 0
        if (totalDeAlunos > 0) {
            adesao = alunosAtivosNoMes * 100 / totalDeAlunos
        }
        binding.textoAdesao.text = getString(R.string.porcentagem, adesao)

        val densidade = resources.displayMetrics.density
        var maior = 1
        for (quantidade in checkins) {
            if (quantidade > maior) {
                maior = quantidade
            }
        }

        binding.grafico.removeAllViews()
        for (i in letras.indices) {
            val coluna = ItemBarraGraficoBinding.inflate(layoutInflater, binding.grafico, true)
            coluna.textoDia.text = letras[i]
            coluna.barra.layoutParams.height = ((checkins[i] * 94 / maior + 4) * densidade).toInt()
        }

        sessoesPorAluno.sortByDescending { it.second }

        binding.listaAlunos.removeAllViews()
        for (aluno in sessoesPorAluno.take(3)) {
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
