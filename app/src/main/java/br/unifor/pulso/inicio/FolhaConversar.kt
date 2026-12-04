package br.unifor.pulso.inicio

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import br.unifor.pulso.R
import br.unifor.pulso.chatprofessor.TelaChatProfessor
import br.unifor.pulso.dados.Firebase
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
    Firebase.banco.collection("usuarios").get()
        .addOnSuccessListener { resultado ->
            for (documento in resultado.documents) {
                if (documento.getBoolean("professor") == true) {
                    folha.textoNomeProfessor.text = tela.getString(R.string.professor_nome_formato, documento.getString("nome") ?: "")
                    folha.textoDescricaoProfessor.text = tela.getString(R.string.professor_descricao_formato, documento.getString("cargo") ?: "")
                    return@addOnSuccessListener
                }
            }
        }

    dialogo.show()
}
