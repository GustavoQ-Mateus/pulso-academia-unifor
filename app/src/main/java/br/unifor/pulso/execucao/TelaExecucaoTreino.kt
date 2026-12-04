package br.unifor.pulso.execucao

import android.content.Intent
import android.os.Bundle
import android.os.CountDownTimer
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import br.unifor.pulso.R
import br.unifor.pulso.comum.formatarCarga
import br.unifor.pulso.dados.Exercicio
import br.unifor.pulso.dados.Firebase
import br.unifor.pulso.dados.diasSeguidos
import br.unifor.pulso.dados.lerExercicio
import br.unifor.pulso.databinding.ItemSerieBinding
import br.unifor.pulso.databinding.TelaExecucaoTreinoBinding
import br.unifor.pulso.historico.TelaHistorico

class TelaExecucaoTreino : AppCompatActivity() {

    private lateinit var binding: TelaExecucaoTreinoBinding
    private val exercicios = mutableListOf<Exercicio>()
    private var grupo = ""
    private var atual = 0
    private var serieAtual = 1
    private var descansando = false
    private var cronometro: CountDownTimer? = null
    private val inicio = System.currentTimeMillis()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = TelaExecucaoTreinoBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.botaoFechar.setOnClickListener {
            val resultado = Intent()
            resultado.putExtra("feitos", atual)
            resultado.putExtra("total", exercicios.size)
            setResult(RESULT_OK, resultado)
            finish()
        }

        binding.botaoAcao.setOnClickListener {
            if (descansando) {
                terminarDescanso()
            } else {
                concluirSerie()
            }
        }
        binding.botaoVoltarInicio.setOnClickListener { finish() }
        binding.linkHistorico.setOnClickListener {
            startActivity(Intent(this, TelaHistorico::class.java))
            finish()
        }

        grupo = intent.getStringExtra("grupo") ?: ""
        carregarExercicios()
    }

    override fun onDestroy() {
        super.onDestroy()
        cronometro?.cancel()
    }

    private fun carregarExercicios() {
        Firebase.banco.collection("usuarios").document(Firebase.idUsuario).collection("exercicios").get()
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
        binding.textoTempo.text = minutos(exercicio.descanso)
        binding.anelDescanso.progress = 1000
        binding.botaoAcao.setText(R.string.concluir_serie)

        binding.listaSeries.removeAllViews()
        for (numero in 1..exercicio.series) {
            val serie = ItemSerieBinding.inflate(layoutInflater, binding.listaSeries, true)
            serie.titulo.text = getString(R.string.serie_numero, numero)
            serie.detalhe.text = getString(R.string.carga_repeticoes, formatarCarga(exercicio.carga), exercicio.repeticoes)
            serie.numero.text = numero.toString()
            if (numero == serieAtual) {
                serie.root.setBackgroundResource(R.drawable.fundo_cartao_anil)
                serie.indicador.setBackgroundResource(R.drawable.fundo_circulo_branco)
                serie.numero.setTextColor(getColor(R.color.anil))
                serie.titulo.setTextColor(getColor(R.color.branco))
                serie.detalhe.setTextColor(getColor(R.color.gelo))
            } else {
                serie.indicador.setBackgroundResource(R.drawable.fundo_circulo_contorno)
            }
            if (numero < serieAtual) {
                serie.root.alpha = 0.5f
            }
        }
    }

    private fun concluirSerie() {
        val exercicio = exercicios[atual]
        val ultimaSerie = serieAtual == exercicio.series
        if (ultimaSerie && atual == exercicios.size - 1) {
            concluirTreino()
            return
        }
        if (exercicio.descanso <= 0) {
            avancar()
            return
        }
        comecarDescanso(exercicio.descanso)
    }

    private fun comecarDescanso(segundos: Int) {
        descansando = true
        binding.botaoAcao.setText(R.string.pular_descanso)
        val total = segundos * 1000L
        cronometro = object : CountDownTimer(total, 100) {
            override fun onTick(restante: Long) {
                binding.textoTempo.text = minutos(((restante + 999) / 1000).toInt())
                binding.anelDescanso.progress = (restante * 1000 / total).toInt()
            }

            override fun onFinish() {
                terminarDescanso()
            }
        }.start()
    }

    private fun terminarDescanso() {
        cronometro?.cancel()
        descansando = false
        avancar()
    }

    private fun avancar() {
        if (serieAtual < exercicios[atual].series) {
            serieAtual = serieAtual + 1
        } else {
            atual = atual + 1
            serieAtual = 1
        }
        mostrarExercicio()
    }

    private fun minutos(segundos: Int): String {
        return String.format("%d:%02d", segundos / 60, segundos % 60)
    }

    private fun concluirTreino() {
        val minutos = ((System.currentTimeMillis() - inicio) / 60000).toInt()
        var series = 0
        var volume = 0.0
        for (exercicio in exercicios) {
            series = series + exercicio.series
            volume = volume + exercicio.carga * exercicio.repeticoes * exercicio.series
        }

        val historico = Firebase.banco.collection("usuarios").document(Firebase.idUsuario).collection("historico")
        val treinoFeito = hashMapOf(
            "treino" to "Treino de $grupo",
            "detalhe" to "$minutos min · ${exercicios.size} exercícios",
            "data" to System.currentTimeMillis(),
        )
        historico.add(treinoFeito).addOnSuccessListener { mostrarSequencia() }

        binding.textoResumo.text = getString(R.string.resumo_treino, grupo, minutos)
        binding.textoTotalExercicios.text = exercicios.size.toString()
        binding.textoTotalSeries.text = series.toString()
        binding.textoVolume.text = getString(R.string.volume_kg, formatarCarga(volume))
        binding.textoSequencia.text = ""
        binding.textoMedalha.text = ""
        binding.execucao.visibility = View.GONE
        binding.concluido.visibility = View.VISIBLE
    }

    private fun mostrarSequencia() {
        Firebase.banco.collection("usuarios").document(Firebase.idUsuario).collection("historico").get()
            .addOnSuccessListener { resultado ->
                val datas = mutableListOf<Long>()
                for (documento in resultado.documents) {
                    datas.add(documento.getLong("data") ?: 0)
                }
                val dias = diasSeguidos(datas)
                val faltam = 7 - dias % 7
                binding.textoSequencia.text = resources.getQuantityString(R.plurals.sequencia_de_dias, dias, dias)
                binding.textoMedalha.text = resources.getQuantityString(R.plurals.faltam_dias_medalha, faltam, faltam)
            }
    }
}
