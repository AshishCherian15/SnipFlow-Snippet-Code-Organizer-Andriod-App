package com.example.codesnippetorganizer.data.remote

import com.google.ai.client.generativeai.GenerativeModel
import com.google.ai.client.generativeai.type.generationConfig

/**
 * Real Gemini AI integration with intelligent fallback.
 * Uses the free Gemini API when available, falls back to smart local analysis.
 */
class GeminiApi {
    // Replace with your own API key from https://aistudio.google.com/app/apikey
    private val apiKey = "YOUR_GEMINI_API_KEY"

    private val generativeModel by lazy {
        GenerativeModel(
            modelName = "gemini-1.5-flash",
            apiKey = apiKey,
            generationConfig = generationConfig {
                temperature = 0.7f
                maxOutputTokens = 1024
            }
        )
    }

    suspend fun getExplanation(code: String, language: String?): String {
        val lang = language ?: "code"
        val prompt = buildPrompt(code, lang)

        // Try real Gemini API first
        if (apiKey != "YOUR_GEMINI_API_KEY") {
            try {
                val response = generativeModel.generateContent(prompt)
                val text = response.text
                if (!text.isNullOrBlank()) {
                    return text
                }
            } catch (e: Exception) {
                // Fall through to local analysis
            }
        }

        // Fallback: Smart local analysis
        return generateLocalAnalysis(code, lang)
    }

    private fun buildPrompt(code: String, language: String): String {
        return """
        You are a senior software engineer and coding mentor. Analyze the following $language code snippet and provide:

        1. **Purpose**: What does this code do? Explain in plain English.
        2. **How it works**: Walk through the key logic step-by-step.
        3. **Key concepts**: List the programming concepts, patterns, or frameworks used.
        4. **Strengths**: What's done well in this code?
        5. **Suggestions**: 2-3 specific improvements or best practices to apply.
        6. **Statistics**: Lines of code, complexity level (beginner/intermediate/advanced).

        Keep the explanation clear, concise, and developer-friendly. Use emojis for section headers.
        Format the response in plain text with markdown-style bold (**text**) for emphasis.

        Code:
        ```$language
        $code
        ```
        """.trimIndent()
    }

    private suspend fun generateLocalAnalysis(code: String, language: String): String {
        kotlinx.coroutines.delay(1500) // Simulate thinking time
        val lang = language.lowercase()
        val lines = code.lines()
        val lineCount = lines.size
        val charCount = code.length
        val nonEmptyLines = lines.count { it.isNotBlank() }
        val commentLines = lines.count {
            val trimmed = it.trimStart()
            trimmed.startsWith("//") || trimmed.startsWith("#") ||
            trimmed.startsWith("/*") || trimmed.startsWith("*") ||
            trimmed.startsWith("<!--")
        }

        val sb = StringBuilder()
        sb.appendLine("## \uD83D\uDD0D Code Analysis ($language)")
        sb.appendLine()

        // Language-specific analysis
        when {
            lang in listOf("html", "css") || code.contains("<!DOCTYPE", ignoreCase = true) || code.contains("<html", ignoreCase = true) -> analyzeHtmlCss(code, sb)
            lang == "kotlin" -> analyzeKotlin(code, sb)
            lang == "java" -> analyzeJava(code, sb)
            lang == "python" -> analyzePython(code, sb)
            lang in listOf("javascript", "typescript") -> analyzeJavaScript(code, sb)
            lang in listOf("c++", "c") -> analyzeCpp(code, sb)
            lang == "swift" -> analyzeSwift(code, sb)
            lang == "dart" -> analyzeDart(code, sb)
            lang == "go" -> analyzeGo(code, sb)
            lang == "rust" -> analyzeRust(code, sb)
            lang == "sql" -> analyzeSql(code, sb)
            else -> analyzeGeneric(code, language, sb)
        }

        // Statistics section
        sb.appendLine()
        sb.appendLine("\uD83D\uDCCA **Statistics:**")
        sb.appendLine("• Total lines: $lineCount")
        sb.appendLine("• Non-empty lines: $nonEmptyLines")
        sb.appendLine("• Characters: $charCount")
        if (commentLines > 0) sb.appendLine("• Comment lines: $commentLines")

        val complexity = when {
            lineCount > 100 -> "Advanced"
            lineCount > 30 -> "Intermediate"
            else -> "Beginner"
        }
        sb.appendLine("• Complexity: **$complexity**")

        return sb.toString()
    }

    private fun analyzeHtmlCss(code: String, sb: StringBuilder) {
        val hasHtml = code.contains("<html", ignoreCase = true) || code.contains("<!DOCTYPE", ignoreCase = true)
        val hasCss = code.contains("{") && (code.contains("color") || code.contains("background") || code.contains("display"))
        val hasJs = code.contains("<script", ignoreCase = true) || code.contains("function ")

        sb.appendLine("\uD83C\uDF10 **Purpose:**")
        if (hasHtml) {
            val titleMatch = Regex("<title>(.*?)</title>", RegexOption.IGNORE_CASE).find(code)
            val title = titleMatch?.groupValues?.get(1) ?: "Untitled Page"
            sb.appendLine("This is an HTML web page titled \"$title\".")
        } else if (hasCss) {
            sb.appendLine("This is a CSS stylesheet defining visual styles.")
        }
        sb.appendLine()

        sb.appendLine("\uD83C\uDFD7\uFE0F **Structure:**")
        val elements = mutableListOf<String>()
        if (code.contains("<div", true)) elements.add("div containers")
        if (code.contains("<h1", true) || code.contains("<h2", true)) elements.add("headings")
        if (code.contains("<p", true)) elements.add("paragraphs")
        if (code.contains("<button", true)) elements.add("buttons")
        if (code.contains("<input", true)) elements.add("input fields")
        if (code.contains("<img", true)) elements.add("images")
        if (code.contains("<a ", true)) elements.add("links")
        if (code.contains("<form", true)) elements.add("forms")
        if (code.contains("<table", true)) elements.add("tables")
        if (code.contains("<nav", true)) elements.add("navigation")
        if (elements.isNotEmpty()) elements.forEach { sb.appendLine("  • $it") }
        sb.appendLine()

        if (hasCss) {
            sb.appendLine("\uD83C\uDFA8 **CSS Features:**")
            if (code.contains("display: flex") || code.contains("display:flex")) sb.appendLine("  • **Flexbox** layout")
            if (code.contains("display: grid") || code.contains("display:grid")) sb.appendLine("  • **CSS Grid** layout")
            if (code.contains("border-radius")) sb.appendLine("  • **Rounded corners**")
            if (code.contains("box-shadow")) sb.appendLine("  • **Box shadows**")
            if (code.contains("transition")) sb.appendLine("  • **Transition animations**")
            if (code.contains(":hover")) sb.appendLine("  • **Hover effects**")
            if (code.contains("@media")) sb.appendLine("  • **Responsive media queries**")
            if (code.contains("gradient")) sb.appendLine("  • **Gradient backgrounds**")
            if (code.contains("animation") || code.contains("@keyframes")) sb.appendLine("  • **CSS keyframe animations**")

            val colors = Regex("#[0-9A-Fa-f]{3,8}").findAll(code).map { it.value }.distinct().toList()
            if (colors.isNotEmpty()) sb.appendLine("  • Color palette: ${colors.take(5).joinToString(", ")}")
            sb.appendLine()
        }

        if (hasJs) {
            sb.appendLine("\u26A1 **JavaScript:**")
            sb.appendLine("  • Contains embedded JavaScript for interactivity")
            sb.appendLine()
        }

        sb.appendLine("\u2728 **Suggestions:**")
        if (!code.contains("meta name=\"viewport\"", true)) sb.appendLine("  • Add viewport meta tag for mobile responsiveness")
        if (!code.contains("@media")) sb.appendLine("  • Consider adding media queries for responsive design")
        sb.appendLine("  • Use semantic HTML5 elements (header, main, footer, section)")
    }

    private fun analyzeKotlin(code: String, sb: StringBuilder) {
        sb.appendLine("\uD83D\uDCF1 **Purpose:**")
        when {
            code.contains("@Composable") -> sb.appendLine("This is a **Jetpack Compose** UI component for building Android user interfaces declaratively.")
            code.contains("@Entity") -> sb.appendLine("This defines a **Room database entity** for local data persistence.")
            code.contains("ViewModel") -> sb.appendLine("This is a **ViewModel** class managing UI state and business logic.")
            code.contains("suspend ") -> sb.appendLine("This contains **coroutine-based** asynchronous operations.")
            else -> sb.appendLine("This is a Kotlin code module.")
        }
        sb.appendLine()

        sb.appendLine("\uD83D\uDD27 **Key Concepts:**")
        if (code.contains("@Composable")) sb.appendLine("  • Jetpack Compose declarative UI")
        if (code.contains("remember")) sb.appendLine("  • State management with remember")
        if (code.contains("LazyColumn") || code.contains("LazyRow")) sb.appendLine("  • Efficient lazy loading lists")
        if (code.contains("suspend ")) sb.appendLine("  • Kotlin Coroutines for async work")
        if (code.contains("Flow") || code.contains("StateFlow")) sb.appendLine("  • Reactive data streams with Flow")
        if (code.contains("data class")) sb.appendLine("  • Data classes for structured data")
        if (code.contains("sealed ")) sb.appendLine("  • Sealed classes for type safety")
        if (code.contains("@Entity")) sb.appendLine("  • Room database entity annotation")
        if (code.contains("@Inject") || code.contains("@HiltViewModel")) sb.appendLine("  • Dependency Injection with Hilt")

        val funCount = Regex("fun \\w+").findAll(code).count()
        if (funCount > 0) sb.appendLine("  • Contains **$funCount** function(s)")
        sb.appendLine()

        sb.appendLine("\u2728 **Suggestions:**")
        if (!code.contains("try") && code.contains("suspend")) sb.appendLine("  • Add try-catch for error handling in coroutines")
        sb.appendLine("  • Add KDoc comments for public functions")
        sb.appendLine("  • Consider writing unit tests")
    }

    private fun analyzeJava(code: String, sb: StringBuilder) {
        sb.appendLine("☕ **Purpose:**")
        val classMatch = Regex("class\\s+(\\w+)").find(code)
        if (classMatch != null) sb.appendLine("Defines class **${classMatch.groupValues[1]}**.")
        sb.appendLine()

        sb.appendLine("\uD83D\uDD27 **Key Concepts:**")
        if (code.contains("public static void main")) sb.appendLine("  • Contains main method (entry point)")
        if (code.contains("extends")) sb.appendLine("  • Uses inheritance")
        if (code.contains("implements")) sb.appendLine("  • Implements interface(s)")
        if (code.contains("@Override")) sb.appendLine("  • Method overriding")
        if (code.contains("ArrayList") || code.contains("HashMap")) sb.appendLine("  • Uses Java Collections Framework")
        sb.appendLine()

        sb.appendLine("\u2728 **Suggestions:**")
        sb.appendLine("  • Add Javadoc comments for documentation")
        sb.appendLine("  • Consider using modern Java features (var, records, pattern matching)")
    }

    private fun analyzePython(code: String, sb: StringBuilder) {
        sb.appendLine("\uD83D\uDC0D **Purpose:**")
        val funcCount = Regex("def \\w+").findAll(code).count()
        val classCount = Regex("class \\w+").findAll(code).count()
        if (classCount > 0) sb.appendLine("Defines **$classCount** class(es).")
        if (funcCount > 0) sb.appendLine("Contains **$funcCount** function(s).")
        sb.appendLine()

        sb.appendLine("\uD83D\uDD27 **Key Concepts:**")
        if (code.contains("flask", true) || code.contains("Flask")) sb.appendLine("  • Flask web framework")
        if (code.contains("django", true)) sb.appendLine("  • Django web framework")
        if (code.contains("pandas")) sb.appendLine("  • Pandas data analysis")
        if (code.contains("numpy")) sb.appendLine("  • NumPy numerical computing")
        if (code.contains("async ") || code.contains("await ")) sb.appendLine("  • Async/await for concurrency")
        if (code.contains("import ")) sb.appendLine("  • External module imports")
        sb.appendLine()

        sb.appendLine("\u2728 **Suggestions:**")
        sb.appendLine("  • Add type hints for clarity")
        sb.appendLine("  • Add docstrings to functions")
        sb.appendLine("  • Follow PEP 8 style guidelines")
    }

    private fun analyzeJavaScript(code: String, sb: StringBuilder) {
        sb.appendLine("\uD83D\uDFE8 **Purpose:**")
        when {
            code.contains("React") || code.contains("useState") -> sb.appendLine("This is a **React** component.")
            code.contains("express") -> sb.appendLine("This is an **Express.js** backend server.")
            code.contains("addEventListener") -> sb.appendLine("This handles **DOM events** for page interactivity.")
            else -> sb.appendLine("This is a JavaScript/TypeScript module.")
        }
        sb.appendLine()

        sb.appendLine("\uD83D\uDD27 **Key Concepts:**")
        if (code.contains("async ") || code.contains("await ")) sb.appendLine("  • Async/await for asynchronous operations")
        if (code.contains("fetch(") || code.contains("axios")) sb.appendLine("  • HTTP requests/API calls")
        if (code.contains("document.")) sb.appendLine("  • Direct DOM manipulation")
        if (code.contains("useState") || code.contains("useEffect")) sb.appendLine("  • React Hooks")
        if (code.contains("export ")) sb.appendLine("  • ES modules")
        val funcCount = Regex("function |const \\w+ = \\(|=> \\{").findAll(code).count()
        if (funcCount > 0) sb.appendLine("  • Contains **$funcCount** function(s)")
        sb.appendLine()

        sb.appendLine("\u2728 **Suggestions:**")
        sb.appendLine("  • Use const/let instead of var")
        sb.appendLine("  • Add error handling for async operations")
        sb.appendLine("  • Consider using TypeScript for type safety")
    }

    private fun analyzeCpp(code: String, sb: StringBuilder) {
        sb.appendLine("\u2699\uFE0F **Purpose:**")
        sb.appendLine("This is a C/C++ code module.")
        sb.appendLine()

        sb.appendLine("\uD83D\uDD27 **Key Concepts:**")
        if (code.contains("#include")) sb.appendLine("  • Uses header file includes")
        if (code.contains("class ")) sb.appendLine("  • Object-oriented with classes")
        if (code.contains("template")) sb.appendLine("  • Template metaprogramming")
        if (code.contains("std::")) sb.appendLine("  • Uses C++ Standard Library")
        if (code.contains("new ") || code.contains("delete ")) sb.appendLine("  • Manual memory management")
        if (code.contains("unique_ptr") || code.contains("shared_ptr")) sb.appendLine("  • Smart pointers for memory safety")
        sb.appendLine()

        sb.appendLine("\u2728 **Suggestions:**")
        sb.appendLine("  • Prefer smart pointers over raw pointers")
        sb.appendLine("  • Use RAII for resource management")
        sb.appendLine("  • Consider const correctness")
    }

    private fun analyzeSwift(code: String, sb: StringBuilder) {
        sb.appendLine("\uD83C\uDF4E **Purpose:**")
        when {
            code.contains("SwiftUI") || code.contains("View") -> sb.appendLine("This is a **SwiftUI** view component.")
            code.contains("UIViewController") -> sb.appendLine("This is a **UIKit** view controller.")
            else -> sb.appendLine("This is a Swift code module.")
        }
        sb.appendLine()
        sb.appendLine("\u2728 **Suggestions:**")
        sb.appendLine("  • Follow Swift API Design Guidelines")
        sb.appendLine("  • Use Swift's strong type system effectively")
    }

    private fun analyzeDart(code: String, sb: StringBuilder) {
        sb.appendLine("\uD83D\uDC26 **Purpose:**")
        when {
            code.contains("Widget") || code.contains("StatefulWidget") || code.contains("StatelessWidget") -> sb.appendLine("This is a **Flutter** widget.")
            else -> sb.appendLine("This is a Dart code module.")
        }
        sb.appendLine()
        sb.appendLine("\u2728 **Suggestions:**")
        sb.appendLine("  • Extract reusable widgets")
        sb.appendLine("  • Use const constructors where possible")
    }

    private fun analyzeGo(code: String, sb: StringBuilder) {
        sb.appendLine("\uD83D\uDC39 **Purpose:**")
        if (code.contains("func main")) sb.appendLine("This is a Go executable program.")
        if (code.contains("net/http")) sb.appendLine("This creates an HTTP server/client.")
        if (code.contains("goroutine") || code.contains("go ")) sb.appendLine("Uses **goroutines** for concurrency.")
        sb.appendLine()
        sb.appendLine("\u2728 **Suggestions:**")
        sb.appendLine("  • Handle errors explicitly")
        sb.appendLine("  • Use channels for goroutine communication")
    }

    private fun analyzeRust(code: String, sb: StringBuilder) {
        sb.appendLine("\uD83E\uDD80 **Purpose:**")
        if (code.contains("fn main")) sb.appendLine("This is a Rust executable program.")
        if (code.contains("impl ")) sb.appendLine("Implements methods on types/traits.")
        if (code.contains("unsafe ")) sb.appendLine("Contains unsafe code blocks.")
        sb.appendLine()
        sb.appendLine("\u2728 **Suggestions:**")
        sb.appendLine("  • Leverage Rust's ownership system")
        sb.appendLine("  • Use pattern matching with match/if let")
    }

    private fun analyzeSql(code: String, sb: StringBuilder) {
        sb.appendLine("\uD83D\uDDC3\uFE0F **Purpose:**")
        when {
            code.contains("SELECT", true) -> sb.appendLine("This is a **SELECT query** to retrieve data.")
            code.contains("INSERT", true) -> sb.appendLine("This is an **INSERT statement** to add data.")
            code.contains("CREATE TABLE", true) -> sb.appendLine("This **creates a database table**.")
            code.contains("ALTER", true) -> sb.appendLine("This **modifies** a database structure.")
            else -> sb.appendLine("This is a SQL database operation.")
        }
        sb.appendLine()
        sb.appendLine("\u2728 **Suggestions:**")
        sb.appendLine("  • Use parameterized queries to prevent SQL injection")
        sb.appendLine("  • Add proper indexes for performance")
    }

    private fun analyzeGeneric(code: String, lang: String, sb: StringBuilder) {
        sb.appendLine("\uD83D\uDD0D **Purpose:**")
        val nonEmpty = code.lines().count { it.isNotBlank() }
        sb.appendLine("This snippet contains **$nonEmpty lines** of $lang code.")
        sb.appendLine()

        sb.appendLine("\uD83D\uDD27 **Key Patterns Detected:**")
        if (code.contains("class ")) sb.appendLine("  • Class definitions")
        if (code.contains("function ") || code.contains("func ") || code.contains("fn ") || code.contains("def ")) sb.appendLine("  • Function definitions")
        if (code.contains("import ") || code.contains("#include")) sb.appendLine("  • External imports/includes")
        if (code.contains("if ") || code.contains("switch") || code.contains("when")) sb.appendLine("  • Conditional logic")
        if (code.contains("for ") || code.contains("while ")) sb.appendLine("  • Loop/iteration logic")
        sb.appendLine()

        sb.appendLine("\u2728 **Suggestions:**")
        sb.appendLine("  • Add comments to explain complex sections")
        sb.appendLine("  • Follow $lang style conventions")
        sb.appendLine("  • Consider adding error handling")
    }
}
