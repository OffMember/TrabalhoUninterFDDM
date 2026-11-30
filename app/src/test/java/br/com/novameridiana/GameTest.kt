package br.com.novameridiana

import org.junit.Assert.*
import org.junit.Test

class GameTest {
    private val hero = Hero("Ayla", HeroClass.MAGE, introSeen = true)
    @Test fun validation() {
        assertNull(Game.create(" ", HeroClass.MAGE))
        assertNull(Game.create("A|B", HeroClass.MAGE))
        assertEquals("Áyla", Game.create(" Áyla ", HeroClass.MAGE)?.name)
    }
    @Test fun introRequired() { assertEquals(ResultKind.INVALID, Game.answer(hero.copy(introSeen = false), 0, 1).kind) }
    @Test fun wrongAnswerEndsJourney() {
        val result = Game.answer(hero, 0, 0)
        assertEquals(ResultKind.DEFEAT, result.kind); assertNull(result.hero)
    }
    @Test fun progressAndNoDuplicateXp() {
        val first = Game.answer(hero, 0, 1).hero!!
        assertEquals(50, first.xp); assertEquals(1, first.level)
        assertEquals(ResultKind.INVALID, Game.answer(first, 0, 1).kind)
        val second = Game.answer(first, 1, 2).hero!!
        assertEquals(125, second.xp); assertEquals(1, second.level)
        val final = Game.answer(second, 2, 2).hero!!
        assertTrue(final.finished); assertEquals(225, final.xp); assertEquals(2, final.level)
        assertEquals(1f, final.progress, 0.0001f)
    }
    @Test fun allWrongChoicesEndJourney() {
        var current = hero
        Missions.all.forEachIndexed { i, mission ->
            mission.answers.indices.filter { it != mission.correct }.forEach { assertEquals(ResultKind.DEFEAT, Game.answer(current, i, it).kind) }
            current = Game.answer(current, i, mission.correct).hero!!
        }
    }
    @Test fun codec() {
        val progress = hero.copy(completed = 2)
        assertEquals(progress, HeroCodec.decode(HeroCodec.encode(progress)))
        assertNull(HeroCodec.decode("2|Ayla|MAGE|9|true|false"))
        assertNull(HeroCodec.decode("2|Ayla|MAGE|1|false|false"))
    }
}
