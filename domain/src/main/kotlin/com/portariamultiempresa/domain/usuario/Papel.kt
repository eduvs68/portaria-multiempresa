package com.portariamultiempresa.domain.usuario

/**
 * O nível diz quem está acima de quem. Os papéis podem mudar de nome, ou ganhar
 * outros no meio, como gestor e diretor, sem mexer nas regras.
 */
enum class Papel(
    val nivel: Int,
) {
    CAMINHONEIRO(10),
    OFICINA(10),
    ESCRITORIO(20),
    EMPRESARIO(30),
    ADMIN(40),
    ;

    fun estaAcimaDe(outro: Papel) = nivel > outro.nivel

    fun alcanca(minimo: Papel) = nivel >= minimo.nivel
}
