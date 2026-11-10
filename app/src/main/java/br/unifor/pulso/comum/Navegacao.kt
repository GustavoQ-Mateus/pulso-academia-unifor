package br.unifor.pulso.comum

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import br.unifor.pulso.R
import br.unifor.pulso.admin.TelaDashboard
import br.unifor.pulso.aparelhos.TelaAparelhos
import br.unifor.pulso.aulasadmin.TelaGestaoAulas
import br.unifor.pulso.configuracoes.TelaConfiguracoes
import br.unifor.pulso.exercicios.TelaExercicios
import br.unifor.pulso.usuarios.TelaUsuarios
import br.unifor.pulso.aulas.TelaAulas
import br.unifor.pulso.inicio.TelaInicio
import br.unifor.pulso.notificacoes.TelaNotificacoes
import br.unifor.pulso.perfil.TelaPerfil
import br.unifor.pulso.treinos.TelaTreinos
import com.google.android.material.bottomnavigation.BottomNavigationView

fun configurarNavegacao(tela: AppCompatActivity, navegacao: BottomNavigationView, abaAtual: Int) {
    navegacao.selectedItemId = abaAtual

    navegacao.setOnItemSelectedListener { item ->
        var destino: Class<*>? = null

        if (item.itemId == R.id.navInicio) {
            destino = TelaInicio::class.java
        }
        if (item.itemId == R.id.navTreinos) {
            destino = TelaTreinos::class.java
        }
        if (item.itemId == R.id.navAulas) {
            destino = TelaAulas::class.java
        }
        if (item.itemId == R.id.navNotificacoes) {
            destino = TelaNotificacoes::class.java
        }
        if (item.itemId == R.id.navPerfil) {
            destino = TelaPerfil::class.java
        }

        if (destino != null && destino != tela.javaClass) {
            val intent = Intent(tela, destino)
            intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)
            tela.startActivity(intent)
        }
        false
    }
}

fun configurarNavegacaoAdmin(tela: AppCompatActivity, navegacao: BottomNavigationView, abaAtual: Int) {
    navegacao.selectedItemId = abaAtual

    navegacao.setOnItemSelectedListener { item ->
        var destino: Class<*>? = null

        if (item.itemId == R.id.navAdminInicio) {
            destino = TelaDashboard::class.java
        }
        if (item.itemId == R.id.navAdminUsuarios) {
            destino = TelaUsuarios::class.java
        }
        if (item.itemId == R.id.navAdminAulas) {
            destino = TelaGestaoAulas::class.java
        }
        if (item.itemId == R.id.navAdminExercicios) {
            destino = TelaExercicios::class.java
        }
        if (item.itemId == R.id.navAdminPerfil) {
            destino = TelaConfiguracoes::class.java
        }

        if (destino != null && destino != tela.javaClass) {
            val intent = Intent(tela, destino)
            intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)
            tela.startActivity(intent)
        }
        false
    }
}
