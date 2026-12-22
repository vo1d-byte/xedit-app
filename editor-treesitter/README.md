# editor-treesitter

Tree-sitter for [`EditorView`](../editor/README.md): syntax highlighting (with injected
languages), bracket matching, indent guides and code folding, all from one syntax tree
(package `x.github.module.editor.treesitter`). It was part of the app before; now any app
can use it.

## Dependency

As a module of your build: copy `piecetable`, `editor`, `treesitter` and `editor-treesitter`
(and their entries in the version catalog), then:

```kotlin
implementation(project(":editor-treesitter"))   // brings the other three
```

As a published library (`./gradlew publishReleasePublicationToDistRepository` writes a Maven
repository to `build/repo`):

```kotlin
repositories { maven { url = uri("path/to/build/repo") } }
dependencies { implementation("x.github.module:editor-treesitter:0.1.0-SNAPSHOT") }
```

The group and the version are `libraryGroup` and `libraryVersion` in `gradle.properties`.

## Grammars

The library downloads nothing and ships no grammar. It reads these files from where you say:

```
<root>/config/filetypes.json          which grammar for which file name
<root>/themes/<name>.json             highlight themes
<root>/<arch>/lib<grammar>.so         grammars built for the device (aarch64, ...)
<root>/queries/<grammar>/highlights.scm   (folds.scm, indents.scm, injections.scm: optional)
```

The packages the app downloads are listed in
[`treesitter.jsonc`](../app/src/main/assets/treesitter.jsonc). Unpack `tree-sitter-configs.zip`
into `<root>`, `tree-sitter-languages-<arch>.zip` into `<root>/<arch>` and
`tree-sitter-queries.zip` into `<root>/queries`. They have their own licenses (the queries of
nvim-treesitter are Apache-2.0); check them before you ship the files. Grammar libraries are
native code: get them from a source you trust, or build your own, and verify what you download.

For another layout, implement `GrammarSource`.

## Use

```kotlin
class CodeActivity : Activity() {

    private lateinit var editor: EditorView
    private lateinit var engine: TreeSitterEngine
    private lateinit var highlighter: TreeSitterHighlighter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        editor = EditorView(this)
        setContentView(editor)
        editor.setText("int main() {\n    return 0;\n}\n")

        val root = File(filesDir, "treesitter")
        engine = TreeSitterEngine(DirectoryGrammarSource(root, arch = "aarch64"))
        highlighter = TreeSitterHighlighter({ engine }, { editor.getTextBuffer() })
        highlighter.attachTo(editor)

        // Loads files and parses: off the main thread. Do not let the text be edited
        // or the engine be released until it has returned.
        editor.setEditable(false)
        thread {
            engine.loadResources("astrodark")            // a file of <root>/themes
            engine.prepare("main.c", editor.getTextBuffer())
            runOnUiThread {
                editor.setEditable(true)
                highlighter.refresh()
            }
        }
    }

    override fun onDestroy() {
        highlighter.detachFrom(editor)
        engine.release()                                  // native memory
        super.onDestroy()
    }
}
```

The `Activity` above is deliberately minimal. In a real app, run the loading in a coroutine
tied to the lifecycle, so that it cannot finish after `release()`.

- One `TreeSitterEngine` per document; `release()` it before preparing another.
- `engine.loadHighlightStyle(name)` changes the theme (off the main thread), then
  `highlighter.refresh()`.
- The colors of the editor itself (background, cursor, ...) are in the theme's `editor` block:
  `EditorColorScheme.applyTo(...)`.
