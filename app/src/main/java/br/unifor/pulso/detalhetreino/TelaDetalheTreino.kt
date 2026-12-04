package br.unifor.pulso.detalhetreino

import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.widget.SeekBar
import androidx.appcompat.app.AppCompatActivity
import br.unifor.pulso.R
import br.unifor.pulso.comum.mostrarToast
import br.unifor.pulso.dados.Exercicio
import br.unifor.pulso.dados.Firebase
import br.unifor.pulso.dados.lerExercicio
import br.unifor.pulso.databinding.ItemExercicioDetalheBinding
import br.unifor.pulso.databinding.TelaDetalheTreinoBinding


class TelaDetalheTreino : AppCompatActivity() {
    private lateinit var binding: TelaDetalheTreinoBinding
    private val exercicios = mutableListOf<Exercicio>()
    private val videos = mutableMapOf<String, String>()
    private val relogio = Handler(Looper.getMainLooper())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = TelaDetalheTreinoBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val grupo = intent.getStringExtra("grupo") ?: ""
        binding.textoGrupo.text = grupo
        binding.botaoVoltar.setOnClickListener { finish() }
        carregarExercicios(grupo)
    }

    private fun carregarExercicios(grupo: String) {
        Firebase.banco.collection("usuarios").document(Firebase.idUsuario).collection("exercicios").get()
            .addOnSuccessListener { resultado ->
                exercicios.clear()
                for (documento in resultado.documents) {
                    if (documento.getString("treino") == grupo) {
                        exercicios.add(lerExercicio(documento))
                        videos[documento.id] = documento.getString("video") ?: ""
                    }
                }
                mostrarExercicios()
            }
    }


    private fun mostrarExercicios() {
        binding.listaExercicios.removeAllViews()
        for (exercicio in exercicios) {
            val item = ItemExercicioDetalheBinding.inflate(layoutInflater, binding.listaExercicios, true)
            item.textoNome.text = exercicio.nome
            item.textoSeries.text = getString(R.string.grupo_series_repeticoes, exercicio.grupo, exercicio.series, exercicio.repeticoes)
            item.textoEquipamentos.text = getString(R.string.equipamentos, exercicio.equipamentos)
            item.botaoDemonstracao.setOnClickListener {
                item.textoEquipamentos.visibility = View.GONE
                item.botaoDemonstracao.visibility = View.GONE
                item.player.visibility = View.VISIBLE
            }
            item.botaoReproduzir.setOnClickListener { mostrarVideo(item, videos[exercicio.id] ?: "") }
        }
    }

    private fun mostrarVideo(item: ItemExercicioDetalheBinding, endereco: String) {
        if (endereco.isBlank()) {
            mostrarToast(binding.root, "Este exercício ainda não tem vídeo", null, R.drawable.icone_alerta, R.color.erro)
            return
        }

        item.botaoReproduzir.visibility = View.GONE
        item.carregando.visibility = View.VISIBLE
        item.video.setVideoURI(Uri.parse(endereco))

        item.video.setOnPreparedListener {
            item.carregando.visibility = View.GONE
            item.controles.visibility = View.VISIBLE
            item.barraProgresso.max = item.video.duration
            item.video.start()
            atualizarTempo(item)
        }

        item.video.setOnErrorListener { _, _, _ ->
            item.carregando.visibility = View.GONE
            item.botaoReproduzir.visibility = View.VISIBLE
            mostrarToast(binding.root, "Não foi possível carregar o vídeo", null, R.drawable.icone_alerta, R.color.erro)
            true
        }

        item.video.setOnCompletionListener {
            item.botaoPausar.setImageResource(R.drawable.icone_reproduzir)
        }

        item.botaoPausar.setOnClickListener {
            if (item.video.isPlaying) {
                item.video.pause()
                item.botaoPausar.setImageResource(R.drawable.icone_reproduzir)
            } else {
                item.video.start()
                item.botaoPausar.setImageResource(R.drawable.icone_pausar)
                atualizarTempo(item)
            }
        }

        item.barraProgresso.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(barra: SeekBar, posicao: Int, doUsuario: Boolean) {
                if (doUsuario) {
                    item.video.seekTo(posicao)
                }
            }

            override fun onStartTrackingTouch(barra: SeekBar) {}

            override fun onStopTrackingTouch(barra: SeekBar) {}
        })
    }

    private fun atualizarTempo(item: ItemExercicioDetalheBinding) {
        item.barraProgresso.progress = item.video.currentPosition
        item.textoTempo.text = getString(R.string.tempo_video, minutos(item.video.currentPosition), minutos(item.video.duration))

        if (item.video.isPlaying) {
            relogio.postDelayed({ atualizarTempo(item) }, 500)
        }
    }

    private fun minutos(milissegundos: Int): String {
        val segundos = milissegundos / 1000
        return String.format("%d:%02d", segundos / 60, segundos % 60)
    }

    override fun onDestroy() {
        super.onDestroy()
        relogio.removeCallbacksAndMessages(null)
    }
}
