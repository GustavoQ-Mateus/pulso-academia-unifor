package br.unifor.pulso.novaaula

import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.core.widget.doAfterTextChanged
import br.unifor.pulso.R
import br.unifor.pulso.dados.Firebase
import br.unifor.pulso.databinding.ItemChipDiaBinding
import br.unifor.pulso.databinding.TelaNovaAulaBinding
import com.google.android.material.chip.Chip

class TelaNovaAula : AppCompatActivity() {

    private lateinit var binding: TelaNovaAulaBinding
    private var vagas = 15

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = TelaNovaAulaBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.botaoFechar.setOnClickListener { finish() }

        carregarInstrutores()
        carregarSalas()

        for (dia in listOf("Seg", "Ter", "Qua", "Qui", "Sex", "Sáb", "Dom")) {
            val chip = ItemChipDiaBinding.inflate(layoutInflater, binding.grupoDias, true).root
            chip.text = dia
        }

        binding.botaoMenosVagas.setOnClickListener { mudarVagas(-1) }
        binding.botaoMaisVagas.setOnClickListener { mudarVagas(1) }

        binding.grupoServico.setOnCheckedStateChangeListener { _, _ -> conferirFormulario() }
        binding.grupoDias.setOnCheckedStateChangeListener { _, _ -> conferirFormulario() }
        binding.campoTurma.doAfterTextChanged { conferirFormulario() }
        binding.campoInstrutor.doAfterTextChanged { conferirFormulario() }
        binding.campoInicio.doAfterTextChanged { conferirFormulario() }
        binding.campoFim.doAfterTextChanged { conferirFormulario() }
        binding.campoSala.doAfterTextChanged { conferirFormulario() }

        binding.botaoSalvar.setOnClickListener { salvar() }
    }

    private fun carregarInstrutores() {
        Firebase.banco.collection("usuarios").get()
            .addOnSuccessListener { resultado ->
                val nomes = mutableListOf<String>()
                for (documento in resultado.documents) {
                    if (documento.getBoolean("professor") == true) {
                        nomes.add(documento.getString("nome") ?: "")
                    }
                }
                binding.campoInstrutor.setSimpleItems(nomes.toTypedArray())
            }
    }

    private fun carregarSalas() {
        Firebase.banco.collection("salas").get()
            .addOnSuccessListener { resultado ->
                val nomes = mutableListOf<String>()
                for (documento in resultado.documents) {
                    nomes.add(documento.getString("nome") ?: "")
                }
                binding.campoSala.setSimpleItems(nomes.toTypedArray())
            }
    }

    private fun mudarVagas(quantidade: Int) {
        if (vagas + quantidade in 1..40) {
            vagas = vagas + quantidade
            binding.textoVagas.text = vagas.toString()
        }
    }

    private fun formularioCompleto(): Boolean {
        return binding.grupoServico.checkedChipId != View.NO_ID &&
            binding.campoTurma.text.toString().isNotBlank() &&
            binding.campoInstrutor.text.toString().isNotBlank() &&
            binding.grupoDias.checkedChipIds.isNotEmpty() &&
            binding.campoInicio.text.toString().isNotBlank() &&
            binding.campoFim.text.toString().isNotBlank() &&
            binding.campoSala.text.toString().isNotBlank()
    }

    private fun conferirFormulario() {
        binding.botaoSalvar.isActivated = formularioCompleto()

        if (binding.grupoServico.checkedChipId != View.NO_ID) binding.erroServico.visibility = View.GONE
        if (binding.campoTurma.text.toString().isNotBlank()) binding.layoutTurma.error = null
        if (binding.campoInstrutor.text.toString().isNotBlank()) binding.layoutInstrutor.error = null
        if (binding.grupoDias.checkedChipIds.isNotEmpty()) binding.erroDias.visibility = View.GONE
        if (binding.campoInicio.text.toString().isNotBlank()) binding.layoutInicio.error = null
        if (binding.campoFim.text.toString().isNotBlank()) binding.layoutFim.error = null
        if (binding.campoSala.text.toString().isNotBlank()) binding.layoutSala.error = null
    }

    private fun salvar() {
        if (!formularioCompleto()) {
            if (binding.grupoServico.checkedChipId == View.NO_ID) binding.erroServico.visibility = View.VISIBLE
            if (binding.campoTurma.text.toString().isBlank()) binding.layoutTurma.error = getString(R.string.erro_turma)
            if (binding.campoInstrutor.text.toString().isBlank()) binding.layoutInstrutor.error = getString(R.string.erro_instrutor)
            if (binding.grupoDias.checkedChipIds.isEmpty()) binding.erroDias.visibility = View.VISIBLE
            if (binding.campoInicio.text.toString().isBlank()) binding.layoutInicio.error = getString(R.string.erro_horario)
            if (binding.campoFim.text.toString().isBlank()) binding.layoutFim.error = getString(R.string.erro_horario)
            if (binding.campoSala.text.toString().isBlank()) binding.layoutSala.error = getString(R.string.erro_sala)
            return
        }

        val turma = binding.campoTurma.text.toString().trim()
        val horario = binding.campoInicio.text.toString() + " - " + binding.campoFim.text.toString()
        val instrutor = binding.campoInstrutor.text.toString()
        val sala = binding.campoSala.text.toString()

        val dias = mutableListOf<String>()
        for (id in binding.grupoDias.checkedChipIds) {
            dias.add(findViewById<Chip>(id).text.toString())
        }

        val aula = hashMapOf(
            "servico" to turma,
            "horario" to horario,
            "instrutor" to instrutor,
            "data" to dias.joinToString(", "),
            "sala" to sala,
            "totalDeVagas" to vagas,
            "inscritos" to listOf<String>(),
        )

        binding.botaoSalvar.isEnabled = false
        Firebase.banco.collection("aulas").add(aula)
            .addOnSuccessListener { finish() }
            .addOnFailureListener { binding.botaoSalvar.isEnabled = true }
    }
}
