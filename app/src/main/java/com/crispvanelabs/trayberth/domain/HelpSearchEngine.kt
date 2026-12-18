package com.crispvanelabs.trayberth.domain

/**
 * Boolean & operator search engine aligned with Tockslip / Sheafmark search grammar:
 * supports AND, OR, NOT, (...) grouping, "exact phrase", -exclusions, prefix* wildcards,
 * and field qualifiers (section:, title:, tag:).
 */
object HelpSearchEngine {

    private sealed interface Token {
        data object And : Token
        data object Or : Token
        data object Not : Token
        data object LParen : Token
        data object RParen : Token
        data class Term(
            val value: String,
            val field: String? = null,
            val isPhrase: Boolean = false,
            val isPrefix: Boolean = false
        ) : Token
    }

    private sealed interface Expr {
        data class And(val left: Expr, val right: Expr) : Expr
        data class Or(val left: Expr, val right: Expr) : Expr
        data class Not(val inner: Expr) : Expr
        data class Match(val term: Token.Term) : Expr
    }

    fun filter(query: String, topics: List<HelpTopic> = HelpCatalog.topics): List<HelpTopic> {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) return topics

        val tokens = tokenize(trimmed)
        if (tokens.isEmpty()) return topics

        val expr = Parser(tokens).parseExpression() ?: return topics
        return topics.filter { topic -> evaluate(expr, topic) }
    }

    private fun tokenize(input: String): List<Token> {
        val tokens = mutableListOf<Token>()
        var i = 0
        val n = input.length

        while (i < n) {
            val ch = input[i]
            when {
                ch.isWhitespace() -> i++
                ch == '(' -> {
                    tokens.add(Token.LParen)
                    i++
                }
                ch == ')' -> {
                    tokens.add(Token.RParen)
                    i++
                }
                ch == '-' && i + 1 < n && !input[i + 1].isWhitespace() -> {
                    tokens.add(Token.Not)
                    i++
                }
                ch == '"' -> {
                    i++
                    val start = i
                    while (i < n && input[i] != '"') i++
                    val phrase = input.substring(start, i).trim().lowercase()
                    if (i < n && input[i] == '"') i++
                    if (phrase.isNotEmpty()) {
                        tokens.add(Token.Term(value = phrase, isPhrase = true))
                    }
                }
                else -> {
                    val start = i
                    while (i < n && !input[i].isWhitespace() && input[i] != '(' && input[i] != ')') {
                        i++
                    }
                    val raw = input.substring(start, i)
                    when (raw.uppercase()) {
                        "AND" -> tokens.add(Token.And)
                        "OR" -> tokens.add(Token.Or)
                        "NOT" -> tokens.add(Token.Not)
                        else -> parseTermToken(raw)?.let(tokens::add)
                    }
                }
            }
        }
        return tokens
    }

    private fun parseTermToken(raw: String): Token.Term? {
        val colonIdx = raw.indexOf(':')
        var field: String? = null
        var valuePart = raw

        if (colonIdx > 0 && colonIdx < raw.lastIndex) {
            val candidateField = raw.substring(0, colonIdx).lowercase()
            if (candidateField in setOf("section", "title", "tag")) {
                field = candidateField
                valuePart = raw.substring(colonIdx + 1)
            }
        }

        val cleaned = valuePart.trim('"').trim().lowercase()
        if (cleaned.isEmpty()) return null

        val isPrefix = cleaned.endsWith("*") && cleaned.length > 1
        val normalized = if (isPrefix) cleaned.dropLast(1) else cleaned
        if (normalized.isEmpty()) return null

        return Token.Term(
            value = normalized,
            field = field,
            isPhrase = false,
            isPrefix = isPrefix
        )
    }

    private class Parser(private val tokens: List<Token>) {
        private var pos = 0

        fun parseExpression(): Expr? = parseOr()

        private fun parseOr(): Expr? {
            var left = parseAnd() ?: return null
            while (peek() is Token.Or) {
                pos++
                val right = parseAnd() ?: break
                left = Expr.Or(left, right)
            }
            return left
        }

        private fun parseAnd(): Expr? {
            var left = parseNot() ?: return null
            while (true) {
                val next = peek() ?: break
                if (next is Token.And) {
                    pos++
                    val right = parseNot() ?: break
                    left = Expr.And(left, right)
                } else if (next is Token.Term || next is Token.Not || next is Token.LParen) {
                    // Implicit AND between adjacent terms/groups
                    val right = parseNot() ?: break
                    left = Expr.And(left, right)
                } else {
                    break
                }
            }
            return left
        }

        private fun parseNot(): Expr? {
            if (peek() is Token.Not) {
                pos++
                val inner = parseNot() ?: return null
                return Expr.Not(inner)
            }
            return parsePrimary()
        }

        private fun parsePrimary(): Expr? {
            return when (val token = peek()) {
                is Token.LParen -> {
                    pos++
                    val inner = parseOr()
                    if (peek() is Token.RParen) pos++
                    inner
                }
                is Token.Term -> {
                    pos++
                    Expr.Match(token)
                }
                else -> {
                    // Gracefully skip stray operators or unmatched ')'
                    if (token != null) {
                        pos++
                        parsePrimary()
                    } else {
                        null
                    }
                }
            }
        }

        private fun peek(): Token? = tokens.getOrNull(pos)
    }

    private fun evaluate(expr: Expr, topic: HelpTopic): Boolean = when (expr) {
        is Expr.And -> evaluate(expr.left, topic) && evaluate(expr.right, topic)
        is Expr.Or -> evaluate(expr.left, topic) || evaluate(expr.right, topic)
        is Expr.Not -> !evaluate(expr.inner, topic)
        is Expr.Match -> matchesTerm(expr.term, topic)
    }

    private fun matchesTerm(term: Token.Term, topic: HelpTopic): Boolean {
        val haystack = when (term.field) {
            "section" -> topic.section.lowercase()
            "title" -> topic.title.lowercase()
            "tag" -> topic.tags.joinToString(" ").lowercase()
            else -> buildString {
                append(topic.title.lowercase())
                append(' ')
                append(topic.section.lowercase())
                append(' ')
                append(topic.summary.lowercase())
                append(' ')
                append(topic.body.lowercase())
                append(' ')
                append(topic.tags.joinToString(" ").lowercase())
            }
        }

        if (term.isPhrase) {
            return haystack.contains(term.value)
        }
        if (term.isPrefix) {
            return haystack
                .split(Regex("[^a-z0-9-]+"))
                .any { word -> word.startsWith(term.value) }
        }
        return haystack.contains(term.value)
    }
}
