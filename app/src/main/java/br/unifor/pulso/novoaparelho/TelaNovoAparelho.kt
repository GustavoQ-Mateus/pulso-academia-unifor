package br.unifor.pulso.novoaparelho

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.widget.doAfterTextChanged
import br.unifor.pulso.R
import br.unifor.pulso.dados.Aparelho
import br.unifor.pulso.dados.DadosMockados
import br.unifor.pulso.databinding.TelaNovoAparelhoBinding

class TelaNovoAparelho : AppCompatActivity() {

    private lateinit var binding: TelaNovoAparelhoBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = TelaNovoAparelhoBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.botaoFechar.setOnClickListener { finish() }

        binding.campoSetor.setSimpleItems(arrayOf("Musculação", "Cardio", "Funcional"))

        binding.campoNome.doAfterTextChanged { conferirFormulario() }
        binding.campoPatrimonio.doAfterTextChanged { conferirFormulario() }
        binding.campoSetor.doAfterTextChanged { conferirFormulario() }

        binding.botaoAdicionar.setOnClickListener { adicionar() }
    }

    private fun formularioCompleto(): Boolean {
        return binding.campoNome.text.toString().isNotBlank() &&
            binding.campoPatrimonio.text.toString().isNotBlank() &&
            binding.campoSetor.text.toString().isNotBlank()
    }

    private fun conferirFormulario() {
        binding.botaoAdicionar.isActivated = formularioCompleto()

        if (binding.campoNome.text.toString().isNotBlank()) binding.layoutNome.error = null
        if (binding.campoPatrimonio.text.toString().isNotBlank()) binding.layoutPatrimonio.error = null
        if (binding.campoSetor.text.toString().isNotBlank()) binding.layoutSetor.error = null
    }

    private fun adicionar() {
        val nome = binding.campoNome.text.toString().trim()
        val patrimonio = binding.campoPatrimonio.text.toString().trim().uppercase()

        if (!formularioCompleto()) {
            if (nome.isEmpty()) binding.layoutNome.error = getString(R.string.erro_nome_aparelho)
            if (patrimonio.isEmpty()) binding.layoutPatrimonio.error = getString(R.string.erro_patrimonio)
            if (binding.campoSetor.text.toString().isBlank()) binding.layoutSetor.error = getString(R.string.erro_setor)
            return
        }

        if (DadosMockados.aparelhos.any { it.patrimonio == patrimonio }) {
            binding.layoutPatrimonio.error = getString(R.string.erro_patrimonio_repetido)
            return
        }

        val tipo = if (binding.grupoTipo.checkedButtonId == R.id.botaoCardio) "Cardio" else "Musculação"
        val operacional = binding.grupoStatus.checkedButtonId == R.id.botaoOperacional
        DadosMockados.aparelhos.add(Aparelho(nome = nome, tipo = tipo, patrimonio = patrimonio, operacional = operacional))
        finish()
    }
}
