package br.unifor.pulso.cadastro

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import br.unifor.pulso.R
import br.unifor.pulso.databinding.TelaCadastroBinding
import br.unifor.pulso.inicio.TelaInicio

class TelaCadastro : AppCompatActivity() {

    private lateinit var binding: TelaCadastroBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = TelaCadastroBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.botaoVoltar.setOnClickListener { finish() }
        binding.linkLogin.setOnClickListener { finish() }
        binding.botaoCadastrar.setOnClickListener { cadastrar() }
    }

    private fun cadastrar() {
        val nome = binding.campoNome.text.toString()
        val email = binding.campoEmail.text.toString()
        val senha = binding.campoSenha.text.toString()

        binding.layoutNome.error = null
        binding.layoutEmail.error = null
        binding.layoutSenha.error = null

        if (nome.isEmpty() || email.isEmpty()) {
            if (nome.isEmpty()) {
                binding.layoutNome.error = getString(R.string.erro_nome_completo)
            }
            if (email.isEmpty()) {
                binding.layoutEmail.error = getString(R.string.erro_email_invalido)
            }
            return
        }

        if (senha.length < 8) {
            binding.layoutSenha.error = getString(R.string.erro_senha_fraca)
            return
        }

        val intent = Intent(this, TelaInicio::class.java)
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
        startActivity(intent)
    }
}
