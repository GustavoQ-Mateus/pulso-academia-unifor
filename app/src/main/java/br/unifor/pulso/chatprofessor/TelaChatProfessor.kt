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
import br.unifor.pulso.databinding.TelaChatProfessorBinding

class TelaChatProfessor : AppCompatActivity() {

    private lateinit var binding: TelaChatProfessorBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = TelaChatProfessorBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.botaoVoltar.setOnClickListener { finish() }
        binding.botaoTentar.setOnClickListener { conferirInternet() }
        binding.botaoEnviar.setOnClickListener { enviar() }

        mensagemDoProfessor("Oi Carla! Vi que você concluiu o treino de perna hoje, mandou bem 💪")
        minhaMensagem("Professor, posso aumentar a carga do agachamento na próxima semana?")
        mensagemDoProfessor("Pode sim! Vamos pra 45kg. Qualquer desconforto, me avisa por aqui.")

        conferirInternet()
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
            mostrarNaoEnviada(balao)
        }
    }

    private fun mostrarNaoEnviada(balao: TextView) {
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
}
