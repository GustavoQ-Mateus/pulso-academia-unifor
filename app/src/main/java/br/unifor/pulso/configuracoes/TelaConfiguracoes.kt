package br.unifor.pulso.configuracoes

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import br.unifor.pulso.dados.Firebase
import br.unifor.pulso.databinding.FolhaSairDaContaBinding
import br.unifor.pulso.databinding.TelaConfiguracoesBinding
import br.unifor.pulso.login.TelaLogin
import br.unifor.pulso.plano.TelaMeuPlano
import com.google.android.material.bottomsheet.BottomSheetDialog

class TelaConfiguracoes : AppCompatActivity() {

    private lateinit var binding: TelaConfiguracoesBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = TelaConfiguracoesBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.botaoVoltar.setOnClickListener { finish() }

        binding.itemContrato.setOnClickListener {
            startActivity(Intent(this, TelaMeuPlano::class.java))
        }
        binding.itemAlterarSenha.setOnClickListener {
            startActivity(Intent(this, TelaAlterarSenha::class.java))
        }
        binding.itemSair.setOnClickListener { perguntarSeQuerSair() }
    }

    private fun perguntarSeQuerSair() {
        val dialogo = BottomSheetDialog(this)
        val folha = FolhaSairDaContaBinding.inflate(layoutInflater)
        dialogo.setContentView(folha.root)

        folha.botaoCancelar.setOnClickListener { dialogo.dismiss() }
        folha.botaoSair.setOnClickListener {
            Firebase.sair()
            val intent = Intent(this, TelaLogin::class.java)
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
            startActivity(intent)
        }

        dialogo.show()
    }
}
