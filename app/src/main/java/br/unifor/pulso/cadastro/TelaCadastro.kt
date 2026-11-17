package br.unifor.pulso.cadastro

import android.content.Intent
import android.os.Bundle
import android.util.Patterns
import androidx.appcompat.app.AppCompatActivity
import br.unifor.pulso.R
import br.unifor.pulso.dados.Firebase
import br.unifor.pulso.dados.ResultadoConta
import br.unifor.pulso.dados.senhaForte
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
        val nome = binding.campoNome.text.toString().trim()
        val email = binding.campoEmail.text.toString().trim()
        val senha = binding.campoSenha.text.toString()

        binding.layoutNome.error = null
        binding.layoutEmail.error = null
        binding.layoutSenha.error = null

        val emailValido = Patterns.EMAIL_ADDRESS.matcher(email).matches()
        if (nome.isEmpty() || !emailValido) {
            if (nome.isEmpty()) {
                binding.layoutNome.error = getString(R.string.erro_nome_completo)
            }
            if (!emailValido) {
                binding.layoutEmail.error = getString(R.string.erro_email_invalido)
            }
            return
        }

        if (!senhaForte(senha)) {
            binding.layoutSenha.error = getString(R.string.erro_senha_fraca)
            return
        }

        binding.botaoCadastrar.isEnabled = false

        Firebase.cadastrar(nome, email, senha) { resultado ->
            when (resultado) {
                ResultadoConta.OK -> {
                    val intent = Intent(this, TelaInicio::class.java)
                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
                    startActivity(intent)
                }
                ResultadoConta.EMAIL_JA_CADASTRADO -> {
                    binding.botaoCadastrar.isEnabled = true
                    binding.layoutEmail.error = getString(R.string.erro_email_cadastrado)
                }
                else -> {
                    binding.botaoCadastrar.isEnabled = true
                    binding.layoutSenha.error = getString(R.string.erro_conexao)
                }
            }
        }
    }
}
