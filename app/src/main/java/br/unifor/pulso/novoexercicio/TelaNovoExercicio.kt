package br.unifor.pulso.novoexercicio

import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.core.widget.doAfterTextChanged
import br.unifor.pulso.R
import br.unifor.pulso.dados.Firebase
import br.unifor.pulso.databinding.ItemChipDiaBinding
import br.unifor.pulso.databinding.TelaNovoExercicioBinding
import com.google.android.material.button.MaterialButton
import com.google.android.material.chip.Chip

class TelaNovoExercicio : AppCompatActivity() {

    private lateinit var binding: TelaNovoExercicioBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = TelaNovoExercicioBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.botaoFechar.setOnClickListener { finish() }

        for (grupo in listOf("Peito", "Costas", "Pernas", "Ombros", "Braços", "Abdômen")) {
            val chip = ItemChipDiaBinding.inflate(layoutInflater, binding.grupoMuscular, true).root
            chip.text = grupo
        }

        carregarAparelhos()

        binding.campoNome.doAfterTextChanged { conferirFormulario() }
        binding.grupoMuscular.setOnCheckedStateChangeListener { _, _ -> conferirFormulario() }
        binding.grupoDificuldade.addOnButtonCheckedListener { _, _, _ -> conferirFormulario() }

        binding.botaoSalvar.setOnClickListener { salvar() }
    }

    private fun carregarAparelhos() {
        Firebase.banco.collection("aparelhos").get()
            .addOnSuccessListener { resultado ->
                val nomes = mutableListOf<String>()
                for (documento in resultado.documents) {
                    nomes.add(documento.getString("nome") ?: "")
                }
                binding.campoAparelho.setSimpleItems(nomes.toTypedArray())
            }
    }

    private fun formularioCompleto(): Boolean {
        return binding.campoNome.text.toString().isNotBlank() &&
            binding.grupoMuscular.checkedChipIds.isNotEmpty() &&
            binding.grupoDificuldade.checkedButtonId != View.NO_ID
    }

    private fun conferirFormulario() {
        binding.botaoSalvar.isActivated = formularioCompleto()

        if (binding.campoNome.text.toString().isNotBlank()) binding.layoutNome.error = null

        if (binding.grupoMuscular.checkedChipIds.isNotEmpty()) {
            binding.textoAjudaGrupos.setText(R.string.ajuda_grupos)
            binding.textoAjudaGrupos.setTextColor(getColor(R.color.texto_secundario))
        }

        if (binding.grupoDificuldade.checkedButtonId != View.NO_ID) {
            binding.grupoDificuldade.setBackgroundResource(R.drawable.fundo_caixa)
            binding.erroDificuldade.visibility = View.GONE
        }
    }

    private fun salvar() {
        if (!formularioCompleto()) {
            if (binding.campoNome.text.toString().isBlank()) {
                binding.layoutNome.error = getString(R.string.erro_nome_exercicio)
            }

            if (binding.grupoMuscular.checkedChipIds.isEmpty()) {
                binding.textoAjudaGrupos.setText(R.string.erro_grupos)
                binding.textoAjudaGrupos.setTextColor(getColor(R.color.erro))
            }

            if (binding.grupoDificuldade.checkedButtonId == View.NO_ID) {
                binding.grupoDificuldade.setBackgroundResource(R.drawable.fundo_caixa_erro)
                binding.erroDificuldade.visibility = View.VISIBLE
            }
            return
        }

        val grupos = mutableListOf<String>()
        for (id in binding.grupoMuscular.checkedChipIds) {
            grupos.add(findViewById<Chip>(id).text.toString())
        }

        val dificuldade = findViewById<MaterialButton>(binding.grupoDificuldade.checkedButtonId).text.toString()
        val exercicio = hashMapOf(
            "nome" to binding.campoNome.text.toString().trim(),
            "dificuldade" to dificuldade,
            "grupo" to grupos.joinToString(", "),
            "aparelho" to binding.campoAparelho.text.toString(),
            "instrucoes" to binding.campoInstrucoes.text.toString().trim(),
            "video" to binding.campoVideo.text.toString().trim(),
        )

        binding.botaoSalvar.isEnabled = false
        Firebase.banco.collection("exercicios").add(exercicio)
            .addOnSuccessListener { finish() }
            .addOnFailureListener { binding.botaoSalvar.isEnabled = true }
    }
}
