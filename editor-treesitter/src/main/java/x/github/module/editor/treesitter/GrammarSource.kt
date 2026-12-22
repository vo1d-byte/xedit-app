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

package x.github.module.editor.treesitter

import android.util.Log

import java.io.File

/**
 * Where [TreeSitterEngine] finds its grammar libraries, queries, file types and themes.
 * The library downloads nothing: the app puts the files where it likes and says where.
 *
 * The members may be asked from a background thread.
 */
interface GrammarSource {

    /** `filetypes.json`: which grammar is used for which file name or extension. */
    val fileTypesFile: File

    /** The grammar libraries (`.so`) of this device's ABI, searched with its subfolders. */
    val languagesDir: File

    /** The queries, one folder per grammar: `<grammar>/highlights.scm`, ... */
    val queriesDir: File

    /** The highlight theme [name]; null if there is none. */
    fun themeFile(name: String): File?

    /** Loads a grammar library into the process; false (logged) if it cannot be loaded. */
    fun loadLibrary(library: File): Boolean = try {
        System.load(library.absolutePath)
        true
    } catch (e: UnsatisfiedLinkError) {
        Log.e("GrammarSource", "cannot load ${library.path}", e)
        false
    }
}

/**
 * Resources under one folder:
 *
 * ```
 * <root>/config/filetypes.json
 * <root>/themes/<name>.json
 * <root>/<arch>/lib<grammar>.so
 * <root>/queries/<grammar>/highlights.scm
 * ```
 *
 * @param arch the folder of the grammar libraries of this device, such as `aarch64`
 */
class DirectoryGrammarSource(private val root: File, arch: String) : GrammarSource {

    override val fileTypesFile = File(root, "config/filetypes.json")

    override val languagesDir = File(root, arch)

    override val queriesDir = File(root, "queries")

    override fun themeFile(name: String): File? =
        File(root, "themes/$name.json").takeIf { it.isFile }
}
