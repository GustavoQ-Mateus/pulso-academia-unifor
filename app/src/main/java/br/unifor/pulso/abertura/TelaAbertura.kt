package br.unifor.pulso.abertura

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.appcompat.app.AppCompatActivity
import br.unifor.pulso.databinding.TelaAberturaBinding
import br.unifor.pulso.login.TelaLogin

class TelaAbertura : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val binding = TelaAberturaBinding.inflate(layoutInflater)
        setContentView(binding.root)
        Handler(Looper.getMainLooper()).postDelayed({
            startActivity(Intent(this, TelaLogin::class.java))
            finish()
        }, 1500)





        
    }
}
