package br.unifor.pulso.fichaaluno

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import br.unifor.pulso.R
import br.unifor.pulso.dados.Firebase
import br.unifor.pulso.dados.diasSeguidos
import br.unifor.pulso.databinding.ItemBlocoFichaBinding
import br.unifor.pulso.databinding.TelaFichaAlunoBinding
import br.unifor.pulso.montartreino.TelaMontarTreino
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class TelaFichaAluno : AppCompatActivity() {

    private lateinit var binding: TelaFichaAlunoBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = TelaFichaAlunoBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val id = intent.getStringExtra("id") ?: ""
        val nome = intent.getStringExtra("nome") ?: ""
        val matricula = intent.getStringExtra("matricula") ?: ""
        val partes = nome.trim().split(" ")

        if (partes.size == 1) {
            binding.textoIniciais.text = partes[0].take(1).uppercase()
        } else {
            binding.textoIniciais.text = (partes[0].take(1) + partes[partes.size - 1].take(1)).uppercase()
        }
        binding.textoNome.text = nome
        binding.textoMatricula.text = getString(R.string.matricula_status, matricula)
        binding.blocoObjetivo.divisor.visibility = View.GONE

        binding.botaoVoltar.setOnClickListener { finish() }
        binding.botaoMontarTreino.setOnClickListener {
            val montar = Intent(this, TelaMontarTreino::class.java)
            montar.putExtra("id", id)
            montar.putExtra("nome", nome)
            montar.putExtra("matricula", matricula)
            startActivity(montar)
        }

        carregarFicha(id)
        carregarSessoes(id)
    }

    private fun carregarFicha(id: String) {
        Firebase.banco.collection("usuarios").document(id).get()
            .addOnSuccessListener { documento ->
                preencher(binding.blocoObjetivo, R.string.objetivo_treino, documento.getString("objetivo") ?: "Não informado")
                preencher(binding.blocoFrequencia, R.string.frequencia_semanal, documento.getString("frequencia") ?: "Não informada")
                preencher(binding.blocoLesoes, R.string.lesoes, documento.getString("lesoes") ?: "Nenhuma relatada")
            }
    }

    private fun carregarSessoes(id: String) {
        Firebase.banco.collection("usuarios").document(id).collection("historico").get()
            .addOnSuccessListener { resultado ->
                val datas = mutableListOf<Long>()
                for (documento in resultado.documents) {
                    datas.add(documento.getLong("data") ?: 0)
                }
                if (datas.isEmpty()) {
                    binding.textoUltimaSessao.setText(R.string.sem_sessoes)
                } else {
                    val ultima = SimpleDateFormat("dd/MM/yyyy · HH:mm", Locale("pt", "BR")).format(Date(datas.max()))
                    binding.textoUltimaSessao.text = getString(R.string.ultima_sessao, ultima)
                }
                val dias = diasSeguidos(datas)
                binding.textoDiasSeguidos.text = resources.getQuantityString(R.plurals.dias_seguidos_treinando, dias, dias)
            }
    }

    private fun preencher(bloco: ItemBlocoFichaBinding, rotulo: Int, valor: String) {
        bloco.textoRotulo.setText(rotulo)
        bloco.textoValor.text = valor
    }
}
