package br.unifor.pulso.montartreino

import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import br.unifor.pulso.R
import br.unifor.pulso.comum.mostrarToast
import br.unifor.pulso.databinding.ItemChipDiaBinding
import br.unifor.pulso.databinding.ItemEstatisticaResumoBinding
import br.unifor.pulso.databinding.ItemExercicioMontadoBinding
import br.unifor.pulso.databinding.TelaMontarTreinoBinding

data class ExercicioDoTreino(val nome: String, val series: String, val reps: String, val carga: String, val descanso: String)

class TelaMontarTreino : AppCompatActivity() {

    private lateinit var binding: TelaMontarTreinoBinding

    private val exercicios = mutableListOf(
        ExercicioDoTreino("Agachamento", "4", "12x", "40kg", "60s"),
        ExercicioDoTreino("Leg Press", "4", "12x", "80kg", "60s"),
    )

    private val sugestoes = listOf(
        ExercicioDoTreino("Cadeira Extensora", "3", "12x", "45kg", "60s"),
        ExercicioDoTreino("Stiff", "3", "12x", "30kg", "60s"),
        ExercicioDoTreino("Panturrilha", "4", "15x", "40kg", "45s"),
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = TelaMontarTreinoBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val nome = intent.getStringExtra("nome") ?: "Matheus Lima"
        val matricula = intent.getStringExtra("matricula") ?: "#0001"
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
            if (exercicios.size - 2 < sugestoes.size) {
                exercicios.add(sugestoes[exercicios.size - 2])
                mostrarExercicios()
            }
        }

        binding.botaoSalvar.setOnClickListener { salvar(nome) }

        mostrarExercicios()
    }

    private fun mostrarExercicios() {
        binding.listaExercicios.removeAllViews()

        for (exercicio in exercicios) {
            val cartao = ItemExercicioMontadoBinding.inflate(layoutInflater, binding.listaExercicios, true)
            cartao.textoNome.text = exercicio.nome
            preencher(cartao.colunaSeries, R.string.series_rotulo, exercicio.series)
            preencher(cartao.colunaReps, R.string.reps_rotulo, exercicio.reps)
            preencher(cartao.colunaCarga, R.string.carga_rotulo, exercicio.carga)
            preencher(cartao.colunaDescanso, R.string.descanso_rotulo, exercicio.descanso)
        }
    }

    private fun preencher(coluna: ItemEstatisticaResumoBinding, rotulo: Int, valor: String) {
        coluna.textoRotulo.setText(rotulo)
        coluna.textoValor.text = valor
        coluna.textoValor.textSize = 15f
    }

    private fun salvar(nomeDoAluno: String) {
        val nomeDoTreino = binding.campoNome.text.toString().trim()
        val algumDia = binding.grupoDias.checkedChipIds.isNotEmpty()

        binding.layoutNome.error = null
        if (nomeDoTreino.isEmpty()) {
            binding.layoutNome.error = getString(R.string.erro_nome_treino)
        }
        if (!algumDia) {
            binding.erroDias.visibility = View.VISIBLE
        }

        if (nomeDoTreino.isEmpty() || !algumDia) {
            mostrarToast(binding.root, getString(R.string.preencha_obrigatorios), null, R.drawable.icone_alerta, R.color.erro)
            return
        }

        mostrarToast(binding.root, getString(R.string.treino_salvo, nomeDoAluno), null)
        binding.root.postDelayed({ finish() }, 1200)
    }
}
