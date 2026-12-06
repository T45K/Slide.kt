import io.github.t45k.slidekt.api.Color
import io.github.t45k.slidekt.api.Horizontal
import io.github.t45k.slidekt.api.PresentationOption
import io.github.t45k.slidekt.engine.presentation
import kotlin.io.path.Path
import java.time.LocalDate

fun main() = presentation({ PresentationOption(darkMode = true) }) {
    cover("Slide.ktのご紹介", "Tasuku Nakagawa") {
        date(LocalDate.of(2024, 1, 1))
    }

    slide {
        title("Hello World")
        textBox {
            sentence("Let's start") {
                sentence("This is nest") {
                    sentence("nest one more")
                }
            }
        }
        caption("まずはこのスライドから始めます。ネスト構造で文を入れ子にできることを紹介しましょう。")
    }

    slide {
        title("Second")
        textBox(horizontalPosition = Horizontal.LEFT) {
            sentence("こんにちは") {
                sentence("こんばんは")
                sentence("おはよう")
            }
            sentence("さようなら") {
                sentence("また今度")
            }
        }
        caption("挨拶のバリエーションを左寄せで表示しています。ここでキャプションが手元に出ることを確認できます。")
    }

    slide {
        title("Third")
        textBox {
            sentence("1234")
            sentence("5678")
        }
    }

    slide {
        title("Me")
        image(Path("me.png"))
    }

    slide {
        title("Decoration")
        textBox {
            sentence("This is ${bold("bold")}. you know say?")
            sentence("This is ${color("color", Color.RED)}. beautiful ${color("color", Color.RED)}")
            sentence("${bold(color("Both bold and color", Color.BLUE))} can be applied")
            sentence(color("${bold("Bold")} and not bold", Color.YELLOW))
            sentence("${bold(link(color("My GitHub account link", Color.BLUE), "https://github.com/t45k"))} is here")
        }
    }

    slide {
        title("Syntax Highlighting")
        code(
            """
                class Hoge {
                  fun hoge() = println("Hello world")
                }
            """.trimIndent(),
        )
    }
}
