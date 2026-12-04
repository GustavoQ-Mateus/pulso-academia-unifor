package br.unifor.pulso.exercicios

import android.content.Intent
import android.os.Bundle
import android.widget.PopupMenu
import androidx.appcompat.app.AppCompatActivity
import androidx.core.widget.doAfterTextChanged
import br.unifor.pulso.R
import br.unifor.pulso.comum.configurarNavegacaoAdmin
import br.unifor.pulso.dados.ExercicioCadastrado
import br.unifor.pulso.dados.Firebase
import br.unifor.pulso.databinding.ItemExercicioCadastradoBinding
import br.unifor.pulso.databinding.TelaExerciciosBinding
import br.unifor.pulso.novoexercicio.TelaNovoExercicio

class TelaExercicios : AppCompatActivity() {

    private lateinit var binding: TelaExerciciosBinding
    private val exercicios = mutableListOf<ExercicioCadastrado>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = TelaExerciciosBinding.inflate(layoutInflater)
        setContentView(binding.root)

        configurarNavegacaoAdmin(this, binding.navegacao, R.id.navAdminExercicios)

        binding.botaoAdicionar.setOnClickListener {
            startActivity(Intent(this, TelaNovoExercicio::class.java))
        }
        binding.campoBusca.doAfterTextChanged { mostrarExercicios() }
    }

    override fun onResume() {
        super.onResume()
        carregarExercicios()
    }

    private fun carregarExercicios() {
        Firebase.banco.collection("exercicios").get()
            .addOnSuccessListener { resultado ->
                exercicios.clear()
                for (documento in resultado.documents) {
                    val exercicio = ExercicioCadastrado(
                        id = documento.id,
                        nome = documento.getString("nome") ?: "",
                        grupo = documento.getString("grupo") ?: "",
                    )
                    exercicios.add(exercicio)
                }
                mostrarExercicios()
            }
    }

    private fun mostrarExercicios() {
        val busca = binding.campoBusca.text.toString().trim()
        binding.listaExercicios.removeAllViews()

        for (exercicio in exercicios) {
            if (!exercicio.nome.contains(busca, ignoreCase = true)) {
                continue
            }

            val cartao = ItemExercicioCadastradoBinding.inflate(layoutInflater, binding.listaExercicios, true)
            cartao.textoNome.text = exercicio.nome
            cartao.textoGrupo.text = exercicio.grupo

            cartao.botaoMenu.setOnClickListener {
                val menu = PopupMenu(this, cartao.botaoMenu)
                menu.menu.add(R.string.excluir)
                menu.setOnMenuItemClickListener {
                    excluir(exercicio)
                    true
                }
                menu.show()
            }
        }
    }

    private fun excluir(exercicio: ExercicioCadastrado) {
        Firebase.banco.collection("exercicios").document(exercicio.id).delete()
            .addOnSuccessListener { carregarExercicios() }
    }
}
