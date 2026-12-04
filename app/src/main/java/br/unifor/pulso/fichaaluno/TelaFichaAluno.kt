package br.unifor.pulso.fichaaluno

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import br.unifor.pulso.R
import br.unifor.pulso.dados.Firebase
import br.unifor.pulso.databinding.ItemBlocoFichaBinding
import br.unifor.pulso.databinding.TelaFichaAlunoBinding
import br.unifor.pulso.montartreino.TelaMontarTreino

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
    }

    private fun carregarFicha(id: String) {
        Firebase.banco.collection("usuarios").document(id).get()
            .addOnSuccessListener { documento ->
                preencher(binding.blocoObjetivo, R.string.objetivo_treino, documento.getString("objetivo") ?: "Não informado")
                preencher(binding.blocoFrequencia, R.string.frequencia_semanal, documento.getString("frequencia") ?: "Não informada")
                preencher(binding.blocoLesoes, R.string.lesoes, documento.getString("lesoes") ?: "Nenhuma relatada")
            }
    }

    private fun preencher(bloco: ItemBlocoFichaBinding, rotulo: Int, valor: String) {
        bloco.textoRotulo.setText(rotulo)
        bloco.textoValor.text = valor
    }
}
