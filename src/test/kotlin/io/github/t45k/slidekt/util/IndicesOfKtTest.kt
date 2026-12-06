package io.github.t45k.slidekt.util

import kotlin.test.Test

class IndicesOfKtTest {
    @Test
    fun test() {
        assert("aaa".indicesOf("a") == listOf(0, 1, 2))
        assert("abcdeabcfffabc".indicesOf("abc") == listOf(0, 5, 11))
    }
}
