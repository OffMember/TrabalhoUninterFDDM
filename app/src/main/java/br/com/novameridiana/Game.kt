package br.com.novameridiana

enum class HeroClass(val label: String, val description: String, val symbol: String) {
    WARRIOR("Guerreiro", "Força e coragem", "I"),
    MAGE("Mago", "Conhecimento e mistério", "II"),
    ARCHER("Arqueiro", "Precisão e instinto", "III")
}

data class Hero(val name: String, val role: HeroClass, val completed: Int = 0,
                val introSeen: Boolean = false, val endingSeen: Boolean = false) {
    val xp: Int get() = Missions.all.take(completed).sumOf { it.xp }
    val level: Int get() = if (finished) 2 else 1
    val finished: Boolean get() = completed == Missions.all.size
    val progress: Float get() = xp.toFloat() / Missions.totalXp
}

data class Mission(val title: String, val story: String, val question: String,
                   val answers: List<String>, val correct: Int, val xp: Int, val defeat: String)

object Story {
    const val intro = "Você está vivendo normalmente sua vida quando, de repente, sente uma tontura muito forte, perdendo sua força e sentindo sua pressão cair. Quando você cai no chão, uma poça de água aparece e, magicamente, essa poça te leva para um lugar muito, muito distante. Você acorda no meio de uma floresta. Na sua frente, uma criatura que você nunca viu antes: verde, pequena, de orelhas pontudas. E a única coisa que você consegue pensar é: \"Tem um monstro vindo aí e ele tá muito contrariado, ein\"."
    const val ending = "O monstro verde perde a consciência e então desmaia. Quando a poeira abaixa e você se acalma, de longe você enxerga uma vila, casas de madeira."
    const val extra = "Nova Meridiana foi usada para esse trabalho com um futuro direito autoral meu. São cerca de 7 livros que eu tenho escrevendo há anos, e é um RPG de verdade. Nesse joguinho, eu usei uma variação da introdução do meu RPG, que é basicamente um Isekai (gênero para vivência em outro mundo). Achei que fosse um ótimo momento para usar essa temática, espero que goste, professor.\n\nCom amor, Rafael Carvalho @Offmember.\n\nPs: tente clicar no botão de sair!"
}

object Missions {
    val all = listOf(
        Mission("Monstro esverdeado", "O monstro vai até você com uma faca rudimentar de pedra mal-acabada. Por algum motivo, ele parece estar muito bravo com você.",
            "O que você faz?", listOf("Atacar antes dele", "Rolar para esquivar", "Fugir"), 1, 50,
            "Você ainda está desnorteado por tudo que aconteceu e não reage a tempo."),
        Mission("Um instante de silêncio", "Você consegue esquivar do ataque dele, e ele cai no chão tentando te atacar.",
            "O que você faz com o monstro no chão, desnorteado?", listOf("Tentar conversar com ele", "Fugir", "Atacar ele"), 2, 75,
            "Ele grita com tudo, dizendo uma língua que você não entende, e te ataca de surpresa."),
        Mission("O último sopro", "Você ataca ele, ele desmaia, mas com seu último sopro de vida, tenta enfiar uma faca em você.",
            "E agora?", listOf("Desviar da faca", "Atacar novamente", "Segurar a mão dele"), 2, 100,
            "Ele consegue ser mais rápido que você.")
    )
    val totalXp: Int get() = all.sumOf { it.xp }
}

enum class ResultKind { SUCCESS, DEFEAT, INVALID }
data class Outcome(val hero: Hero?, val message: String, val kind: ResultKind)

object Game {
    fun nameError(raw: String): String? {
        val name = raw.trim()
        return when {
            name.length !in 2..20 -> "Informe um nome de 2 a 20 caracteres."
            !name.any { it.isLetter() } -> "O nome precisa conter letras."
            !name.all { it.isLetter() || it.isDigit() || it == ' ' || it == '-' } ->
                "Use apenas letras, números, espaços ou hífen."
            else -> null
        }
    }
    fun create(raw: String, role: HeroClass): Hero? =
        if (nameError(raw) == null) Hero(raw.trim(), role) else null

    fun answer(hero: Hero, missionIndex: Int, choice: Int): Outcome {
        if (!hero.introSeen || hero.completed !in Missions.all.indices || missionIndex != hero.completed)
            return Outcome(hero, "Esta escolha não está disponível.", ResultKind.INVALID)
        val mission = Missions.all[missionIndex]
        if (choice !in mission.answers.indices)
            return Outcome(hero, "Alternativa inválida.", ResultKind.INVALID)
        if (choice != mission.correct) return Outcome(null, mission.defeat, ResultKind.DEFEAT)
        return Outcome(hero.copy(completed = hero.completed + 1), "", ResultKind.SUCCESS)
    }
}

// A campanha 1.1 tem seu próprio formato, sem importar missões da história antiga.
object HeroCodec {
    fun encode(hero: Hero): String = "2|${hero.name}|${hero.role.name}|${hero.completed}|${hero.introSeen}|${hero.endingSeen}"
    fun decode(raw: String?): Hero? {
        val fields = raw?.split('|') ?: return null
        if (fields.size != 6 || fields[0] != "2") return null
        val role = HeroClass.values().firstOrNull { it.name == fields[2] } ?: return null
        val completed = fields[3].toIntOrNull() ?: return null
        val intro = fields[4].toBooleanStrictOrNull() ?: return null
        val ending = fields[5].toBooleanStrictOrNull() ?: return null
        if (completed !in 0..Missions.all.size || (completed > 0 && !intro) ||
            (ending && completed != Missions.all.size)) return null
        return Game.create(fields[1], role)?.copy(completed = completed, introSeen = intro, endingSeen = ending)
    }
}
