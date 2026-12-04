package br.unifor.pulso.corrida

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import br.unifor.pulso.R
import br.unifor.pulso.comum.mostrarToast
import br.unifor.pulso.databinding.TelaPermissaoLocalizacaoBinding

class TelaPermissaoLocalizacao : AppCompatActivity() {

    private lateinit var binding: TelaPermissaoLocalizacaoBinding

    private val pedirPermissao = registerForActivityResult(ActivityResultContracts.RequestPermission()) { permitiu ->
        if (permitiu) {
            abrirCorrida()
        } else {
            mostrarToast(binding.root, getString(R.string.sem_permissao_localizacao), null, R.drawable.icone_alerta, R.color.erro)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = TelaPermissaoLocalizacaoBinding.inflate(layoutInflater)
        setContentView(binding.root)

        if (checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
            abrirCorrida()
            return
        }

        binding.botaoFechar.setOnClickListener { finish() }
        binding.linkAgoraNao.setOnClickListener { finish() }
        binding.botaoPermitir.setOnClickListener { pedirPermissao.launch(Manifest.permission.ACCESS_FINE_LOCATION) }
    }

    private fun abrirCorrida() {
        startActivity(Intent(this, TelaCorrida::class.java))
        finish()
    }
}
