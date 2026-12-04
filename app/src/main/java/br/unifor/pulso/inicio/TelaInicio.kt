package br.unifor.pulso.inicio

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import br.unifor.pulso.R
import br.unifor.pulso.comum.configurarNavegacao
import br.unifor.pulso.comum.formatarCarga
import br.unifor.pulso.corrida.TelaPermissaoLocalizacao
import br.unifor.pulso.dados.Exercicio
import br.unifor.pulso.dados.Firebase
import br.unifor.pulso.dados.Treino
import br.unifor.pulso.dados.lerExercicio
import br.unifor.pulso.databinding.ItemExercicioDiaBinding
import br.unifor.pulso.databinding.ItemProximoTreinoBinding
import br.unifor.pulso.databinding.TelaInicioBinding
import br.unifor.pulso.detalhetreino.TelaDetalheTreino
import br.unifor.pulso.execucao.TelaExecucaoTreino
import br.unifor.pulso.notificacoes.TelaNotificacoes
import br.unifor.pulso.treinos.FolhaEditarCarga
import com.google.android.material.snackbar.Snackbar
import java.util.Calendar

class TelaInicio : AppCompatActivity() {
    private lateinit var binding: TelaInicioBinding
    private val treinos = mutableListOf<Treino>()
    private val abrirTreino = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { resultado ->
        if (resultado.resultCode == Activity.RESULT_OK) {
            val feitos = resultado.data?.getIntExtra("feitos", 0) ?: 0
            val total = resultado.data?.getIntExtra("total", 0) ?: 0
            mostrarTreinoIncompleto(feitos, total)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = TelaInicioBinding.inflate(layoutInflater)
        setContentView(binding.root)

        configurarNavegacao(this, binding.navegacao, R.id.navInicio)

        val hora = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        if (hora < 12) {
            binding.textoSaudacao.setText(R.string.bom_dia)
        } else if (hora < 18) {
            binding.textoSaudacao.setText(R.string.boa_tarde)
        } else {
            binding.textoSaudacao.setText(R.string.boa_noite)
        }
        binding.botaoConversa.setOnClickListener { abrirFolhaConversar(this) }
        binding.botaoFalarProfessor.setOnClickListener { abrirFolhaConversar(this) }

        binding.botaoNotificacoes.setOnClickListener {
            startActivity(Intent(this, TelaNotificacoes::class.java))
        }
        binding.cartaoCorrida.setOnClickListener {
            startActivity(Intent(this, TelaPermissaoLocalizacao::class.java))
        }
    }

    override fun onResume() {
        super.onResume()
        carregarNome()
        carregarTreinos()
    }

    private fun carregarNome() {
        Firebase.banco.collection("usuarios").document(Firebase.idUsuario).get()
            .addOnSuccessListener { documento ->
                binding.textoNome.text = documento.getString("nome")
            }
    }

    private fun carregarTreinos() {
        Firebase.banco.collection("usuarios").document(Firebase.idUsuario).collection("exercicios").get()
            .addOnSuccessListener { resultado ->
                treinos.clear()
                for (documento in resultado.documents) {
                    val nomeDoTreino = documento.getString("treino") ?: ""
                    adicionarNoTreino(nomeDoTreino, lerExercicio(documento))
                }
                mostrarTreinos()
            }
            .addOnFailureListener { mostrarTreinos() }
    }

    private fun adicionarNoTreino(nomeDoTreino: String, exercicio: Exercicio) {
        for (treino in treinos) {
            if (treino.grupo == nomeDoTreino) {
                treino.exercicios = treino.exercicios + exercicio
                return
            }
        }
        treinos.add(Treino(grupo = nomeDoTreino, exercicios = listOf(exercicio)))
    }

    private fun mostrarTreinos() {
        binding.esqueleto.root.visibility = View.GONE
        binding.conteudo.visibility = View.VISIBLE

        if (treinos.isEmpty()) {
            binding.comTreino.visibility = View.GONE
            binding.semTreino.visibility = View.VISIBLE
        } else {
            binding.comTreino.visibility = View.VISIBLE
            binding.semTreino.visibility = View.GONE
            mostrarTreinoDoDia()
        }
    }

    private fun mostrarTreinoDoDia() {
        val treino = treinos[0]
        binding.textoGrupoDoDia.text = treino.grupo
        binding.botaoIniciar.setOnClickListener { abrirTreino.launch(abrirExecucao(treino)) }
        binding.listaExercicios.removeAllViews()

        for (exercicio in treino.exercicios) {
            val linha = ItemExercicioDiaBinding.inflate(layoutInflater, binding.listaExercicios, true)
            linha.texto.text = getString(R.string.exercicio_carga_series, exercicio.nome, formatarCarga(exercicio.carga), exercicio.series)
            linha.botaoEditar.setOnClickListener {
                FolhaEditarCarga(this, exercicio) { salvarCarga(exercicio) }.mostrar()
            }
        }
        binding.proximoTreino1.root.visibility = View.INVISIBLE
        binding.proximoTreino2.root.visibility = View.INVISIBLE
        if (treinos.size > 1) mostrarProximo(binding.proximoTreino1, treinos[1])
        if (treinos.size > 2) mostrarProximo(binding.proximoTreino2, treinos[2])
    }

    private fun salvarCarga(exercicio: Exercicio) {
        Firebase.banco.collection("usuarios").document(Firebase.idUsuario).collection("exercicios").document(exercicio.id)
            .update("carga", exercicio.carga, "cargaAtualizadaEm", exercicio.cargaAtualizadaEm)
        mostrarTreinoDoDia()
    }

    private fun abrirExecucao(treino: Treino): Intent {
        val intent = Intent(this, TelaExecucaoTreino::class.java)
        intent.putExtra("grupo", treino.grupo)
        return intent
    }

    private fun mostrarProximo(cartao: ItemProximoTreinoBinding, treino: Treino) {
        cartao.root.visibility = View.VISIBLE
        cartao.textoGrupo.text = treino.grupo
        cartao.root.setOnClickListener {
            val intent = Intent(this, TelaDetalheTreino::class.java)
            intent.putExtra("grupo", treino.grupo)
            startActivity(intent)
        }
    }

    private fun mostrarTreinoIncompleto(feitos: Int, total: Int) {
        binding.botaoIniciar.setText(R.string.retomar_treino)

        val snackbar = Snackbar.make(binding.root, getString(R.string.treino_salvo_incompleto, feitos, total), Snackbar.LENGTH_LONG)
        snackbar.setAnchorView(binding.navegacao)
        snackbar.setAction(R.string.desfazer) { abrirTreino.launch(abrirExecucao(treinos[0])) }
        snackbar.show()
    }
}
