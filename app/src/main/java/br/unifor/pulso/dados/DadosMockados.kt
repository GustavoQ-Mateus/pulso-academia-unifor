package br.unifor.pulso.dados

object DadosMockados {

    var nome = "Carla Luz"
    var senha = "Pulso2026"
    var renovacaoDoPlano = "15/10/2026"

    val alunos = mutableListOf(
        Usuario(nome = "Matheus Lima", matricula = "#0001", ativo = true),
        Usuario(nome = "Arthur Diógenes", matricula = "#0002", ativo = true),
        Usuario(nome = "Paulo Luan", matricula = "#0003", ativo = true),
        Usuario(nome = "Ana Clara", matricula = "#0004", ativo = false),
        Usuario(nome = "Thiago Narak", matricula = "#0005", ativo = true),
    )

    val aulas = mutableListOf(
        Aula(servico = "Circuito Funcional", horario = "08:00 - 09:00", instrutor = "Ronnison", vagas = 5, totalDeVagas = 15, inscrito = true, data = "Quinta-feira, 24 de setembro", sala = "Sala 2 · Complexo Esportivo"),
        Aula(servico = "Pilates", horario = "10:00 - 11:00", instrutor = "Thiago Narak", vagas = 0, totalDeVagas = 12, inscrito = false, data = "Quinta-feira, 24 de setembro", sala = "Studio de Pilates"),
        Aula(servico = "Lutas", horario = "19:00 - 20:00", instrutor = "Nascimento", vagas = 4, totalDeVagas = 20, inscrito = true, data = "Quinta-feira, 24 de setembro", sala = "Tatame de Lutas"),
    )

    val exerciciosCadastrados = mutableListOf(
        ExercicioCadastrado(nome = "Supino Reto", grupo = "Peito"),
        ExercicioCadastrado(nome = "Agachamento", grupo = "Pernas"),
        ExercicioCadastrado(nome = "Levantamento Terra", grupo = "Costas"),
        ExercicioCadastrado(nome = "Rosca Direta", grupo = "Braços"),
    )

    val aparelhos = mutableListOf(
        Aparelho(nome = "Esteira", tipo = "Cardio", patrimonio = "UNF-0101", operacional = true),
        Aparelho(nome = "Leg Press", tipo = "Musculação", patrimonio = "UNF-0118", operacional = true),
        Aparelho(nome = "Cadeira Extensora", tipo = "Musculação", patrimonio = "UNF-0142", operacional = false),
        Aparelho(nome = "Bicicleta Ergométrica", tipo = "Cardio", patrimonio = "UNF-0157", operacional = true),
    )
}
