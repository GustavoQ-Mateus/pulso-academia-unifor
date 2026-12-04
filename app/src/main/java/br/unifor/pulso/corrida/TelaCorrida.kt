package br.unifor.pulso.corrida

import android.annotation.SuppressLint
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import br.unifor.pulso.R
import br.unifor.pulso.comum.mostrarToast
import br.unifor.pulso.dados.Firebase
import br.unifor.pulso.databinding.ItemEstatisticaCorridaBinding
import br.unifor.pulso.databinding.ItemEstatisticaResumoBinding
import br.unifor.pulso.databinding.TelaCorridaBinding
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class TelaCorrida : AppCompatActivity() {

    private lateinit var binding: TelaCorridaBinding
    private lateinit var gps: LocationManager
    private val relogio = Handler(Looper.getMainLooper())

    private var pausada = false
    private var segundos = 0
    private var metros = 0.0
    private var peso = 0.0
    private var ultimoPonto: Location? = null

    private val aoMudarDeLugar = LocationListener { ponto ->
        val anterior = ultimoPonto
        if (!pausada && anterior != null) {
            metros = metros + anterior.distanceTo(ponto)
        }
        ultimoPonto = ponto
    }

    @SuppressLint("MissingPermission")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = TelaCorridaBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.botaoPausar.setOnClickListener {
            pausada = !pausada
            ultimoPonto = null
            if (pausada) {
                binding.botaoPausar.setImageResource(R.drawable.icone_reproduzir)
            } else {
                binding.botaoPausar.setImageResource(R.drawable.icone_pausar)
            }
        }
        binding.botaoFinalizar.setOnClickListener {
            mostrarToast(binding.root, getString(R.string.segure_para_finalizar), null)
        }
        binding.botaoFinalizar.setOnLongClickListener {
            finalizar()
            true
        }
        binding.botaoVoltar.setOnClickListener { finish() }

        gps = getSystemService(LOCATION_SERVICE) as LocationManager
        gps.requestLocationUpdates(LocationManager.GPS_PROVIDER, 1000, 0f, aoMudarDeLugar)

        atualizar()
        relogio.postDelayed(object : Runnable {
            override fun run() {
                if (!pausada) {
                    segundos = segundos + 1
                }
                atualizar()
                relogio.postDelayed(this, 1000)
            }
        }, 1000)

        carregarAluno()
    }

    override fun onDestroy() {
        super.onDestroy()
        relogio.removeCallbacksAndMessages(null)
        gps.removeUpdates(aoMudarDeLugar)
    }

    private fun carregarAluno() {
        Firebase.banco.collection("usuarios").document(Firebase.idUsuario).get()
            .addOnSuccessListener { documento ->
                val nome = documento.getString("nome") ?: ""
                binding.textoNomeAluno.text = nome
                binding.textoIniciaisAluno.text = iniciais(nome)
                peso = documento.getDouble("peso") ?: 0.0
            }
    }

    private fun quilometros(): Double {
        return metros / 1000
    }

    private fun calorias(): Int {
        return (quilometros() * peso).toInt()
    }

    private fun tempo(): String {
        return String.format("%02d:%02d", segundos / 60, segundos % 60)
    }

    private fun ritmo(): String {
        if (quilometros() < 0.01) {
            return "--:-- /km"
        }
        val segundosPorKm = (segundos / quilometros()).toInt()
        return String.format("%d:%02d /km", segundosPorKm / 60, segundosPorKm % 60)
    }

    private fun distancia(): String {
        return String.format("%.2f km", quilometros()).replace('.', ',')
    }

    private fun atualizar() {
        binding.textoTempo.text = tempo()
        preencher(binding.estatisticaDistancia, distancia(), R.string.distancia)
        preencher(binding.estatisticaRitmo, ritmo(), R.string.ritmo_atual)
        preencher(binding.estatisticaCalorias, calorias().toString() + " kcal", R.string.calorias)
    }

    private fun finalizar() {
        relogio.removeCallbacksAndMessages(null)
        gps.removeUpdates(aoMudarDeLugar)

        val corrida = hashMapOf(
            "distancia" to quilometros(),
            "tempo" to tempo(),
            "ritmo" to ritmo(),
            "calorias" to calorias(),
            "data" to System.currentTimeMillis(),
        )
        Firebase.banco.collection("usuarios").document(Firebase.idUsuario).collection("corridas").add(corrida)

        preencher(binding.resumoDistancia, R.string.distancia, distancia())
        preencher(binding.resumoRitmo, R.string.ritmo_medio, ritmo())
        preencher(binding.resumoTempo, R.string.tempo, tempo())
        preencher(binding.resumoCalorias, R.string.calorias, calorias().toString() + " kcal")
        binding.textoDataCorrida.text = SimpleDateFormat("dd 'de' MMMM 'de' yyyy", Locale("pt", "BR")).format(Date())
        binding.mapa.setImageResource(R.drawable.mapa_campus)
        binding.emAndamento.visibility = View.GONE
        binding.resumo.visibility = View.VISIBLE
    }

    private fun preencher(item: ItemEstatisticaCorridaBinding, valor: String, rotulo: Int) {
        item.textoValor.text = valor
        item.textoRotulo.setText(rotulo)
    }

    private fun preencher(item: ItemEstatisticaResumoBinding, rotulo: Int, valor: String) {
        item.textoRotulo.setText(rotulo)
        item.textoValor.text = valor
    }

    private fun iniciais(nome: String): String {
        val partes = nome.trim().split(" ")
        if (partes.size == 1) {
            return partes[0].take(1).uppercase()
        }
        return (partes[0].take(1) + partes[partes.size - 1].take(1)).uppercase()
    }
}
