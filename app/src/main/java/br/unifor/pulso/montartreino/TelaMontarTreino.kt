package br.unifor.pulso.montartreino

import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import br.unifor.pulso.R
import br.unifor.pulso.comum.mostrarToast
import br.unifor.pulso.dados.Firebase
import br.unifor.pulso.databinding.ItemChipDiaBinding
import br.unifor.pulso.databinding.ItemEstatisticaResumoBinding
import br.unifor.pulso.databinding.ItemExercicioMontadoBinding
import br.unifor.pulso.databinding.TelaMontarTreinoBinding

data class ExercicioDoTreino(val nome: String, val grupo: String, val series: Int, val repeticoes: Int, val carga: Double)

class TelaMontarTreino : AppCompatActivity() {

    private lateinit var binding: TelaMontarTreinoBinding

    private val exercicios = mutableListOf<ExercicioDoTreino>()
    private val catalogo = mutableListOf<ExercicioDoTreino>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = TelaMontarTreinoBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val id = intent.getStringExtra("id") ?: ""
        val nome = intent.getStringExtra("nome") ?: ""
        val matricula = intent.getStringExtra("matricula") ?: ""
        binding.textoAluno.text = getString(R.string.aluno_matricula, nome, matricula)

        val dias = listOf("S", "T", "Q", "Q", "S", "S", "D")
        for (dia in dias) {
            val chip = ItemChipDiaBinding.inflate(layoutInflater, binding.grupoDias, true).root
            chip.text = dia
            chip.setOnCheckedChangeListener { _, _ -> binding.erroDias.visibility = View.GONE }
        }

        binding.botaoVoltar.setOnClickListener { finish() }
        binding.botaoCancelar.setOnClickListener { finish() }

        binding.botaoAdicionarExercicio.setOnClickListener {
            if (exercicios.size < catalogo.size) {
                exercicios.add(catalogo[exercicios.size])
                mostrarExercicios()
            }
        }

        binding.botaoSalvar.setOnClickListener { salvar(id, nome) }

        carregarCatalogo()
    }

    private fun carregarCatalogo() {
        Firebase.banco.collection("exercicios").get()
            .addOnSuccessListener { resultado ->
                catalogo.clear()
                for (documento in resultado.documents) {
                    val exercicio = ExercicioDoTreino(
                        documento.getString("nome") ?: "",
                        documento.getString("grupo") ?: "",
                        3,
                        12,
                        0.0,
                    )
                    catalogo.add(exercicio)
                }
            }
    }

    private fun mostrarExercicios() {
        binding.listaExercicios.removeAllViews()

        for (exercicio in exercicios) {
            val cartao = ItemExercicioMontadoBinding.inflate(layoutInflater, binding.listaExercicios, true)
            cartao.textoNome.text = exercicio.nome
            preencher(cartao.colunaSeries, R.string.series_rotulo, exercicio.series.toString())
            preencher(cartao.colunaReps, R.string.reps_rotulo, exercicio.repeticoes.toString() + "x")
            preencher(cartao.colunaCarga, R.string.carga_rotulo, exercicio.carga.toInt().toString() + "kg")
            preencher(cartao.colunaDescanso, R.string.descanso_rotulo, "60s")
        }
    }

    private fun preencher(coluna: ItemEstatisticaResumoBinding, rotulo: Int, valor: String) {
        coluna.textoRotulo.setText(rotulo)
        coluna.textoValor.text = valor
        coluna.textoValor.textSize = 15f
    }

    private fun salvar(idDoAluno: String, nomeDoAluno: String) {
        val nomeDoTreino = binding.campoNome.text.toString().trim()
        val algumDia = binding.grupoDias.checkedChipIds.isNotEmpty()

        binding.layoutNome.error = null
        if (nomeDoTreino.isEmpty()) {
            binding.layoutNome.error = getString(R.string.erro_nome_treino)
        }
        if (!algumDia) {
            binding.erroDias.visibility = View.VISIBLE
        }

        if (nomeDoTreino.isEmpty() || !algumDia || exercicios.isEmpty()) {
            mostrarToast(binding.root, getString(R.string.preencha_obrigatorios), null, R.drawable.icone_alerta, R.color.erro)
            return
        }

        val colecao = Firebase.banco.collection("usuarios").document(idDoAluno).collection("exercicios")
        for (exercicio in exercicios) {
            val dados = hashMapOf(
                "treino" to nomeDoTreino,
                "nome" to exercicio.nome,
                "grupo" to exercicio.grupo,
                "carga" to exercicio.carga,
                "series" to exercicio.series,
                "repeticoes" to exercicio.repeticoes,
                "equipamentos" to "",
            )
            colecao.add(dados)
        }

        mostrarToast(binding.root, getString(R.string.treino_salvo, nomeDoAluno), null)
        binding.root.postDelayed({ finish() }, 1200)
    }
}
