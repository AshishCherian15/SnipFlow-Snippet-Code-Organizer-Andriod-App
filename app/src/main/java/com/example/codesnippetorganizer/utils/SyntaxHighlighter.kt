package com.example.codesnippetorganizer.utils

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight

object SyntaxHighlighter {
    private val keywords = setOf(
        "abstract", "as", "break", "by", "catch", "class", "companion", "const",
        "constructor", "continue", "crossinline", "data", "do", "else", "enum",
        "external", "false", "final", "finally", "for", "fun", "get", "if", "in",
        "infix", "init", "inline", "inner", "interface", "internal", "is", "lateinit",
        "noinline", "null", "object", "open", "operator", "out", "override", "package",
        "private", "protected", "public", "reified", "return", "sealed", "set", "super",
        "suspend", "tailrec", "this", "throw", "true", "try", "typealias", "typeof",
        "val", "var", "vararg", "when", "where", "while", "import",
        // Java/JS/Python common keywords
        "def", "from", "print", "let", "const", "function",
        "void", "int", "new", "static",
        "extends", "implements"
    )

    private val KeywordColor   = Color(0xFFCC7832)
    private val StringColor    = Color(0xFF6A8759)
    private val NumberColor    = Color(0xFF6897BB)
    private val CommentColor   = Color(0xFF808080)
    private val AnnotationColor = Color(0xFFBBB529)
    private val TypeColor      = Color(0xFF4EC9B0)
    private val HtmlTagColor   = Color(0xFF569CD6)   // blue for HTML tags
    private val HtmlAttrColor  = Color(0xFF9CDCFE)   // light blue for attributes
    private val CssPropertyColor = Color(0xFF9CDCFE) // CSS property names

    fun format(code: String): AnnotatedString {
        return buildAnnotatedString {
            append(code)

            val isHtml = code.contains("<html", ignoreCase = true) ||
                         code.contains("<!DOCTYPE", ignoreCase = true) ||
                         code.contains("<div", ignoreCase = true) ||
                         code.contains("<style", ignoreCase = true)

            val isCss = code.contains("{") && (code.contains("color:") || code.contains("background") ||
                        code.contains("display:") || code.contains("margin:") || code.contains("padding:"))

            if (isHtml || isCss) {
                // HTML/CSS highlighting

                // HTML tags: <tagname> and </tagname> and self-closing
                val htmlTagPattern = Regex("</?[a-zA-Z][a-zA-Z0-9]*")
                htmlTagPattern.findAll(code).forEach { r ->
                    addStyle(SpanStyle(color = HtmlTagColor, fontWeight = FontWeight.Bold), r.range.first, r.range.last + 1)
                }

                // Closing >
                val closingBracket = Regex(">")
                closingBracket.findAll(code).forEach { r ->
                    addStyle(SpanStyle(color = HtmlTagColor), r.range.first, r.range.last + 1)
                }

                // HTML attributes (word="..." or word='...')
                val attrPattern = Regex("\\b[a-zA-Z-]+(?==)")
                attrPattern.findAll(code).forEach { r ->
                    addStyle(SpanStyle(color = HtmlAttrColor), r.range.first, r.range.last + 1)
                }

                // CSS property names (word-word:)
                val cssPropPattern = Regex("[a-zA-Z-]+(?=\\s*:)")
                cssPropPattern.findAll(code).forEach { r ->
                    addStyle(SpanStyle(color = CssPropertyColor), r.range.first, r.range.last + 1)
                }

                // String literals in HTML attributes
                val strPattern = Regex(""""[^"]*"|'[^']*'""")
                strPattern.findAll(code).forEach { r ->
                    addStyle(SpanStyle(color = StringColor), r.range.first, r.range.last + 1)
                }

                // CSS color values (#hex)
                val cssColorPattern = Regex("#[0-9A-Fa-f]{3,8}")
                cssColorPattern.findAll(code).forEach { r ->
                    addStyle(SpanStyle(color = NumberColor), r.range.first, r.range.last + 1)
                }

                // Numbers
                val numPattern = Regex("\\b\\d+(\\.\\d+)?(px|em|rem|vh|vw|%|s|ms|dp|sp)?\\b")
                numPattern.findAll(code).forEach { r ->
                    addStyle(SpanStyle(color = NumberColor), r.range.first, r.range.last + 1)
                }

                // HTML comments <!-- -->
                val htmlComment = Regex("<!--.*?-->", RegexOption.DOT_MATCHES_ALL)
                htmlComment.findAll(code).forEach { r ->
                    addStyle(SpanStyle(color = CommentColor, fontStyle = FontStyle.Italic), r.range.first, r.range.last + 1)
                }

                // CSS comments /* */
                val cssComment = Regex("/\\*.*?\\*/", RegexOption.DOT_MATCHES_ALL)
                cssComment.findAll(code).forEach { r ->
                    addStyle(SpanStyle(color = CommentColor, fontStyle = FontStyle.Italic), r.range.first, r.range.last + 1)
                }

            } else {
                // Standard code highlighting (Kotlin, Java, Python, JS, etc.)

                // Keywords
                val kwPattern = Regex("\\b(${keywords.joinToString("|")})\\b")
                kwPattern.findAll(code).forEach { r ->
                    addStyle(SpanStyle(color = KeywordColor, fontWeight = FontWeight.Bold), r.range.first, r.range.last + 1)
                }

                // Type names (capitalized words)
                val typePattern = Regex("\\b[A-Z][a-zA-Z0-9]+\\b")
                typePattern.findAll(code).forEach { r ->
                    addStyle(SpanStyle(color = TypeColor), r.range.first, r.range.last + 1)
                }

                // String literals
                val strPattern = Regex(""""(?:[^"\\]|\\.)*"|'(?:[^'\\]|\\.)*'""")
                strPattern.findAll(code).forEach { r ->
                    addStyle(SpanStyle(color = StringColor), r.range.first, r.range.last + 1)
                }

                // Numbers
                val numPattern = Regex("\\b\\d+(\\.\\d+)?[fFLld]?\\b")
                numPattern.findAll(code).forEach { r ->
                    addStyle(SpanStyle(color = NumberColor), r.range.first, r.range.last + 1)
                }

                // Annotations
                val annotPattern = Regex("@\\w+")
                annotPattern.findAll(code).forEach { r ->
                    addStyle(SpanStyle(color = AnnotationColor), r.range.first, r.range.last + 1)
                }

                // Single-line comments // (but NOT URLs like http://)
                val singleLineComment = Regex("(?<!:)//[^\\n]*")
                singleLineComment.findAll(code).forEach { r ->
                    addStyle(SpanStyle(color = CommentColor, fontStyle = FontStyle.Italic), r.range.first, r.range.last + 1)
                }

                // Multi-line comments /* */
                val multiLineComment = Regex("/\\*.*?\\*/", RegexOption.DOT_MATCHES_ALL)
                multiLineComment.findAll(code).forEach { r ->
                    addStyle(SpanStyle(color = CommentColor, fontStyle = FontStyle.Italic), r.range.first, r.range.last + 1)
                }

                // Python comments # (only at start of line, not CSS hex colors)
                val pythonComment = Regex("^\\s*#[^\\n]*", RegexOption.MULTILINE)
                pythonComment.findAll(code).forEach { r ->
                    addStyle(SpanStyle(color = CommentColor, fontStyle = FontStyle.Italic), r.range.first, r.range.last + 1)
                }
            }
        }
    }
}
