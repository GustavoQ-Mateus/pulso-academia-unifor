package br.unifor.pulso.editarperfil

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import br.unifor.pulso.R
import br.unifor.pulso.comum.formatarCarga
import br.unifor.pulso.dados.Firebase
import br.unifor.pulso.databinding.TelaEditarPerfilBinding

class TelaEditarPerfil : AppCompatActivity() {

    private lateinit var binding: TelaEditarPerfilBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = TelaEditarPerfilBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.botaoFechar.setOnClickListener { finish() }
        binding.botaoSalvar.setOnClickListener { salvar() }

        carregarUsuario()
    }

    private fun carregarUsuario() {
        Firebase.banco.collection("usuarios").document(Firebase.idUsuario).get()
            .addOnSuccessListener { documento ->
                val nome = documento.getString("nome") ?: ""
                binding.campoNome.setText(nome)
                binding.textoIniciais.text = iniciais(nome)
                binding.textoEmail.text = documento.getString("email") ?: ""
                binding.campoEmail.setText(documento.getString("email") ?: "")
                val altura = documento.getDouble("altura") ?: 0.0
                if (altura > 0) {
                    binding.campoAltura.setText(String.format("%.2f", altura).replace('.', ','))
                }
                binding.campoNascimento.setText(documento.getString("nascimento") ?: "")

                val peso = documento.getDouble("peso") ?: 0.0
                if (peso > 0) {
                    binding.campoPeso.setText(formatarCarga(peso))
                }
            }
    }

    private fun salvar() {
        val nome = binding.campoNome.text.toString().trim()
        val peso = binding.campoPeso.text.toString().replace(',', '.').toDoubleOrNull() ?: 0.0
        val altura = binding.campoAltura.text.toString().replace(',', '.').toDoubleOrNull() ?: 0.0
        val nascimento = binding.campoNascimento.text.toString().trim()
        var tudoCerto = true

        binding.layoutNome.error = null
        binding.layoutPeso.error = null

        if (!nome.contains(" ")) {
            binding.layoutNome.error = getString(R.string.erro_nome_sobrenome)
            tudoCerto = false
        }
        if (peso < 30 || peso > 300) {
            binding.layoutPeso.error = getString(R.string.erro_peso)
            tudoCerto = false
        }

        binding.campoAltura.error = null
        if (altura < 1 || altura > 2.5) {
            binding.campoAltura.error = getString(R.string.erro_altura)
            tudoCerto = false
        }
        binding.campoNascimento.error = null
        if (nascimento.isNotEmpty() && !Regex("""\d{2}/\d{2}/\d{4}""").matches(nascimento)) {
            binding.campoNascimento.error = getString(R.string.erro_nascimento)
            tudoCerto = false
        }
        if (!tudoCerto) {
            return
        }

        binding.botaoSalvar.isEnabled = false

        val referencia = Firebase.banco.collection("usuarios").document(Firebase.idUsuario)
        referencia.update("nome", nome, "peso", peso, "altura", altura, "nascimento", nascimento)
            .addOnSuccessListener { finish() }
            .addOnFailureListener { binding.botaoSalvar.isEnabled = true }
    }

    private fun iniciais(nome: String): String {
        val partes = nome.trim().split(" ")
        if (partes.size == 1) {
            return partes[0].take(1).uppercase()
        }
        return (partes[0].take(1) + partes[partes.size - 1].take(1)).uppercase()
    }
}
