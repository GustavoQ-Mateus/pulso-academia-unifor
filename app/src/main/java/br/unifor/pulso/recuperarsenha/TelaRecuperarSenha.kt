package br.unifor.pulso.recuperarsenha

import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import br.unifor.pulso.R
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
        val email = binding.campoEmail.text.toString()

        binding.textoLinkEnviado.text = getString(R.string.texto_link_enviado, email)
        binding.formulario.visibility = View.GONE
        binding.confirmacao.visibility = View.VISIBLE
    }
}
