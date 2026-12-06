package io.github.t45k.slidekt.engine.component

import androidx.compose.ui.graphics.Color
import io.github.t45k.slidekt.engine.component.DecoratedText.BoldText
import io.github.t45k.slidekt.engine.component.DecoratedText.ColorText
import io.github.t45k.slidekt.engine.component.DecoratedText.CompoundText
import io.github.t45k.slidekt.engine.component.DecoratedText.LinkText
import io.github.t45k.slidekt.engine.component.DecoratedText.SimpleText
import io.github.t45k.slidekt.engine.component.DecorationTag.BoldBeginTag
import io.github.t45k.slidekt.engine.component.DecorationTag.BoldEndTag
import kotlin.test.Test
import kotlin.test.assertEquals

class DecoratedTextTest {
    @Test
    fun testParseDecoration() {
        assertEquals(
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
                        CompoundText(
                            BoldText(SimpleText("f")),
                            BoldText(
                                LinkText(
                                    ColorText(SimpleText("link"), Color.Blue),
                                    "https://github.com/t45k",
                                ),
                            ),
                        ),
                    ),
                ),
            ),
            parseDecoration("""a<b>bc<b>d</b></b>e<b>f</b><b><a href="https://github.com/t45k"><color 0000ff>link</color></a></b>"""),
        )

        assertEquals(
            CompoundText(
                SimpleText("This is "),
                CompoundText(
                    BoldText(SimpleText("bold")),
                    SimpleText(". you know say?"),
                ),
            ),
            parseDecoration("This is <b>bold</b>. you know say?"),
        )
    }

    @Test
    fun testFindMatchingEndTag() {
        assertEquals(3, findMatchingEndTagIndex("<b></b>", BoldBeginTag, BoldEndTag))
        assertEquals(6, findMatchingEndTagIndex("<b>abc</b>", BoldBeginTag, BoldEndTag))
        assertEquals(3, findMatchingEndTagIndex("<b></b><b></b><b></b>", BoldBeginTag, BoldEndTag))
        assertEquals(13, findMatchingEndTagIndex("<b>a<b>b</b>c</b>", BoldBeginTag, BoldEndTag))

        assertEquals(30, findMatchingEndTagIndex("<color 000000>a<color 0000ff>b</color>c</color>", DecorationTag.ColorBeginTag(io.github.t45k.slidekt.api.Color.BLACK), DecorationTag.ColorEndTag))
    }
}
