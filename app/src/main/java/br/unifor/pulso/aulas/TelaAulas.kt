package br.unifor.pulso.aulas

import android.net.ConnectivityManager
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import br.unifor.pulso.R
import br.unifor.pulso.comum.configurarNavegacao
import br.unifor.pulso.dados.Aula
import br.unifor.pulso.dados.Firebase
import br.unifor.pulso.databinding.ItemAulaBinding
import br.unifor.pulso.databinding.ItemChipDiaBinding
import br.unifor.pulso.databinding.TelaAulasBinding
import br.unifor.pulso.inscricao.FolhaConfirmarInscricao
import com.google.android.material.snackbar.Snackbar
import java.time.LocalDate

class TelaAulas : AppCompatActivity() {
    private lateinit var binding: TelaAulasBinding
    private var temInternet = true
    private val aulas = mutableListOf<Aula>()
    private val dias = listOf("Seg", "Ter", "Qua", "Qui", "Sex", "Sáb", "Dom")
    private var diaEscolhido = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = TelaAulasBinding.inflate(layoutInflater)
        setContentView(binding.root)

        configurarNavegacao(this, binding.navegacao, R.id.navAulas)
        binding.botaoTentar.setOnClickListener { conferirInternet() }

        diaEscolhido = dias[LocalDate.now().dayOfWeek.value - 1]
        for (dia in dias) {
            val chip = ItemChipDiaBinding.inflate(layoutInflater, binding.grupoDias, true).root
            chip.text = dia
            chip.isChecked = dia == diaEscolhido
            chip.setOnClickListener {
                diaEscolhido = dia
                mostrarAulas()
            }
        }
    }

    override fun onResume() {
        super.onResume()
        conferirInternet()
    }

    private fun conferirInternet() {
        val conexao = getSystemService(CONNECTIVITY_SERVICE) as ConnectivityManager
        temInternet = conexao.activeNetwork != null
        if (temInternet) {
            binding.bannerSemConexao.visibility = View.GONE
        } else {
            binding.bannerSemConexao.visibility = View.VISIBLE
        }
        carregarAulas()
    }

    private fun carregarAulas() {
        Firebase.banco.collection("aulas").get()
            .addOnSuccessListener { resultado ->
                aulas.clear()
                for (documento in resultado.documents) {
                    val inscritos = mutableListOf<String>()
                    val lista = documento.get("inscritos") as? List<*> ?: listOf<String>()
                    for (item in lista) {
                        inscritos.add(item.toString())
                    }

                    val aula = Aula(
                        id = documento.id,
                        servico = documento.getString("servico") ?: "",
                        horario = documento.getString("horario") ?: "",
                        instrutor = documento.getString("instrutor") ?: "",
                        totalDeVagas = (documento.getLong("totalDeVagas") ?: 0).toInt(),
                        inscritos = inscritos,
                        data = documento.getString("data") ?: "",
                        sala = documento.getString("sala") ?: "",
                    )
                    aula.vagas = aula.totalDeVagas - inscritos.size
                    aula.inscrito = inscritos.contains(Firebase.idUsuario)
                    aulas.add(aula)
                }
                mostrarAulas()
            }
            .addOnFailureListener { mostrarAulas() }
    }

    private fun mostrarAulas() {
        binding.listaAulas.removeAllViews()

        for (aula in aulas) {
            if (!aula.data.contains(diaEscolhido)) {
                continue
            }
            val cartao = ItemAulaBinding.inflate(layoutInflater, binding.listaAulas, true)
            cartao.textoServico.text = aula.servico
            cartao.textoHorario.text = aula.horario
            cartao.textoInstrutor.text = aula.instrutor

            if (aula.vagas > 0) {
                cartao.textoVagas.text = resources.getQuantityString(R.plurals.vagas_disponiveis, aula.vagas, aula.vagas)
            } else {
                cartao.textoVagas.text = getString(R.string.sem_vagas)
            }

            cartao.botaoInscrever.visibility = View.GONE
            cartao.textoIndisponivel.visibility = View.GONE
            cartao.botaoSair.visibility = View.GONE

            if (aula.inscrito) {
                cartao.botaoSair.visibility = View.VISIBLE
            } else if (aula.vagas > 0) {
                cartao.botaoInscrever.visibility = View.VISIBLE
            } else {
                cartao.textoIndisponivel.visibility = View.VISIBLE
            }

            if (!temInternet) {
                cartao.botaoInscrever.isEnabled = false
                cartao.textoIndisponivel.alpha = 0.5f
            }

            cartao.botaoInscrever.setOnClickListener {
                FolhaConfirmarInscricao(this, aula) { carregarAulas() }.mostrar()
            }
            cartao.botaoSair.setOnClickListener { sairDaAula(aula) }
        }
    }

    private fun sairDaAula(aula: Aula) {
        salvarInscritos(aula, aula.inscritos - Firebase.idUsuario)

        val snackbar = Snackbar.make(binding.root, getString(R.string.inscricao_cancelada, aula.servico), Snackbar.LENGTH_LONG)
        snackbar.setAnchorView(binding.navegacao)
        snackbar.setAction(R.string.desfazer) { salvarInscritos(aula, aula.inscritos + Firebase.idUsuario) }
        snackbar.show()
    }

    private fun salvarInscritos(aula: Aula, inscritos: List<String>) {
        Firebase.banco.collection("aulas").document(aula.id)
            .update("inscritos", inscritos)
            .addOnSuccessListener { carregarAulas() }
    }
}
