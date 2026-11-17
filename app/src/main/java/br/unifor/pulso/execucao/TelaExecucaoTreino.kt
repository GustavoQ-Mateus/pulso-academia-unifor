package br.unifor.pulso.execucao

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import br.unifor.pulso.R
import br.unifor.pulso.comum.formatarCarga
import br.unifor.pulso.dados.Exercicio
import br.unifor.pulso.dados.Firebase
import br.unifor.pulso.dados.lerExercicio
import br.unifor.pulso.databinding.ItemSerieBinding
import br.unifor.pulso.databinding.TelaExecucaoTreinoBinding
import br.unifor.pulso.historico.TelaHistorico

class TelaExecucaoTreino : AppCompatActivity() {

    private lateinit var binding: TelaExecucaoTreinoBinding
    private val exercicios = mutableListOf<Exercicio>()
    private var grupo = ""
    private var atual = 0
    private val inicio = System.currentTimeMillis()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = TelaExecucaoTreinoBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.textoTempo.text = "0:45"
        binding.anelDescanso.progress = 750

        binding.botaoFechar.setOnClickListener {
            setResult(RESULT_OK)
            finish()
        }

        binding.botaoAcao.setOnClickListener { proximoExercicio() }
        binding.botaoVoltarInicio.setOnClickListener { finish() }
        binding.linkHistorico.setOnClickListener {
            startActivity(Intent(this, TelaHistorico::class.java))
            finish()
        }
        grupo = intent.getStringExtra("grupo") ?: ""
        carregarExercicios()
    }

    private fun carregarExercicios() {
        Firebase.banco.collection("usuarios").document(Firebase.idUsuario).collection("exercicios")
            .get()
            .addOnSuccessListener { resultado ->
                exercicios.clear()
                for (documento in resultado.documents) {
                    if (documento.getString("treino") == grupo) {
                        exercicios.add(lerExercicio(documento))
                    }
                }
                if (exercicios.isNotEmpty()) {
                    mostrarExercicio()
                }
            }
    }

    private fun mostrarExercicio() {
        val exercicio = exercicios[atual]
        binding.textoProgresso.text = getString(R.string.exercicio_de, atual + 1, exercicios.size)
        binding.textoExercicio.text = exercicio.nome
        binding.listaSeries.removeAllViews()

        for (numero in 1..exercicio.series) {
            val serie = ItemSerieBinding.inflate(layoutInflater, binding.listaSeries, true)
            serie.titulo.text = getString(R.string.serie_numero, numero)
            serie.detalhe.text = getString(
                R.string.carga_repeticoes,
                formatarCarga(exercicio.carga),
                exercicio.repeticoes
            )
            serie.numero.text = numero.toString()
            if (numero == 1) {
                serie.root.setBackgroundResource(R.drawable.fundo_cartao_anil)
                serie.indicador.setBackgroundResource(R.drawable.fundo_circulo_branco)
                serie.numero.setTextColor(getColor(R.color.anil))
                serie.titulo.setTextColor(getColor(R.color.branco))
                serie.detalhe.setTextColor(getColor(R.color.gelo))
            } else {
                serie.indicador.setBackgroundResource(R.drawable.fundo_circulo_contorno)
            }
        }
    }

    private fun proximoExercicio() {
        if (atual < exercicios.size - 1) {
            atual = atual + 1
            mostrarExercicio()
        } else {
            concluirTreino()
        }
    }


    private fun concluirTreino() {
        val minutos = ((System.currentTimeMillis() - inicio) / 60000).toInt()
        var series = 0
        var volume = 0.0
        for (exercicio in exercicios) {
            series = series + exercicio.series
            volume = volume + exercicio.carga * exercicio.repeticoes * exercicio.series
        }

        val treinoFeito = hashMapOf(
            "treino" to "Treino de $grupo",
            "detalhe" to "$minutos min · ${exercicios.size} exercícios",
            "data" to System.currentTimeMillis(),
        )
        Firebase.banco.collection("usuarios").document(Firebase.idUsuario).collection("historico").add(treinoFeito)

        binding.textoResumo.text = getString(R.string.resumo_treino, grupo, minutos)
        binding.textoTotalExercicios.text = exercicios.size.toString()
        binding.textoTotalSeries.text = series.toString()
        binding.textoVolume.text = getString(R.string.volume_kg, formatarCarga(volume))
        binding.textoSequencia.text = resources.getQuantityString(R.plurals.sequencia_de_dias, 5, 5)
        binding.textoMedalha.text = resources.getQuantityString(R.plurals.faltam_dias_medalha, 2, 2)
        binding.execucao.visibility = View.GONE
        binding.concluido.visibility = View.VISIBLE
    }
}
