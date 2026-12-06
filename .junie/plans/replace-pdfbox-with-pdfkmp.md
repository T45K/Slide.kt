---
sessionId: session-261206-151322-3ea0
---

# Requirements

### 概要と目的
PDF出力の実装を、Apache PDFBoxの直接利用から **PdfKmp**(`io.github.conamobiledev:pdfkmp-jvm`)に置き換えます。

最初に提案された DaaniDev/pdf-kmp は使えません。Maven Centralに公開されているのはAndroid向けとiOS向けの成果物だけで、JVM向けがないためです。代わりに、ユーザーから提案のあった conamobiledev/PdfKmp を使います。こちらはJVM/Desktop向けの jar(`pdfkmp-jvm:1.3.1`)が公開されています。

### 対象範囲
#### 対象
- `PdfExport.kt` のPDF組み立て部分を、PdfKmpの `pdf { page { image(...) } }` DSLで書き直す。
- `gradle/libs.versions.toml` と `build.gradle.kts` の依存関係を入れ替える。
- テストが今と同じように動くよう、依存関係を整える。
- 必要に応じて README の記述を更新する。

#### 対象外
- スライドの描き方(`renderComposeScene` を使って `SlideContent` をPNGにする処理)の変更。
- テキストをベクターのまま出すPDF化(Compose UIをPdfKmpのノードに変換する仕組み)。
- `Cmd/Ctrl + P` のキー割り当てと、`presentationPdf` / `exportToPdf` のAPIの変更。

### ユーザーストーリー
- スライド作者として、今と同じAPIとショートカットのまま、PdfKmpで作られたPDFを書き出したい。

### 機能要件
- `PresentationSpec.exportToPdf(output: Path)` と `presentationPdf(...)` のシグネチャを変えない。
- 表紙(ある場合)とすべてのスライドが、それぞれ1ページになる。白紙のページが余分に入らない。
- ページサイズは今と同じで、幅は `1080 × アスペクト比`、高さは1080(単位は pt)。余白はゼロで、スライドの画像をページいっぱいに描く。
- 表紙もスライドもない場合は、今と同じく `check` で例外を投げる。
- アプリ本体のコードからは `org.apache.pdfbox` を直接 import しない。

# Technical Design

### 現在の実装
- `src/main/kotlin/io/github/t45k/slidekt/engine/PdfExport.kt`
  - `renderSlideToPng` で、各ページを `renderComposeScene` でPNGのバイト列にする。
  - PDFBoxの `PDDocument`、`PDPage`、`PDRectangle(width, height)`、`PDImageXObject`、`PDPageContentStream.drawImage` でページを組み立て、`output` に保存する。
- `PresentationEngine.kt` からは `exportPdfEvent { presentation.exportToPdf() }` の形で呼ばれる。
- `PdfExportTest.kt` は、PDFBoxの `Loader` と `PDFRenderer` を使って、ページ数、横向きかどうか、白紙でないかを確認している。
- 依存関係は `libs.pdfbox`(3.0.8)を `implementation` で入れている。

### 主な判断
- **使う成果物は `pdfkmp-jvm`。** このプロジェクトはKMPではない普通のJVMモジュール(`kotlin.jvm`)なので、READMEの案内どおり `-jvm` の成果物を直接指定する。
- **今の「画像を貼る」方式を残す。** `renderSlideToPng` はそのまま使い、PDFを組み立てる部分だけをPdfKmpに置き換える。見た目がまったく変わらないことを優先する。
- **PDFBoxはテスト用にだけ残す。** `pdfkmp-jvm` はPDFBox 3.0.8を推移依存として持つが、スコープが `runtime` なので、テストのコンパイル時には見えない。そのため `libs.pdfbox` を `testImplementation` に移し、PDFの検証に使う。

### 変更内容
`exportToPdf` の中で PDFを組み立てる部分を、次のように置き換えます。
```kotlin
import com.conamobile.pdfkmp.pdf
import com.conamobile.pdfkmp.geometry.PageSize
import com.conamobile.pdfkmp.geometry.Padding
import com.conamobile.pdfkmp.geometry.ContentScale
import com.conamobile.pdfkmp.unit.dp as pdfDp   // Composeの dp と名前がぶつかるので別名にする

val pageSize = PageSize.custom(width.toFloat().pdfDp, height.toFloat().pdfDp) // 1dp = 1pt
val document = pdf {
    defaultPagePadding = Padding.Zero
    pageIndices.forEach { index ->
        val png = renderSlideToPng(index, width, height)
        page(pageSize) {
            image(png, pageSize.width, pageSize.height,
                  contentScale = ContentScale.FillBounds, allowDownScale = false)
        }
    }
}
output.writeBytes(document.toByteArray())
```
- `Dp.dp` の正確なシグネチャ(`Int` / `Float` / `Number` のどれで受けるか)は、実装するときに `com.conamobile.pdfkmp.unit.Units.kt` に合わせる。
- `allowDownScale = false` にして、200DPI相当への縮小を止める。PNGは `LosslessFactory` によって劣化なしで埋め込まれる。

### 変更するファイル
- `gradle/libs.versions.toml`: `pdfkmp = "1.3.1"` と `pdfkmp = { module = "io.github.conamobiledev:pdfkmp-jvm", ... }` を追加する。`pdfbox` はテスト用に残す。
- `build.gradle.kts`: `implementation(libs.pdfkmp)` を追加し、`implementation(libs.pdfbox)` を `testImplementation(libs.pdfbox)` に変える。
- `src/main/kotlin/io/github/t45k/slidekt/engine/PdfExport.kt`: PDFBoxの import と処理を削除し、上のPdfKmp実装に置き換える。
- `src/test/kotlin/io/github/t45k/slidekt/engine/PdfExportTest.kt`: 今のテストをそのまま回帰テストとして使う。ページサイズが `1920×1080` pt であることの確認を足す。
- `README.md`: PDF出力の節の使い方は変わらない。必要ならPdfKmpを使っていることを一言足す。

### リスク
- **余分なページが入るおそれ。** ページと同じ高さの画像を置くと、PdfKmpのページ送り(既定は `MoveToNextPage`)が誤差でページをあふれたと判断し、白紙のページが入る可能性がある。ページ数を確認するテストでこれを検出する。もし起きたら、画像の高さをわずかに小さくする、または `box` でページサイズに固定する、といった対処をする。
- **名前の衝突。** PdfKmpとCompose UIの両方に `Dp` と `dp` があるので、import に別名を付けて区別する。
- **推移依存の追加。** `kotlinx-coroutines-core-jvm` と `kotlinx-io-core-jvm` が新しく入る。Composeが使う版と競合しないかをビルドで確認する。

# Testing

### 検証の方法
- `./gradlew test` で `PdfExportTest` がすべて通ることを確認する。
- `./gradlew build` でコンパイルと依存関係の解決が通ることを確認する。

### 主なシナリオ
- 表紙と2枚のスライドから、ちょうど3ページのPDFができる(`exportsCoverAndEverySlideAsItsOwnPage`)。
- 1ページ目が横向きで、サイズが `1920×1080` pt になる(確認を追加する)。
- 描いたページが白紙ではない(`rendersNonBlankPages`)。

### 端のケース
- 表紙がないときは、スライドの枚数だけページができる(`exportsPresentationWithoutCover`)。
- 画像をページいっぱいに置いたときに、白紙のページが余分に入らない(上のページ数の確認で検出する)。

### テストの変更
- `PdfExportTest.kt` に MediaBox のサイズを確認する処理を追加する。
- PDFBoxは `testImplementation` として残し、PDFの読み込みと描画による検証に使う。

# Delivery Steps

###   Step 1: 依存関係をPdfKmpに入れ替える
`pdfkmp-jvm:1.3.1` を本体の依存関係に入れ、PDFBoxはテストのときだけ使う状態にする。

- `gradle/libs.versions.toml` に、バージョン `pdfkmp = "1.3.1"` とライブラリ `io.github.conamobiledev:pdfkmp-jvm` を追加する。
- `build.gradle.kts` で次の2つを変える。
  - `implementation(libs.pdfkmp)` を追加する。
  - `implementation(libs.pdfbox)` を `testImplementation(libs.pdfbox)` に変える。
- 依存関係が解決でき、推移依存(coroutines、kotlinx-io)がComposeと競合しないことを確認する。

###   Step 2: PdfExport.kt をPdfKmpで書き直す
`exportToPdf` が PdfKmpの DSL でPDFを組み立てるようになり、公開APIは変わらない。

- `org.apache.pdfbox.*` の import と処理を削除する。
- `PageSize.custom(width, height)`、`defaultPagePadding = Padding.Zero`、`image(png, w, h, ContentScale.FillBounds, allowDownScale = false)` を使って、1ページに1枚ずつ組み立てる。
- `document.toByteArray()` で得たバイト列を `output.writeBytes(...)` で保存する。
- Composeの `dp` とぶつからないよう、PdfKmpの `dp` は別名を付けて import する。
- `renderSlideToPng`、`presentationPdf`、空のプレゼンテーションに対する `check` はそのまま残す。

###   Step 3: テストとREADMEを更新して確認する
PdfKmpで出力したPDFが、今までと同じページ構成とサイズになることをテストで確認できる。

- `PdfExportTest.kt` に、1ページ目の MediaBox が `1920×1080` pt であることの確認を追加する。
- `./gradlew test` を実行し、ページ数、白紙でないこと、表紙なしのケースがすべて通ることを確認する。
- 白紙のページが余分に入る場合は、画像の高さを調整するか `box` で囲んで直す。
- 必要に応じて、`README.md` のPDF出力の節に、PdfKmpを使っていることを書き足す。