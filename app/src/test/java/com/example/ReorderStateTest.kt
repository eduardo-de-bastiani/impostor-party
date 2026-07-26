package com.example

import org.junit.Test
import sh.calvin.reorderable.ReorderableLazyListState

class ReorderStateTest {
    @Test
    fun testMethods() {
        val methods = ReorderableLazyListState::class.java.methods.map { it.name }
        println("METHODS: " + methods.joinToString(", "))
    }
}
