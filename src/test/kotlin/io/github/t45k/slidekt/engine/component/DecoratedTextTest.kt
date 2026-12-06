package io.github.t45k.slidekt.engine.component

import io.github.t45k.slidekt.engine.component.DecoratedText.BoldText
import io.github.t45k.slidekt.engine.component.DecoratedText.CompoundText
import io.github.t45k.slidekt.engine.component.DecoratedText.SimpleText
import io.github.t45k.slidekt.engine.component.DecorationTag.BoldBeginTag
import io.github.t45k.slidekt.engine.component.DecorationTag.BoldEndTag
import kotlin.test.Test

class DecoratedTextTest {
    @Test
    fun testParseDecoration() {
        assert(
            parseDecoration("a<bold>bc<bold>d</bold></bold>e<bold>f</bold>") ==
                CompoundText(
                    SimpleText("a"),
                    CompoundText(
                        BoldText(
                            CompoundText(
                                SimpleText("bc"),
                                BoldText(SimpleText("d")),
                            ),
                        ),
                        CompoundText(
                            SimpleText("e"),
                            BoldText(
                                SimpleText("f"),
                            ),
                        ),
                    ),
                ),
        )

        assert(
            parseDecoration("This is <bold>bold</bold>. you know say?") ==
                CompoundText(
                    SimpleText("This is "),
                    CompoundText(
                        BoldText(SimpleText("bold")),
                        SimpleText(". you know say?"),
                    ),
                ),
        )
    }

    @Test
    fun testFindMatchingEndTag() {
        assert(findMatchingEndTagIndex("<bold></bold>", BoldBeginTag, BoldEndTag) == 6)
        assert(findMatchingEndTagIndex("<bold>abc</bold>", BoldBeginTag, BoldEndTag) == 9)
        assert(
            findMatchingEndTagIndex(
                "<bold></bold><bold></bold><bold></bold>",
                BoldBeginTag,
                BoldEndTag,
            ) == 6,
        )
        assert(
            findMatchingEndTagIndex(
                "<bold>a<bold>b</bold>c</bold>",
                BoldBeginTag,
                BoldEndTag,
            ) == 22,
        )
    }
}
