package br.com.novameridiana

fun main() {
    var count = 0
    fun test(label: String, block: () -> Unit) { block(); count++; println("PASS $count - $label") }
    val hero = Hero("Ayla", HeroClass.MAGE)
    val ready = hero.copy(introSeen = true)
    test("Nome vazio") { check(Game.create("   ", HeroClass.MAGE) == null) }
    test("Nome curto") { check(Game.create("A", HeroClass.MAGE) == null) }
    test("Nome longo") { check(Game.create("a".repeat(21), HeroClass.MAGE) == null) }
    test("Nome sem letras") { check(Game.create("123", HeroClass.MAGE) == null) }
    test("Separador inválido") { check(Game.create("A|B", HeroClass.MAGE) == null) }
    test("Nome acentuado e trim") { check(Game.create("  Áyla  ", HeroClass.MAGE)?.name == "Áyla") }
    test("Classes Guerreiro, Mago, Arqueiro") { check(HeroClass.values().map { it.label } == listOf("Guerreiro", "Mago", "Arqueiro")) }
    test("Todas as classes podem ser salvas") { HeroClass.values().forEach { check(Game.create("Ayla", it)?.role == it) } }
    test("Estado inicial: nível 1, XP 0") { check(hero.xp == 0 && hero.level == 1 && hero.progress == 0f) }
    test("Não permite responder antes da introdução") { check(Game.answer(hero, 0, 1).kind == ResultKind.INVALID) }
    test("Três alternativas por desafio") { check(Missions.all.size == 3 && Missions.all.all { it.answers.size == 3 }) }
    test("Sequência de respostas planejada") { check(Missions.all.map { it.correct } == listOf(1, 2, 2)) }
    test("Primeiro erro encerra a jornada") { val r = Game.answer(ready, 0, 0); check(r.kind == ResultKind.DEFEAT && r.hero == null && r.message == Missions.all[0].defeat) }
    val first = Game.answer(ready, 0, 1).hero!!
    test("Primeiro acerto: XP 50, nível 1") { check(first.completed == 1 && first.xp == 50 && first.level == 1) }
    test("Escolha repetida não concede XP") { check(Game.answer(first, 0, 1).kind == ResultKind.INVALID) }
    test("Desafio futuro bloqueado") { check(Game.answer(ready, 2, 2).kind == ResultKind.INVALID) }
    test("Alternativa inválida não provoca derrota") { check(Game.answer(ready, 0, 99).kind == ResultKind.INVALID) }
    val second = Game.answer(first, 1, 2).hero!!
    test("Segundo acerto: XP 125, ainda nível 1") { check(second.xp == 125 && second.level == 1) }
    val final = Game.answer(second, 2, 2).hero!!
    test("Terceiro acerto: XP 225, nível 2, barra cheia") { check(final.finished && final.xp == 225 && final.level == 2 && final.progress == 1f) }
    test("Progresso da barra baseado no XP") { check(first.progress == 50f/225 && second.progress == 125f/225) }
    test("Final não permite XP extra") { check(Game.answer(final, 3, 0).kind == ResultKind.INVALID) }
    listOf(ready, first, second).forEachIndexed { i, h ->
        test("Todas as alternativas erradas do desafio ${i+1} causam derrota") {
            Missions.all[i].answers.indices.filter { it != Missions.all[i].correct }.forEach { choice ->
                val r = Game.answer(h, i, choice); check(r.kind == ResultKind.DEFEAT && r.hero == null && r.message == Missions.all[i].defeat)
            }
        }
    }
    test("Serialização de todos os estados") { listOf(hero, ready, first, second, final, final.copy(endingSeen = true)).forEach { check(HeroCodec.decode(HeroCodec.encode(it)) == it) } }
    test("Dados corrompidos, antigos ou incoerentes são rejeitados") {
        listOf(null, "", "1|Ayla|MAGE|0", "2|Ayla|BAD|0|true|false", "2|Ayla|MAGE|4|true|false", "2|Ayla|MAGE|-1|true|false", "2|Ayla|MAGE|1|false|false", "2|Ayla|MAGE|1|true|true", "2|Ayla|MAGE|0|x|false").forEach { check(HeroCodec.decode(it) == null) }
    }
    println("TOTAL: $count testes aprovados (Kotlin/JVM; sem Android).")
}
