package br.unifor.pulso.perfil

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import br.unifor.pulso.R
import br.unifor.pulso.avaliacao.TelaAvaliacaoFisica
import br.unifor.pulso.comum.configurarNavegacao
import br.unifor.pulso.configuracoes.TelaConfiguracoes
import br.unifor.pulso.dados.DadosMockados
import br.unifor.pulso.databinding.ItemObjetivoBinding
import br.unifor.pulso.databinding.TelaPerfilBinding
import br.unifor.pulso.editarperfil.TelaEditarPerfil

data class Objetivo(val nome: String, val faixa: String, val progresso: Int)

class TelaPerfil : AppCompatActivity() {

    private lateinit var binding: TelaPerfilBinding

    private val objetivos = mutableListOf(
        Objetivo("Peso", "62 kg → 58 kg", 55),
        Objetivo("Leg Press", "80 kg → 100 kg", 80),
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = TelaPerfilBinding.inflate(layoutInflater)
        setContentView(binding.root)

        configurarNavegacao(this, binding.navegacao, R.id.navPerfil)

        binding.medidaPeso.textoValor.text = "62 kg"
        binding.medidaPeso.textoRotulo.setText(R.string.peso)
        binding.medidaAltura.textoValor.text = "1,65 m"
        binding.medidaAltura.textoRotulo.setText(R.string.altura)
        binding.medidaImc.textoValor.text = "22,8"
        binding.medidaImc.textoRotulo.setText(R.string.imc)
        binding.medidaGordura.textoValor.text = "18%"
        binding.medidaGordura.textoRotulo.setText(R.string.gordura)

        binding.cabecalhoPerfil.setOnClickListener {
            startActivity(Intent(this, TelaEditarPerfil::class.java))
        }
        binding.botaoConfiguracoes.setOnClickListener {
            startActivity(Intent(this, TelaConfiguracoes::class.java))
        }
        binding.areaMedidas.setOnClickListener {
            startActivity(Intent(this, TelaAvaliacaoFisica::class.java))
        }

        binding.botaoNovoObjetivo.setOnClickListener {
            FolhaNovoObjetivo(this) { novo ->
                objetivos.add(novo)
                mostrarObjetivos()
            }.mostrar()
        }

        mostrarObjetivos()
    }

    override fun onResume() {
        super.onResume()
        binding.textoNome.text = DadosMockados.nome
    }

    private fun mostrarObjetivos() {
        binding.listaObjetivos.removeAllViews()

        for (objetivo in objetivos) {
            val cartao = ItemObjetivoBinding.inflate(layoutInflater, binding.listaObjetivos, true)
            cartao.textoNome.text = objetivo.nome
            cartao.textoFaixa.text = objetivo.faixa
            cartao.barraProgresso.progress = objetivo.progresso
        }
    }
}
