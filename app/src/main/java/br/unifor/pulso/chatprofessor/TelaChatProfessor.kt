package br.unifor.pulso.chatprofessor

import android.content.res.ColorStateList
import android.net.ConnectivityManager
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import br.unifor.pulso.R
import br.unifor.pulso.dados.Firebase
import br.unifor.pulso.databinding.TelaChatProfessorBinding

data class Mensagem(val texto: String, val doAluno: Boolean, val data: Long)

class TelaChatProfessor : AppCompatActivity() {

    private lateinit var binding: TelaChatProfessorBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = TelaChatProfessorBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.botaoVoltar.setOnClickListener { finish() }
        binding.botaoTentar.setOnClickListener { conferirInternet() }
        binding.botaoEnviar.setOnClickListener { enviar() }

        conferirInternet()
        carregarProfessor()
        carregarMensagens()
    }

    private fun carregarProfessor() {
        Firebase.banco.collection("usuarios").get()
            .addOnSuccessListener { resultado ->
                for (documento in resultado.documents) {
                    val professor = documento.getBoolean("professor") ?: false
                    if (professor) {
                        val nome = documento.getString("nome") ?: ""
                        binding.textoNomeProfessor.text = "Prof. " + nome
                        binding.textoIniciaisProfessor.text = iniciais(nome)
                        binding.textoCargoProfessor.text = documento.getString("cargo") ?: ""
                        return@addOnSuccessListener
                    }
                }
            }
    }

    private fun carregarMensagens() {
        Firebase.banco.collection("usuarios").document(Firebase.idUsuario).collection("mensagens").get()
            .addOnSuccessListener { resultado ->
                val mensagens = mutableListOf<Mensagem>()
                for (documento in resultado.documents) {
                    val mensagem = Mensagem(
                        documento.getString("texto") ?: "",
                        documento.getBoolean("doAluno") ?: true,
                        documento.getLong("data") ?: 0,
                    )
                    mensagens.add(mensagem)
                }
                mensagens.sortBy { it.data }

                binding.listaMensagens.removeAllViews()
                for (mensagem in mensagens) {
                    if (mensagem.doAluno) {
                        minhaMensagem(mensagem.texto)
                    } else {
                        mensagemDoProfessor(mensagem.texto)
                    }
                }
            }
    }

    private fun temInternet(): Boolean {
        val conexao = getSystemService(CONNECTIVITY_SERVICE) as ConnectivityManager
        return conexao.activeNetwork != null
    }

    private fun conferirInternet() {
        if (temInternet()) {
            binding.bannerSemConexao.visibility = View.GONE
        } else {
            binding.bannerSemConexao.visibility = View.VISIBLE
        }
    }

    private fun enviar() {
        val texto = binding.campoMensagem.text.toString().trim()
        if (texto.isEmpty()) {
            return
        }
        binding.campoMensagem.text = null

        val balao = minhaMensagem(texto)
        if (!temInternet()) {
            mostrarNaoEnviada(balao, texto)
            return
        }
        salvarMensagem(balao, texto)
    }

    private fun salvarMensagem(balao: TextView, texto: String) {
        val mensagem = hashMapOf(
            "texto" to texto,
            "doAluno" to true,
            "data" to System.currentTimeMillis(),
        )

        Firebase.banco.collection("usuarios").document(Firebase.idUsuario).collection("mensagens").add(mensagem)
            .addOnFailureListener { mostrarNaoEnviada(balao, texto) }
    }

    private fun mostrarNaoEnviada(balao: TextView, texto: String) {
        balao.alpha = 0.5f

        val aviso = layoutInflater.inflate(R.layout.item_mensagem, binding.listaMensagens, false) as TextView
        aviso.setText(R.string.nao_enviada)
        aviso.setTextColor(getColor(R.color.erro))
        aviso.textSize = 13f
        aviso.setPadding(0, 0, 0, 0)
        aviso.compoundDrawablePadding = 12
        aviso.setCompoundDrawablesRelativeWithIntrinsicBounds(R.drawable.icone_alerta, 0, 0, 0)
        aviso.compoundDrawableTintList = ColorStateList.valueOf(getColor(R.color.erro))
        (aviso.layoutParams as LinearLayout.LayoutParams).gravity = Gravity.END
        (aviso.layoutParams as LinearLayout.LayoutParams).topMargin = 12
        binding.listaMensagens.addView(aviso)

        aviso.setOnClickListener {
            if (temInternet()) {
                balao.alpha = 1f
                binding.listaMensagens.removeView(aviso)
                binding.bannerSemConexao.visibility = View.GONE
                salvarMensagem(balao, texto)
            }
        }
        conferirInternet()
    }

    private fun minhaMensagem(texto: String): TextView {
        val balao = criarBalao(texto)
        balao.setBackgroundResource(R.drawable.fundo_balao_enviado)
        balao.setTextColor(getColor(R.color.branco))
        (balao.layoutParams as LinearLayout.LayoutParams).gravity = Gravity.END
        return balao
    }

    private fun mensagemDoProfessor(texto: String) {
        val balao = criarBalao(texto)
        balao.setBackgroundResource(R.drawable.fundo_balao_recebido)
    }

    private fun criarBalao(texto: String): TextView {
        val balao = layoutInflater.inflate(R.layout.item_mensagem, binding.listaMensagens, false) as TextView
        balao.text = texto
        binding.listaMensagens.addView(balao)
        binding.rolagem.post { binding.rolagem.fullScroll(View.FOCUS_DOWN) }
        return balao
    }

    private fun iniciais(nome: String): String {
        val partes = nome.trim().split(" ")
        if (partes.size == 1) {
            return partes[0].take(1).uppercase()
        }
        return (partes[0].take(1) + partes[partes.size - 1].take(1)).uppercase()
    }
}
