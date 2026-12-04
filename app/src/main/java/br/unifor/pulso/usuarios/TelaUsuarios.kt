package br.unifor.pulso.usuarios

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.core.widget.doAfterTextChanged
import br.unifor.pulso.R
import br.unifor.pulso.comum.configurarNavegacaoAdmin
import br.unifor.pulso.dados.Firebase
import br.unifor.pulso.dados.Usuario
import br.unifor.pulso.databinding.FolhaAcoesUsuarioBinding
import br.unifor.pulso.databinding.FolhaExcluirContaBinding
import br.unifor.pulso.databinding.ItemUsuarioBinding
import br.unifor.pulso.databinding.TelaUsuariosBinding
import br.unifor.pulso.fichaaluno.TelaFichaAluno
import br.unifor.pulso.montartreino.TelaMontarTreino
import com.google.android.material.bottomsheet.BottomSheetDialog

class TelaUsuarios : AppCompatActivity() {

    private lateinit var binding: TelaUsuariosBinding
    private val alunos = mutableListOf<Usuario>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = TelaUsuariosBinding.inflate(layoutInflater)
        setContentView(binding.root)

        configurarNavegacaoAdmin(this, binding.navegacao, R.id.navAdminUsuarios)

        binding.campoBusca.doAfterTextChanged { mostrarUsuarios() }
        binding.botaoLimparBusca.setOnClickListener { binding.campoBusca.text = null }
    }

    override fun onResume() {
        super.onResume()
        carregarUsuarios()
    }

    private fun carregarUsuarios() {
        Firebase.banco.collection("usuarios").get()
            .addOnSuccessListener { resultado ->
                alunos.clear()
                for (documento in resultado.documents) {
                    val professor = documento.getBoolean("professor") ?: false
                    if (!professor) {
                        val aluno = Usuario(
                            id = documento.id,
                            nome = documento.getString("nome") ?: "",
                            email = documento.getString("email") ?: "",
                            matricula = documento.getString("matricula") ?: "",
                            ativo = documento.getBoolean("ativo") ?: true,
                        )
                        alunos.add(aluno)
                    }
                }
                mostrarUsuarios()
            }
    }

    private fun mostrarUsuarios() {
        val busca = binding.campoBusca.text.toString().trim()
        val encontrados = mutableListOf<Usuario>()
        for (aluno in alunos) {
            if (aluno.nome.contains(busca, ignoreCase = true) || aluno.matricula.contains(busca)) {
                encontrados.add(aluno)
            }
        }

        binding.listaUsuarios.removeAllViews()

        if (encontrados.isEmpty()) {
            binding.semResultado.visibility = View.VISIBLE
            binding.textoSemResultado.text = getString(R.string.nenhum_usuario_texto, busca)
            return
        }
        binding.semResultado.visibility = View.GONE

        for (aluno in encontrados) {
            val item = ItemUsuarioBinding.inflate(layoutInflater, binding.listaUsuarios, true)
            item.textoIniciais.text = iniciais(aluno.nome)
            item.textoNome.text = aluno.nome

            if (aluno.ativo) {
                item.textoStatus.text = getString(R.string.status_aluno, aluno.matricula, getString(R.string.ativo))
                item.textoStatus.setCompoundDrawablesRelativeWithIntrinsicBounds(R.drawable.ponto_anil_pequeno, 0, 0, 0)
            } else {
                item.textoStatus.text = getString(R.string.status_aluno, aluno.matricula, getString(R.string.inativo))
                item.textoStatus.setCompoundDrawablesRelativeWithIntrinsicBounds(R.drawable.ponto_cinza, 0, 0, 0)
            }

            item.botaoMenu.setOnClickListener { mostrarAcoes(aluno) }
        }
    }

    private fun iniciais(nome: String): String {
        val partes = nome.trim().split(" ")
        if (partes.size == 1) {
            return partes[0].take(1).uppercase()
        }
        return (partes[0].take(1) + partes[partes.size - 1].take(1)).uppercase()
    }

    private fun mostrarAcoes(aluno: Usuario) {
        val dialogo = BottomSheetDialog(this)
        val folha = FolhaAcoesUsuarioBinding.inflate(layoutInflater)
        dialogo.setContentView(folha.root)

        folha.textoTitulo.text = getString(R.string.titulo_acoes, aluno.nome, aluno.matricula)
        if (!aluno.ativo) {
            folha.acaoDesativar.setText(R.string.ativar_usuario)
        }

        folha.acaoVerFicha.setOnClickListener {
            dialogo.dismiss()
            abrir(TelaFichaAluno::class.java, aluno)
        }
        folha.acaoMontarTreino.setOnClickListener {
            dialogo.dismiss()
            abrir(TelaMontarTreino::class.java, aluno)
        }
        folha.acaoDesativar.setOnClickListener {
            dialogo.dismiss()
            Firebase.banco.collection("usuarios").document(aluno.id)
                .update("ativo", !aluno.ativo)
                .addOnSuccessListener { carregarUsuarios() }
        }
        folha.acaoExcluir.setOnClickListener {
            dialogo.dismiss()
            confirmarExclusao(aluno)
        }

        dialogo.show()
    }

    private fun confirmarExclusao(aluno: Usuario) {
        val dialogo = BottomSheetDialog(this)
        val folha = FolhaExcluirContaBinding.inflate(layoutInflater)
        dialogo.setContentView(folha.root)

        val nomeEmMaiusculas = aluno.nome.uppercase()
        folha.textoTitulo.text = getString(R.string.excluir_conta_de, aluno.nome)
        folha.textoConfirmar.text = getString(R.string.digite_para_confirmar, nomeEmMaiusculas)

        folha.campoConfirmar.doAfterTextChanged {
            folha.botaoExcluir.isEnabled = it.toString().trim() == nomeEmMaiusculas
        }
        folha.botaoCancelar.setOnClickListener { dialogo.dismiss() }
        folha.botaoExcluir.setOnClickListener {
            folha.botaoExcluir.isEnabled = false
            Firebase.banco.collection("usuarios").document(aluno.id).delete()
                .addOnSuccessListener {
                    dialogo.dismiss()
                    carregarUsuarios()
                }
        }

        dialogo.show()
    }

    private fun abrir(tela: Class<*>, aluno: Usuario) {
        val intent = Intent(this, tela)
        intent.putExtra("id", aluno.id)
        intent.putExtra("nome", aluno.nome)
        intent.putExtra("matricula", aluno.matricula)
        startActivity(intent)
    }
}
