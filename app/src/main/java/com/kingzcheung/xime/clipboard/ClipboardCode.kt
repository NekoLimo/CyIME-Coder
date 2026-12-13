package com.kingzcheung.xime.clipboard

/**
 * 「代码」分类的判定（用户 12-13）：复制来的文本像代码，就自动出现在剪贴板的「代码」页。
 *
 * 有意保守：聊天、链接、电话、地址不该被认成代码。只认有明确代码结构的文本——声明、SQL、
 * JSON、HTML、命令行、成排的分号/花括号、围栏代码块；光有箭头、括号或英文单词不算。
 * 判定失败时按普通文本处理，不影响历史清理和备份。
 */

private val urlOnlyPattern = Regex("""^\s*(?:https?://|www\.)\S+\s*$""", RegexOption.IGNORE_CASE)
private val fencePattern = Regex("""(?:^|\n)\s*(?:```|~~~)""")

/** 行首的声明：fun/def/class/val/const、import、package、#include、PHP 开头、注解等。 */
private val declarationPattern = Regex(
    "(?m)^\\s*(?:" +
        "(?:fun|def|class|interface|struct|enum|impl|fn|func|function|trait|object|record)\\s+[A-Za-z_]\\w*\\s*[({:<]" +
        "|(?:const|let|var|val)\\s+[A-Za-z_$][\\w$]*\\s*[:=]" +
        "|(?:public|private|protected|internal|static|final|abstract)\\b[^\\n]*[({;]\\s*$" +
        "|import\\s+(?:static\\s+)?[A-Za-z_][\\w.]*(?:\\.[\\w*]+)*\\s*;?\\s*$" +
        "|from\\s+[\\w.]+\\s+import\\s+" +
        "|package\\s+[\\w.]+\\s*;?\\s*$" +
        "|(?:using\\s+namespace|namespace)\\s+[\\w.:]+" +
        "|#(?:include|define|pragma|!)[^\\n]*" +
        "|<\\?php" +
        "|@(?:Override|Test|Composable|JvmStatic|Serializable)\\b" +
        ")"
)

private val sqlPattern = Regex(
    """(?im)^\s*(?:SELECT\s+.+\s+FROM|INSERT\s+INTO|UPDATE\s+\w+\s+SET|DELETE\s+FROM|CREATE\s+(?:TABLE|INDEX|VIEW|DATABASE)|ALTER\s+TABLE|DROP\s+TABLE)\b"""
)
private val jsonPattern = Regex("""^\s*[\[{][\s\S]*"[^"\n]+"\s*:""")
private val htmlTagPattern = Regex("""</?[A-Za-z][\w:-]*(?:\s[^<>]*)?/?>""")
private val shellPattern = Regex(
    """(?m)^\s*(?:(?:\$|>)\s+\S|(?:sudo\s+)?(?:git|npm|pnpm|yarn|pip3?|docker|kubectl|adb|curl|wget|ssh|scp|tar|chmod|gradlew|\./gradlew)\s+\S)"""
)
private val callWithSemicolonPattern = Regex("""\w+\([^()\n]*\)\s*;""")
private val controlPattern = Regex("""(?m)^\s*(?:if|for|while|switch|try|catch|return|throw|await|yield|elif|else\s+if)\b[^\n]*(?:[({]|;\s*$)""")
private val knownCallPattern = Regex("""(?:console\.log|println|printf|System\.out\.print|fmt\.Print)\s*\(|print\(""")
private val cssRulePattern = Regex("""(?m)^\s*(?:[.#][\w-]+|[a-z][\w-]*)\s*\{[^}\n]*:[^}\n]*;""")
private val commentLinePattern = Regex("""(?m)^\s*(?://|/\*|\*)""")
private val arrowPattern = Regex("""=>|->|::""")

internal fun looksLikeCode(text: String): Boolean {
    val t = text.trim()
    if (t.length < 4) return false
    if (t.none { it in 'a'..'z' || it in 'A'..'Z' }) return false
    if (urlOnlyPattern.matches(t)) return false

    var score = 0
    val lines = t.lines().filter { it.isNotBlank() }

    if (fencePattern.containsMatchIn(t)) score += 5
    if (declarationPattern.containsMatchIn(t)) score += 3
    if (sqlPattern.containsMatchIn(t)) score += 4
    if (jsonPattern.containsMatchIn(t)) score += 3
    if (htmlTagPattern.findAll(t).take(2).count() >= 2) score += 3
    if (shellPattern.containsMatchIn(t)) score += 3

    val semicolonLines = lines.count { line -> line.trimEnd().length > 3 && line.trimEnd().endsWith(";") }
    score += when {
        semicolonLines >= 2 -> 3
        semicolonLines == 1 && (t.contains('=') || t.contains('(')) -> 2
        else -> 0
    }
    if (t.count { it == '{' } + t.count { it == '}' } >= 4 && lines.size >= 2) score += 2
    if (callWithSemicolonPattern.containsMatchIn(t)) score += 2
    if (controlPattern.containsMatchIn(t)) score += 2
    if (knownCallPattern.containsMatchIn(t)) score += 3
    if (cssRulePattern.containsMatchIn(t)) score += 3
    if (commentLinePattern.containsMatchIn(t)) score += 2
    if (arrowPattern.containsMatchIn(t) && (t.contains('(') || t.contains(';') || t.contains('='))) score += 1
    if (indentedCodeLines(lines) >= 2) score += 2

    // 中文占两成以上时只认更强的信号：闲聊里的 ->、括号、分号不算代码。
    val cjk = t.count { it.code in 0x3400..0x4DBF || it.code in 0x4E00..0x9FFF || it.code in 0xF900..0xFAFF }
    if (cjk * 5 > t.length && score < 6) return false
    return score >= 3
}

/** 缩进两格以上、且带代码符号的行；Python、YAML、JSON 这类靠缩进的结构用。 */
private fun indentedCodeLines(lines: List<String>): Int = lines.count { line ->
    (line.startsWith("  ") || line.startsWith("\t")) &&
        line.any { it == '=' || it == '(' || it == ';' || it == '{' || it == '}' }
}
