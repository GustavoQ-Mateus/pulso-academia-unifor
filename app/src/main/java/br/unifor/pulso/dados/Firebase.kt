package br.unifor.pulso.dados

import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore

object Firebase {
    val banco: FirebaseFirestore get() = FirebaseFirestore.getInstance()
    var idUsuario = ""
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
    )
}
