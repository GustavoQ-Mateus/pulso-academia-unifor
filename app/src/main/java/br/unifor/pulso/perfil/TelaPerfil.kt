package br.unifor.pulso.perfil

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import br.unifor.pulso.R
import br.unifor.pulso.avaliacao.TelaAvaliacaoFisica
import br.unifor.pulso.comum.configurarNavegacao
import br.unifor.pulso.comum.formatarCarga
import br.unifor.pulso.configuracoes.TelaConfiguracoes
import br.unifor.pulso.dados.Firebase
import br.unifor.pulso.databinding.ItemObjetivoBinding
import br.unifor.pulso.databinding.TelaPerfilBinding
import br.unifor.pulso.editarperfil.TelaEditarPerfil

data class Objetivo(val nome: String, val faixa: String, val progresso: Int, val prazo: String = "")

class TelaPerfil : AppCompatActivity() {

    private lateinit var binding: TelaPerfilBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = TelaPerfilBinding.inflate(layoutInflater)
        setContentView(binding.root)

        configurarNavegacao(this, binding.navegacao, R.id.navPerfil)

        binding.medidaPeso.textoRotulo.setText(R.string.peso)
        binding.medidaAltura.textoRotulo.setText(R.string.altura)
        binding.medidaImc.textoRotulo.setText(R.string.imc)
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
            FolhaNovoObjetivo(this) { novo -> salvarObjetivo(novo) }.mostrar()
        }
    }

    override fun onResume() {
        super.onResume()
        carregarUsuario()
        carregarObjetivos()
    }

    private fun carregarUsuario() {
        Firebase.banco.collection("usuarios").document(Firebase.idUsuario).get()
            .addOnSuccessListener { documento ->
                val peso = documento.getDouble("peso") ?: 0.0
                val altura = documento.getDouble("altura") ?: 0.0
                val gordura = documento.getLong("gordura") ?: 0

                val nome = documento.getString("nome") ?: ""
                binding.textoNome.text = nome
                binding.textoIniciais.text = iniciais(nome)
                binding.medidaPeso.textoValor.text = formatarCarga(peso) + " kg"
                binding.medidaAltura.textoValor.text = formatarCarga(altura) + " m"
                binding.medidaGordura.textoValor.text = "$gordura%"

                if (altura > 0) {
                    val imc = peso / (altura * altura)
                    binding.medidaImc.textoValor.text = String.format("%.1f", imc).replace('.', ',')
                } else {
                    binding.medidaImc.textoValor.text = "-"
                }
            }
    }

    private fun carregarObjetivos() {
        Firebase.banco.collection("usuarios").document(Firebase.idUsuario).collection("objetivos").get()
            .addOnSuccessListener { resultado ->
                val objetivos = mutableListOf<Objetivo>()
                for (documento in resultado.documents) {
                    val objetivo = Objetivo(
                        documento.getString("nome") ?: "",
                        documento.getString("faixa") ?: "",
                        (documento.getLong("progresso") ?: 0).toInt(),
                    )
                    objetivos.add(objetivo)
                }
                mostrarObjetivos(objetivos)
            }
    }

    private fun salvarObjetivo(objetivo: Objetivo) {
        val dados = hashMapOf(
            "nome" to objetivo.nome,
            "faixa" to objetivo.faixa,
            "progresso" to objetivo.progresso,
            "prazo" to objetivo.prazo,
        )

        Firebase.banco.collection("usuarios").document(Firebase.idUsuario).collection("objetivos").add(dados)
            .addOnSuccessListener { carregarObjetivos() }
    }

    private fun mostrarObjetivos(objetivos: List<Objetivo>) {
        binding.listaObjetivos.removeAllViews()

        for (objetivo in objetivos) {
            val cartao = ItemObjetivoBinding.inflate(layoutInflater, binding.listaObjetivos, true)
            cartao.textoNome.text = objetivo.nome
            cartao.textoFaixa.text = objetivo.faixa
            cartao.barraProgresso.progress = objetivo.progresso
        }
    }

    private fun iniciais(nome: String): String {
        val partes = nome.trim().split(" ")
        if (partes.size == 1) {
            return partes[0].take(1).uppercase()
        }
        return (partes[0].take(1) + partes[partes.size - 1].take(1)).uppercase()
    }
}
