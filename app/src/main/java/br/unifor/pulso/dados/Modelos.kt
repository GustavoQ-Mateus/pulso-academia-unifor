package br.unifor.pulso.dados

data class Usuario(
    var id: String = "",
    var nome: String = "",
    var email: String = "",
    var matricula: String = "",
    var professor: Boolean = false,
    var ativo: Boolean = true,
    var renovacaoDoPlano: String = "",
)

data class Exercicio(
    var id: String = "",
    var nome: String = "",
    var grupo: String = "",
    var carga: Double = 0.0,
    var series: Int = 0,
    var repeticoes: Int = 0,
    var equipamentos: String = "",
    var descanso: Int = 0,
    var cargaAtualizadaEm: Long = 0,
)

data class Treino(
    var id: String = "",
    var grupo: String = "",
    var exercicios: List<Exercicio> = listOf(),
)

data class Aula(
    var id: String = "",
    var servico: String = "",
    var horario: String = "",
    var instrutor: String = "",
    var vagas: Int = 0,
    var totalDeVagas: Int = 0,
    var inscrito: Boolean = false,
    var inscritos: List<String> = listOf(),
    var data: String = "",
    var sala: String = "",
)

data class ExercicioCadastrado(
    var id: String = "",
    var nome: String = "",
    var grupo: String = "",
)

data class Aparelho(
    var id: String = "",
    var nome: String = "",
    var tipo: String = "",
    var patrimonio: String = "",
    var operacional: Boolean = true,
)
