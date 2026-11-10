package br.unifor.pulso.corrida

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import br.unifor.pulso.databinding.TelaPermissaoLocalizacaoBinding

class TelaPermissaoLocalizacao : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val binding = TelaPermissaoLocalizacaoBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.botaoFechar.setOnClickListener { finish() }
        binding.linkAgoraNao.setOnClickListener { finish() }

        binding.botaoPermitir.setOnClickListener {
            startActivity(Intent(this, TelaCorrida::class.java))
            finish()
        }
    }
}
