package br.unifor.pulso.comum

fun formatarCarga(kg: Double): String {
    if (kg == kg.toInt().toDouble()) {
        return kg.toInt().toString()
    }
    return kg.toString().replace('.', ',')
}

fun formatarReais(valor: Double): String {
    return "R$ " + String.format("%.2f", valor).replace('.', ',')
}
