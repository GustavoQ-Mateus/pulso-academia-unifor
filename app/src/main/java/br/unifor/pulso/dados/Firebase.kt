package br.unifor.pulso.dados

import android.content.Context
import android.content.SharedPreferences
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

enum class ResultadoConta {
    OK,
    EMAIL_JA_CADASTRADO,
    NAO_ENCONTRADO,
    SENHA_INCORRETA,
    SENHA_REPETIDA,
    FALHA,
}

object Firebase {
    private lateinit var preferencias: SharedPreferences

    val banco: FirebaseFirestore get() = FirebaseFirestore.getInstance()

    var idUsuario = ""
        private set
    var ehProfessor = false
        private set

    fun iniciar(contexto: Context) {
        preferencias = contexto.getSharedPreferences("sessao", Context.MODE_PRIVATE)
        idUsuario = preferencias.getString("idUsuario", "") ?: ""
        ehProfessor = preferencias.getBoolean("professor", false)
    }

    val logado: Boolean get() = idUsuario.isNotEmpty()

    private fun usuarios() = banco.collection("usuarios")

    private fun guardarSessao(documento: DocumentSnapshot) {
        idUsuario = documento.id
        ehProfessor = documento.getBoolean("professor") ?: false
        val nome = documento.getString("nome") ?: ""
        preferencias.edit()
            .putString("idUsuario", idUsuario)
            .putBoolean("professor", ehProfessor)
            .putString("nome", nome)
            .apply()
    }

    fun sair() {
        idUsuario = ""
        ehProfessor = false
        preferencias.edit().clear().apply()
    }

    fun cadastrar(nome: String, email: String, senha: String, aoTerminar: (ResultadoConta) -> Unit) {
        val referencia = usuarios().document(email.trim().lowercase())
        val dados = hashMapOf(
            "nome" to nome.trim(),
            "email" to email.trim().lowercase(),
            "senha" to senha,
            "matricula" to "",
            "professor" to false,
            "ativo" to true,
            "renovacaoDoPlano" to "",
        )
        banco.runTransaction { transacao ->
            if (transacao.get(referencia).exists()) {
                false
            } else {
                transacao.set(referencia, dados)
                true
            }
        }.addOnSuccessListener { criado ->
            if (!criado) {
                aoTerminar(ResultadoConta.EMAIL_JA_CADASTRADO)
                return@addOnSuccessListener
            }
            referencia.get()
                .addOnSuccessListener { guardarSessao(it); aoTerminar(ResultadoConta.OK) }
                .addOnFailureListener { aoTerminar(ResultadoConta.FALHA) }
        }.addOnFailureListener { aoTerminar(ResultadoConta.FALHA) }
    }

    fun entrar(email: String, senha: String, aoTerminar: (ResultadoConta) -> Unit) {
        usuarios().document(email.trim().lowercase()).get()
            .addOnSuccessListener { documento ->
                if (documento.exists() && documento.getString("senha") == senha) {
                    guardarSessao(documento)
                    aoTerminar(ResultadoConta.OK)
                } else {
                    aoTerminar(ResultadoConta.SENHA_INCORRETA)
                }
            }
            .addOnFailureListener { aoTerminar(ResultadoConta.FALHA) }
    }

    fun emailCadastrado(email: String, aoTerminar: (ResultadoConta) -> Unit) {
        usuarios().document(email.trim().lowercase()).get()
            .addOnSuccessListener {
                aoTerminar(if (it.exists()) ResultadoConta.OK else ResultadoConta.NAO_ENCONTRADO)
            }
            .addOnFailureListener { aoTerminar(ResultadoConta.FALHA) }
    }

    fun alterarSenha(atual: String, nova: String, aoTerminar: (ResultadoConta) -> Unit) {
        val referencia = usuarios().document(idUsuario)
        referencia.get()
            .addOnSuccessListener { documento ->
                when {
                    documento.getString("senha") != atual -> aoTerminar(ResultadoConta.SENHA_INCORRETA)
                    nova == atual -> aoTerminar(ResultadoConta.SENHA_REPETIDA)
                    else -> referencia.update("senha", nova)
                        .addOnSuccessListener { aoTerminar(ResultadoConta.OK) }
                        .addOnFailureListener { aoTerminar(ResultadoConta.FALHA) }
                }
            }
            .addOnFailureListener { aoTerminar(ResultadoConta.FALHA) }
    }
}

fun senhaForte(senha: String): Boolean {
    return senha.length >= 8 && senha.any { it.isDigit() } && senha.any { it.isUpperCase() }
}

fun lerExercicio(documento: DocumentSnapshot): Exercicio {
    return Exercicio(
        id = documento.id,
        nome = documento.getString("nome") ?: "",
        grupo = documento.getString("grupo") ?: "",
        carga = documento.getDouble("carga") ?: 0.0,
        series = (documento.getLong("series") ?: 0).toInt(),
        repeticoes = (documento.getLong("repeticoes") ?: 0).toInt(),
        equipamentos = documento.getString("equipamentos") ?: "",
        descanso = (documento.getLong("descanso") ?: 0).toInt(),
        cargaAtualizadaEm = documento.getLong("cargaAtualizadaEm") ?: 0,
    )
}

fun diasSeguidos(datas: List<Long>): Int {
    val dias = mutableListOf<LocalDate>()
    for (data in datas) {
        dias.add(Instant.ofEpochMilli(data).atZone(ZoneId.systemDefault()).toLocalDate())
    }
    var dia = LocalDate.now()
    if (!dias.contains(dia)) {
        dia = dia.minusDays(1)
    }
    var total = 0
    while (dias.contains(dia)) {
        total = total + 1
        dia = dia.minusDays(1)
    }
    return total
}

fun carregarPlano(aoCarregar: (String, Double) -> Unit) {
    Firebase.banco.collection("usuarios").document(Firebase.idUsuario).get()
        .addOnSuccessListener { documento ->
            aoCarregar(documento.getString("plano") ?: "", documento.getDouble("valorDoPlano") ?: 0.0)
        }
}
