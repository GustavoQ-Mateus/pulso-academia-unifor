package br.unifor.pulso.configuracoes

import android.content.Intent
import android.content.res.ColorStateList
import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.widget.doAfterTextChanged
import br.unifor.pulso.R
import br.unifor.pulso.dados.Firebase
import br.unifor.pulso.dados.ResultadoConta
import br.unifor.pulso.dados.senhaForte
import br.unifor.pulso.databinding.TelaAlterarSenhaBinding
import br.unifor.pulso.recuperarsenha.TelaRecuperarSenha

class TelaAlterarSenha : AppCompatActivity() {

    private lateinit var binding: TelaAlterarSenhaBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = TelaAlterarSenhaBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.botaoFechar.setOnClickListener { finish() }
        binding.linkEsqueciSenha.setOnClickListener {
            startActivity(Intent(this, TelaRecuperarSenha::class.java))
        }

        binding.campoSenhaAtual.doAfterTextChanged { conferirCampos() }
        binding.campoNovaSenha.doAfterTextChanged { conferirCampos() }
        binding.campoConfirmar.doAfterTextChanged { conferirCampos() }

        binding.botaoAlterar.setOnClickListener { alterarSenha() }
    }

    private fun conferirCampos() {
        val atual = binding.campoSenhaAtual.text.toString()
        val nova = binding.campoNovaSenha.text.toString()
        val confirmar = binding.campoConfirmar.text.toString()

        marcarRegra(binding.regraTamanho, nova.length >= 8)
        marcarRegra(binding.regraNumero, nova.any { it.isDigit() })
        marcarRegra(binding.regraMaiuscula, nova.any { it.isUpperCase() })

        if (confirmar.isNotEmpty() && confirmar != nova) {
            binding.layoutConfirmar.error = getString(R.string.erro_senhas_diferentes)
        } else {
            binding.layoutConfirmar.error = null
        }

        binding.botaoAlterar.isEnabled = atual.isNotEmpty() && nova.isNotEmpty() && confirmar == nova
    }

    private fun marcarRegra(regra: TextView, cumprida: Boolean) {
        if (cumprida) {
            regra.setCompoundDrawablesRelativeWithIntrinsicBounds(R.drawable.icone_circulo_visto, 0, 0, 0)
            regra.compoundDrawableTintList = ColorStateList.valueOf(getColor(R.color.anil))
            regra.setTextColor(getColor(R.color.texto_primario))
        } else {
            regra.setCompoundDrawablesRelativeWithIntrinsicBounds(R.drawable.icone_circulo, 0, 0, 0)
            regra.compoundDrawableTintList = ColorStateList.valueOf(getColor(R.color.texto_secundario))
            regra.setTextColor(getColor(R.color.texto_secundario))
        }
    }

    private fun alterarSenha() {
        val atual = binding.campoSenhaAtual.text.toString()
        val nova = binding.campoNovaSenha.text.toString()

        binding.layoutSenhaAtual.error = null
        binding.layoutNovaSenha.error = null

        if (!senhaForte(nova)) {
            binding.layoutNovaSenha.error = getString(R.string.erro_senha_fraca)
            return
        }

        binding.botaoAlterar.isEnabled = false

        Firebase.alterarSenha(atual, nova) { resultado ->
            when (resultado) {
                ResultadoConta.OK -> finish()
                ResultadoConta.SENHA_INCORRETA -> {
                    binding.layoutSenhaAtual.error = getString(R.string.erro_senha_atual)
                }
                ResultadoConta.SENHA_REPETIDA -> {
                    binding.layoutNovaSenha.error = getString(R.string.erro_senha_repetida)
                }
                else -> binding.layoutNovaSenha.error = getString(R.string.erro_conexao)
            }
            if (resultado != ResultadoConta.OK) binding.botaoAlterar.isEnabled = true
        }
    }
}
