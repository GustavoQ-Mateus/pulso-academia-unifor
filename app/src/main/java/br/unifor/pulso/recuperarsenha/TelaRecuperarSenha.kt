package br.unifor.pulso.recuperarsenha

import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import br.unifor.pulso.R
import br.unifor.pulso.dados.Firebase
import br.unifor.pulso.databinding.TelaRecuperarSenhaBinding

class TelaRecuperarSenha : AppCompatActivity() {

    private lateinit var binding: TelaRecuperarSenhaBinding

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

        if (email.isBlank()) {
            binding.layoutEmail.error = getString(R.string.erro_email_invalido)
            return
        }

        Firebase.banco.collection("usuarios").get()
            .addOnSuccessListener { resultado ->
                for (documento in resultado.documents) {
                    if (documento.getString("email") == email) {
                        mostrarConfirmacao(email)
                        return@addOnSuccessListener
                    }
                }
                binding.layoutEmail.error = getString(R.string.erro_email_nao_encontrado)
            }
    }

    private fun mostrarConfirmacao(email: String) {
        binding.textoLinkEnviado.text = getString(R.string.texto_link_enviado, email)
        binding.formulario.visibility = View.GONE
        binding.confirmacao.visibility = View.VISIBLE
    }
}
