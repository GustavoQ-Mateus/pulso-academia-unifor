package br.unifor.pulso.treinos

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import br.unifor.pulso.R
import br.unifor.pulso.comum.configurarNavegacao
import br.unifor.pulso.comum.formatarCarga
import br.unifor.pulso.comum.mostrarToast
import br.unifor.pulso.dados.Exercicio
import br.unifor.pulso.dados.Firebase
import br.unifor.pulso.dados.Treino
import br.unifor.pulso.dados.lerExercicio
import br.unifor.pulso.databinding.ItemExercicioTreinoBinding
import br.unifor.pulso.databinding.ItemGrupoTreinoBinding
import br.unifor.pulso.databinding.TelaTreinosBinding
import br.unifor.pulso.detalhetreino.TelaDetalheTreino

class TelaTreinos : AppCompatActivity() {

    private lateinit var binding: TelaTreinosBinding
    private var editado: Exercicio? = null
    private val treinos = mutableListOf<Treino>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = TelaTreinosBinding.inflate(layoutInflater)
        setContentView(binding.root)
        configurarNavegacao(this, binding.navegacao, R.id.navTreinos)
    }

    override fun onResume() {
        super.onResume()
        carregarTreinos()
    }

    private fun carregarTreinos() {
        Firebase.banco.collection("usuarios").document(Firebase.idUsuario).collection("exercicios").get()
            .addOnSuccessListener { resultado ->
                treinos.clear()
                for (documento in resultado.documents) {
                    val nomeDoTreino = documento.getString("treino") ?: ""
                    adicionarNoTreino(nomeDoTreino, lerExercicio(documento))
                }
                montarLista()
            }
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

    private fun montarLista() {
        binding.listaGrupos.removeAllViews()

        for (treino in treinos) {
            val cartao = ItemGrupoTreinoBinding.inflate(layoutInflater, binding.listaGrupos, true)
            cartao.textoGrupo.text = treino.grupo
            cartao.cabecalho.setOnClickListener {
                val intent = Intent(this, TelaDetalheTreino::class.java)
                intent.putExtra("grupo", treino.grupo)
                startActivity(intent)
            }

            for (exercicio in treino.exercicios) {
                val linha = ItemExercicioTreinoBinding.inflate(layoutInflater, cartao.listaExercicios, true)
                linha.texto.text = getString(R.string.exercicio_carga_repeticoes, exercicio.nome, formatarCarga(exercicio.carga), exercicio.repeticoes)

                if (exercicio.id == editado?.id) {
                    linha.texto.setTextColor(getColor(R.color.anil))
                }

                linha.botaoEditar.setOnClickListener {
                    FolhaEditarCarga(this, exercicio) { cargaSalva(exercicio) }.mostrar()
                }
            }
        }
    }

    private fun cargaSalva(exercicio: Exercicio) {
        Firebase.banco.collection("usuarios").document(Firebase.idUsuario).collection("exercicios").document(exercicio.id)
            .update("carga", exercicio.carga, "cargaAtualizadaEm", exercicio.cargaAtualizadaEm)

        editado = exercicio
        montarLista()
        val mensagem = getString(R.string.carga_atualizada, exercicio.nome, formatarCarga(exercicio.carga))
        mostrarToast(binding.root, mensagem, binding.navegacao)
    }
}
