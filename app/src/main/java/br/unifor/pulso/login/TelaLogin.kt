package br.unifor.pulso.login

import android.content.Intent
import android.os.Bundle
import android.util.Patterns
import androidx.appcompat.app.AppCompatActivity
import br.unifor.pulso.R
import br.unifor.pulso.admin.TelaDashboard
import br.unifor.pulso.cadastro.TelaCadastro
import br.unifor.pulso.dados.Firebase
import br.unifor.pulso.dados.ResultadoConta
import br.unifor.pulso.databinding.TelaLoginBinding
import br.unifor.pulso.inicio.TelaInicio
import br.unifor.pulso.recuperarsenha.TelaRecuperarSenha
import com.google.android.material.progressindicator.CircularProgressIndicatorSpec
import com.google.android.material.progressindicator.IndeterminateDrawable

class TelaLogin : AppCompatActivity() {
    private lateinit var binding: TelaLoginBinding
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = TelaLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.linkEsqueceuSenha.setOnClickListener {
            startActivity(Intent(this, TelaRecuperarSenha::class.java))
        }
        binding.linkCadastro.setOnClickListener {
            startActivity(Intent(this, TelaCadastro::class.java))
        }
        binding.botaoEntrar.setOnClickListener { entrar() }
    }

    private fun entrar() {
        val email = binding.campoEmail.text.toString().trim()
        val senha = binding.campoSenha.text.toString()

        binding.layoutEmail.error = null
        binding.layoutSenha.error = null

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches() || senha.isEmpty()) {
            if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                binding.layoutEmail.error = getString(R.string.erro_email_invalido)
            }
            if (senha.isEmpty()) {
                binding.layoutSenha.error = getString(R.string.erro_informe_senha)
            }
            return
        }

        mostrarCarregando(true)

        Firebase.entrar(email, senha) { resultado ->
            when (resultado) {
                ResultadoConta.OK -> {
                    var intent = Intent(this, TelaInicio::class.java)
                    if (Firebase.ehProfessor) {
                        intent = Intent(this, TelaDashboard::class.java)
                    }
                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
                    startActivity(intent)
                }
                ResultadoConta.SENHA_INCORRETA -> {
                    mostrarCarregando(false)
                    binding.layoutSenha.error = getString(R.string.erro_credenciais)
                }
                else -> {
                    mostrarCarregando(false)
                    binding.layoutSenha.error = getString(R.string.erro_conexao)
                }
            }
        }
    }

    private fun mostrarCarregando(carregando: Boolean) {
        binding.botaoEntrar.isEnabled = !carregando
        if (carregando) {
            binding.botaoEntrar.setText(R.string.entrando)
            binding.botaoEntrar.icon = criarIndicador()
        } else {
            binding.botaoEntrar.setText(R.string.entrar)
            binding.botaoEntrar.icon = null
        }
        binding.linkEsqueceuSenha.alpha = if (carregando) 0.4f else 1f
        binding.rodape.alpha = if (carregando) 0.4f else 1f
    }

    private fun criarIndicador(): IndeterminateDrawable<CircularProgressIndicatorSpec> {
        val estilo = com.google.android.material.R.style.Widget_Material3_CircularProgressIndicator_ExtraSmall
        val spec = CircularProgressIndicatorSpec(this, null, 0, estilo)
        spec.indicatorColors = intArrayOf(getColor(R.color.branco))
        return IndeterminateDrawable.createCircularDrawable(this, spec)
    }
}
