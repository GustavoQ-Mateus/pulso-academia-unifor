package br.unifor.pulso.pagamento

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import br.unifor.pulso.R
import br.unifor.pulso.dados.DadosMockados
import br.unifor.pulso.databinding.ItemLinhaReciboBinding
import br.unifor.pulso.databinding.TelaPagamentoConfirmadoBinding
import br.unifor.pulso.inicio.TelaInicio

class TelaPagamentoConfirmado : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val binding = TelaPagamentoConfirmadoBinding.inflate(layoutInflater)
        setContentView(binding.root)

        DadosMockados.renovacaoDoPlano = "15/11/2026"

        binding.linhaPlano.divisor.visibility = View.GONE
        preencher(binding.linhaPlano, R.string.plano, R.string.mensal)
        preencher(binding.linhaValor, R.string.valor, R.string.valor_plano)
        preencher(binding.linhaMetodo, R.string.metodo, R.string.pix)
        preencher(binding.linhaData, R.string.data, R.string.data_pagamento)
        preencher(binding.linhaTransacao, R.string.id_transacao, R.string.numero_transacao)

        binding.botaoVoltarInicio.setOnClickListener {
            val intent = Intent(this, TelaInicio::class.java)
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
            startActivity(intent)
        }
    }

    private fun preencher(linha: ItemLinhaReciboBinding, rotulo: Int, valor: Int) {
        linha.textoRotulo.setText(rotulo)
        linha.textoValor.setText(valor)
    }
}
