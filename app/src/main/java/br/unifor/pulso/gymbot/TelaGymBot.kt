package br.unifor.pulso.gymbot

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import br.unifor.pulso.R
import br.unifor.pulso.databinding.TelaGymBotBinding

class TelaGymBot : AppCompatActivity() {

    private lateinit var binding: TelaGymBotBinding
    private val espera = Handler(Looper.getMainLooper())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = TelaGymBotBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.botaoVoltar.setOnClickListener { finish() }

        mensagemDoBot("Olá, você está falando com o Gym Bot! Como posso te ajudar hoje?")
        minhaMensagem("Qual é o meu treino de hoje?")
        mensagemDoBot("Hoje você tem treino de perna: agachamento, leg press, cadeira extensora e stiff. Gostaria de ver os detalhes?")

        binding.botaoEnviar.setOnClickListener { enviar() }
    }

    override fun onDestroy() {
        super.onDestroy()
        espera.removeCallbacksAndMessages(null)
    }

    private fun enviar() {
        val texto = binding.campoMensagem.text.toString().trim()
        if (texto.isEmpty()) {
            return
        }

        minhaMensagem(texto)
        binding.campoMensagem.text = null

        binding.textoStatus.setText(R.string.digitando)
        binding.textoStatus.setTextColor(getColor(R.color.anil))
        val pontinhos = mensagemDoBot("• • •")

        espera.postDelayed({
            binding.listaMensagens.removeView(pontinhos)
            binding.textoStatus.setText(R.string.sempre_disponivel)
            binding.textoStatus.setTextColor(getColor(R.color.texto_secundario))
            mensagemDoBot("Tem sim! O Pilates de amanhã às 10:00 ainda tem vagas. Quer que eu faça sua inscrição?")
        }, 2000)
    }

    private fun minhaMensagem(texto: String) {
        val balao = criarBalao(texto)
        balao.setBackgroundResource(R.drawable.fundo_balao_enviado)
        balao.setTextColor(getColor(R.color.branco))
        (balao.layoutParams as LinearLayout.LayoutParams).gravity = Gravity.END
    }

    private fun mensagemDoBot(texto: String): TextView {
        val balao = criarBalao(texto)
        balao.setBackgroundResource(R.drawable.fundo_balao_bot)
        balao.setTextColor(getColor(R.color.anil))
        return balao
    }

    private fun criarBalao(texto: String): TextView {
        val balao = layoutInflater.inflate(R.layout.item_mensagem, binding.listaMensagens, false) as TextView
        balao.text = texto
        binding.listaMensagens.addView(balao)
        binding.rolagem.post { binding.rolagem.fullScroll(android.view.View.FOCUS_DOWN) }
        return balao
    }
}
