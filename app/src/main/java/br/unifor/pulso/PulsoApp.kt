package br.unifor.pulso

import android.app.Application
import br.unifor.pulso.dados.Firebase

class PulsoApp : Application() {
    override fun onCreate() {
        super.onCreate()
        Firebase.iniciar(this)
    }
}
