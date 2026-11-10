package br.unifor.pulso.fichaaluno

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import br.unifor.pulso.R
import br.unifor.pulso.databinding.ItemBlocoFichaBinding
import br.unifor.pulso.databinding.TelaFichaAlunoBinding
import br.unifor.pulso.montartreino.TelaMontarTreino

class TelaFichaAluno : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val binding = TelaFichaAlunoBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val nome = intent.getStringExtra("nome") ?: "Matheus Lima"
        val matricula = intent.getStringExtra("matricula") ?: "#0001"
        val partes = nome.split(" ")

        binding.textoIniciais.text = (partes[0].take(1) + partes[partes.size - 1].take(1)).uppercase()
        binding.textoNome.text = nome
        binding.textoMatricula.text = getString(R.string.matricula_status, matricula)

        binding.blocoObjetivo.divisor.visibility = View.GONE
        preencher(binding.blocoObjetivo, R.string.objetivo_treino, R.string.objetivo_valor)
        preencher(binding.blocoFrequencia, R.string.frequencia_semanal, R.string.frequencia_valor)
        preencher(binding.blocoLesoes, R.string.lesoes, R.string.lesoes_valor)

        binding.botaoVoltar.setOnClickListener { finish() }
        binding.botaoMontarTreino.setOnClickListener {
            val montar = Intent(this, TelaMontarTreino::class.java)
            montar.putExtra("nome", nome)
            montar.putExtra("matricula", matricula)
            startActivity(montar)
        }
    }

    private fun preencher(bloco: ItemBlocoFichaBinding, rotulo: Int, valor: Int) {
        bloco.textoRotulo.setText(rotulo)
        bloco.textoValor.setText(valor)
    }
}
