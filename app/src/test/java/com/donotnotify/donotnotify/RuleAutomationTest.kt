package com.donotnotify.donotnotify

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class RuleAutomationTest {

    private val a = BlockerRule(packageName = "com.a")
    private val b = BlockerRule(packageName = "com.b")
    private val c = BlockerRule(packageName = "com.c")
    private val rules = listOf(a, b, c)

    @Test
    fun `actions map to the enabled flag`() {
        assertEquals(true, RuleAutomation.enabledStateFor("com.donotnotify.donotnotify.action.ENABLE_RULES"))
        assertEquals(false, RuleAutomation.enabledStateFor("com.donotnotify.donotnotify.action.DISABLE_RULES"))
        assertNull(RuleAutomation.enabledStateFor("something.else"))
        assertNull(RuleAutomation.enabledStateFor(null))
    }

    @Test
    fun `one id selects only its rule`() {
        assertEquals(setOf(b.id), RuleAutomation.targetIds(rules, b.id))
    }

    @Test
    fun `several ids select each of their rules, whatever the spacing`() {
        assertEquals(setOf(a.id, c.id), RuleAutomation.targetIds(rules, "${a.id},${c.id}"))
        assertEquals(setOf(a.id, c.id), RuleAutomation.targetIds(rules, " ${c.id} ,\n${a.id}, "))
    }

    @Test
    fun `unknown ids are skipped without affecting the others`() {
        assertEquals(setOf(a.id), RuleAutomation.targetIds(rules, "deleted,${a.id}"))
        assertEquals(emptySet<String>(), RuleAutomation.targetIds(rules, "deleted"))
    }

    @Test
    fun `missing or blank ids select nothing`() {
        assertEquals(emptySet<String>(), RuleAutomation.targetIds(rules, null))
        assertEquals(emptySet<String>(), RuleAutomation.targetIds(rules, " , "))
    }
}
