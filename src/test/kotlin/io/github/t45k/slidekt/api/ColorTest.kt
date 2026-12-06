package io.github.t45k.slidekt.api

import kotlin.test.Test

class ColorTest {
    @Test
    fun testToString() {
        assert(Color.RED.toString() == "ff0000")
    }
}
