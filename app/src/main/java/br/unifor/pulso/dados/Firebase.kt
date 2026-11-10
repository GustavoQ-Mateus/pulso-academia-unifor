package br.unifor.pulso.dados

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

object Firebase {
    val autenticacao: FirebaseAuth get() = FirebaseAuth.getInstance()
    val banco: FirebaseFirestore get() = FirebaseFirestore.getInstance()
    val uid: String get() = autenticacao.currentUser?.uid ?: ""
}
