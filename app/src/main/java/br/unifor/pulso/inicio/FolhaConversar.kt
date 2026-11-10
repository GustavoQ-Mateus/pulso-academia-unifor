package br.unifor.pulso.inicio

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import br.unifor.pulso.chatprofessor.TelaChatProfessor
import br.unifor.pulso.databinding.FolhaConversarBinding
import br.unifor.pulso.gymbot.TelaGymBot
import com.google.android.material.bottomsheet.BottomSheetDialog

fun abrirFolhaConversar(tela: AppCompatActivity) {
    val dialogo = BottomSheetDialog(tela)
    val folha = FolhaConversarBinding.inflate(tela.layoutInflater)
    dialogo.setContentView(folha.root)

    folha.opcaoGymBot.setOnClickListener {
        dialogo.dismiss()
        tela.startActivity(Intent(tela, TelaGymBot::class.java))
    }
    folha.opcaoProfessor.setOnClickListener {
        dialogo.dismiss()
        tela.startActivity(Intent(tela, TelaChatProfessor::class.java))
    }
    dialogo.show()
}
