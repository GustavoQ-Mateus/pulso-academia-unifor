package br.unifor.pulso.aulasadmin

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.widget.doAfterTextChanged
import br.unifor.pulso.R
import br.unifor.pulso.comum.configurarNavegacaoAdmin
import br.unifor.pulso.dados.Aula
import br.unifor.pulso.dados.Firebase
import br.unifor.pulso.databinding.FolhaExcluirAulaBinding
import br.unifor.pulso.databinding.ItemAulaAdminBinding
import br.unifor.pulso.databinding.TelaGestaoAulasBinding
import br.unifor.pulso.novaaula.TelaNovaAula
import com.google.android.material.bottomsheet.BottomSheetDialog

class TelaGestaoAulas : AppCompatActivity() {

    private lateinit var binding: TelaGestaoAulasBinding
    private val aulas = mutableListOf<Aula>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = TelaGestaoAulasBinding.inflate(layoutInflater)
        setContentView(binding.root)

        configurarNavegacaoAdmin(this, binding.navegacao, R.id.navAdminAulas)

        binding.botaoAdicionar.setOnClickListener {
            startActivity(Intent(this, TelaNovaAula::class.java))
        }
        binding.campoBusca.doAfterTextChanged { mostrarAulas() }
    }

    override fun onResume() {
        super.onResume()
        carregarAulas()
    }

    private fun carregarAulas() {
        Firebase.banco.collection("aulas").get()
            .addOnSuccessListener { resultado ->
                aulas.clear()
                for (documento in resultado.documents) {
                    val inscritos = documento.get("inscritos") as? List<*> ?: listOf<String>()
                    val aula = Aula(
                        id = documento.id,
                        servico = documento.getString("servico") ?: "",
                        totalDeVagas = (documento.getLong("totalDeVagas") ?: 0).toInt(),
                    )
                    aula.vagas = aula.totalDeVagas - inscritos.size
                    aulas.add(aula)
                }
                mostrarAulas()
            }
    }

    private fun mostrarAulas() {
        val busca = binding.campoBusca.text.toString().trim()
        binding.listaAulas.removeAllViews()

        for (aula in aulas) {
            if (!aula.servico.contains(busca, ignoreCase = true)) {
                continue
            }

            val cartao = ItemAulaAdminBinding.inflate(layoutInflater, binding.listaAulas, true)
            val matriculados = aula.totalDeVagas - aula.vagas
            cartao.textoNome.text = aula.servico
            cartao.barraOcupacao.max = aula.totalDeVagas
            cartao.barraOcupacao.progress = matriculados
            cartao.textoOcupacao.text = getString(R.string.alunos_matriculados, matriculados, aula.totalDeVagas)
            cartao.botaoMenu.setOnClickListener { confirmarExclusao(aula) }
        }
    }

    private fun confirmarExclusao(aula: Aula) {
        val dialogo = BottomSheetDialog(this)
        val folha = FolhaExcluirAulaBinding.inflate(layoutInflater)
        dialogo.setContentView(folha.root)

        folha.textoTitulo.text = getString(R.string.excluir_aula_de, aula.servico)
        folha.textoAviso.text = getString(R.string.excluir_aula_texto, aula.totalDeVagas - aula.vagas)

        folha.botaoCancelar.setOnClickListener { dialogo.dismiss() }
        folha.botaoExcluir.setOnClickListener {
            folha.botaoExcluir.isEnabled = false
            Firebase.banco.collection("aulas").document(aula.id).delete()
                .addOnSuccessListener {
                    dialogo.dismiss()
                    carregarAulas()
                }
        }

        dialogo.show()
    }
}
