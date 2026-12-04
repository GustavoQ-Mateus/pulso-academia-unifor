package br.unifor.pulso.recuperarsenha

import android.os.Bundle
import android.os.CountDownTimer
import android.util.Patterns
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import br.unifor.pulso.R
import br.unifor.pulso.dados.Firebase
import br.unifor.pulso.dados.ResultadoConta
import br.unifor.pulso.databinding.TelaRecuperarSenhaBinding

class TelaRecuperarSenha : AppCompatActivity() {

    private lateinit var binding: TelaRecuperarSenhaBinding
    private var cronometro: CountDownTimer? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = TelaRecuperarSenhaBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.botaoVoltar.setOnClickListener { finish() }
        binding.linkVoltarLogin.setOnClickListener { finish() }
        binding.botaoVoltarLogin.setOnClickListener { finish() }
        binding.botaoEnviar.setOnClickListener { enviarLink() }
    }

    private fun enviarLink() {
        val email = binding.campoEmail.text.toString().trim()
        binding.layoutEmail.error = null

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            binding.layoutEmail.error = getString(R.string.erro_email_invalido)
            return
        }

        binding.botaoEnviar.isEnabled = false

        Firebase.emailCadastrado(email) { resultado ->
            binding.botaoEnviar.isEnabled = true
            when (resultado) {
                ResultadoConta.OK -> mostrarConfirmacao(email)
                ResultadoConta.NAO_ENCONTRADO -> {
                    binding.layoutEmail.error = getString(R.string.erro_email_nao_encontrado)
                }
                else -> binding.layoutEmail.error = getString(R.string.erro_conexao)
            }
        }
    }

    private fun mostrarConfirmacao(email: String) {
        binding.textoLinkEnviado.text = getString(R.string.texto_link_enviado, email)
        binding.formulario.visibility = View.GONE
        binding.confirmacao.visibility = View.VISIBLE
        contarParaReenviar()
    }

    private fun contarParaReenviar() {
        binding.textoReenviar.setOnClickListener(null)
        cronometro = object : CountDownTimer(45000, 1000) {
            override fun onTick(restante: Long) {
                binding.textoReenviar.text = getString(R.string.reenviar_em, String.format("00:%02d", restante / 1000))
            }

            override fun onFinish() {
                binding.textoReenviar.setText(R.string.reenviar)
                binding.textoReenviar.setOnClickListener { contarParaReenviar() }
            }
        }.start()
    }

    override fun onDestroy() {
        super.onDestroy()
        cronometro?.cancel()
    }
}
