/*
 * Copyright © 2026 Github Lzhiyong
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package x.editor.app.treesitter

import android.content.Context

import java.io.File

import x.editor.app.highlight.HighlightThemeFiles
import x.github.module.editor.treesitter.GrammarSource

/**
 * The resources of this app for the tree-sitter engine: the downloaded packages
 * ([TreeSitterResources]) and the imported themes ([HighlightThemeFiles]).
 */
class AppGrammarSource(context: Context) : GrammarSource {

    private val context = context.applicationContext ?: context

    override val fileTypesFile: File
        get() = TreeSitterResources.fileTypesFile(context)

    override val languagesDir: File
        get() = TreeSitterResources.languagesDir(context)

    override val queriesDir: File
        get() = TreeSitterResources.queriesDir(context)

    override fun themeFile(name: String): File? = HighlightThemeFiles.fileOf(context, name)

    // through TreeSitterResources: it remembers that a library was loaded
    override fun loadLibrary(library: File): Boolean = TreeSitterResources.loadLibrary(library)
}
