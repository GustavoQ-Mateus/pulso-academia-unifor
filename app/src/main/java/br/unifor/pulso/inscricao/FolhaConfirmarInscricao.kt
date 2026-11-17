package br.unifor.pulso.inscricao

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import br.unifor.pulso.agenda.TelaAgenda
import br.unifor.pulso.R
import br.unifor.pulso.dados.Aula
import br.unifor.pulso.dados.Firebase
import br.unifor.pulso.databinding.FolhaConfirmarInscricaoBinding
import com.google.android.material.bottomsheet.BottomSheetDialog

class FolhaConfirmarInscricao(

    private val tela: AppCompatActivity,
    private val aula: Aula,
    private val aoConfirmar: () -> Unit,
) {

    fun mostrar() {
        val dialogo = BottomSheetDialog(tela)
        val folha = FolhaConfirmarInscricaoBinding.inflate(tela.layoutInflater)
        dialogo.setContentView(folha.root)

        folha.textoServico.text = aula.servico
        folha.textoData.text = aula.data
        folha.textoHorario.text = aula.horario + " · 60 min"
        folha.textoInstrutor.text = tela.getString(R.string.instrutor_nome, aula.instrutor)
        folha.textoSala.text = aula.sala
        folha.textoVagas.text = tela.getString(R.string.vagas_de_total, aula.vagas, aula.totalDeVagas)
        folha.botaoFechar.setOnClickListener { dialogo.dismiss() }
        folha.linkVoltar.setOnClickListener { dialogo.dismiss() }
        folha.botaoConfirmar.setOnClickListener {
            folha.botaoConfirmar.isEnabled = false

            Firebase.banco.collection("aulas").document(aula.id)
                .update("inscritos", aula.inscritos + Firebase.idUsuario)
                .addOnSuccessListener {
                    dialogo.dismiss()
                    aoConfirmar()
                    tela.startActivity(Intent(tela, TelaAgenda::class.java))
                }
                .addOnFailureListener { folha.botaoConfirmar.isEnabled = true }
        }

        dialogo.show()
    }
}
