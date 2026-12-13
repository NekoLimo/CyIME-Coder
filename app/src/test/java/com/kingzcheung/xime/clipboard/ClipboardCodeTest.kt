package com.kingzcheung.xime.clipboard

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ClipboardCodeTest {
    private fun text(value: String) = ClipboardCard.Text(ClipboardItem(text = value))

    @Test fun declarationsAreCode() {
        assertTrue(looksLikeCode("fun main() {\n    println(\"hi\")\n}"))
        assertTrue(looksLikeCode("val name = \"CyIME\""))
        assertTrue(looksLikeCode("const answer = 42"))
        assertTrue(looksLikeCode("def add(a, b):\n    return a + b"))
        assertTrue(looksLikeCode("public class Main {\n}"))
    }

    @Test fun structuredLanguagesAreCode() {
        assertTrue(looksLikeCode("{\"id\": 1, \"name\": \"CyIME\"}"))
        assertTrue(looksLikeCode("SELECT id, name FROM users WHERE id = 1;"))
        assertTrue(looksLikeCode("<div class=\"box\">hello</div>"))
        assertTrue(looksLikeCode("git commit -m \"fix crash\""))
        assertTrue(looksLikeCode("#include <stdio.h>\nint main(void) {\n    return 0;\n}"))
        assertTrue(looksLikeCode("console.log(\"hi\")"))
        assertTrue(looksLikeCode("print(\"hi\")"))
        assertTrue(looksLikeCode(".box { color: red; }"))
    }

    @Test fun fencedSnippetIsCode() {
        assertTrue(looksLikeCode("```kotlin\nval x = 1\n```"))
        assertTrue(looksLikeCode("看这里：\n```\nSELECT 1;\n```"))
    }

    @Test fun chatProseIsNotCode() {
        assertFalse(looksLikeCode("今天下午三点开会，记得带电脑。"))
        assertFalse(looksLikeCode("I will return the book tomorrow, thanks."))
        assertFalse(looksLikeCode("let me know if you are coming"))
        assertFalse(looksLikeCode("class starts at 9"))
        assertFalse(looksLikeCode("import duties are high this year"))
        assertFalse(looksLikeCode("make sure to call me"))
        assertFalse(looksLikeCode("I will print (this) tomorrow"))
        assertFalse(looksLikeCode("好的 -> 明天见"))
        assertFalse(looksLikeCode("你好 -> 明天见(下午)"))
        assertFalse(looksLikeCode("Thanks; see you tomorrow."))
    }

    @Test fun linksAndShortValuesAreNotCode() {
        assertFalse(looksLikeCode("https://example.com?a=1&b=2"))
        assertFalse(looksLikeCode("+86 138 0013 8000"))
        assertFalse(looksLikeCode("abc"))
        assertFalse(looksLikeCode(""))
    }

    @Test fun codeFilterUsesTheDetector() {
        assertTrue(clipboardMatches(text("function greet(name) {\n  return name;\n}"), ClipboardFilter.CODE))
        assertFalse(clipboardMatches(text("今天下午三点开会，记得带电脑。"), ClipboardFilter.CODE))
        assertFalse(clipboardMatches(ClipboardCard.Image(ClipboardImage(uri = "content://1", mimeType = "image/png", timestamp = 1L)), ClipboardFilter.CODE))
    }
}
