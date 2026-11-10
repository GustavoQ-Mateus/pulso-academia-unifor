package br.unifor.pulso.editarperfil

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import br.unifor.pulso.R
import br.unifor.pulso.dados.DadosMockados
import br.unifor.pulso.databinding.TelaEditarPerfilBinding

class TelaEditarPerfil : AppCompatActivity() {

    private lateinit var binding: TelaEditarPerfilBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = TelaEditarPerfilBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.campoNome.setText(DadosMockados.nome)
        binding.botaoFechar.setOnClickListener { finish() }
        binding.botaoSalvar.setOnClickListener { salvar() }
    }

    private fun salvar() {
        val nome = binding.campoNome.text.toString().trim()
        val peso = binding.campoPeso.text.toString().toDoubleOrNull() ?: 0.0
        var tudoCerto = true

        binding.layoutNome.error = null
        binding.layoutPeso.error = null

        if (!nome.contains(" ")) {
            binding.layoutNome.error = getString(R.string.erro_nome_sobrenome)
            tudoCerto = false
        }
        if (peso < 30 || peso > 300) {
            binding.layoutPeso.error = getString(R.string.erro_peso)
            tudoCerto = false
        }

        if (tudoCerto) {
            DadosMockados.nome = nome
            finish()
        }
    }
}
