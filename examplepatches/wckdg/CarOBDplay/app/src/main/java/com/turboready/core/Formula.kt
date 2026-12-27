package com.turboready.core

import kotlin.math.max

/**
 * Vzorec prepočtu ako v Car Scanner: premenné A..H = dátové bajty odpovede (0..255),
 * operátory + - * / a zátvorky. Napr. "A-40", "(A*256+B)/100", "B*0.75-48".
 */
class Formula private constructor(val source: String, private val root: Node) {

    /** Počet bajtov, ktoré vzorec potrebuje (A=1, B=2, ...). */
    val requiredBytes: Int = root.maxVar() + 1

    fun eval(bytes: IntArray): Double {
        require(bytes.size >= requiredBytes) {
            "Response has ${bytes.size} bytes, formula needs $requiredBytes"
        }
        return root.eval(bytes)
    }

    private sealed class Node {
        abstract fun eval(b: IntArray): Double
        open fun maxVar(): Int = -1
    }

    private class Num(val v: Double) : Node() {
        override fun eval(b: IntArray) = v
    }

    private class Var(val idx: Int) : Node() {
        override fun eval(b: IntArray) = b[idx].toDouble()
        override fun maxVar() = idx
    }

    private class Neg(val n: Node) : Node() {
        override fun eval(b: IntArray) = -n.eval(b)
        override fun maxVar() = n.maxVar()
    }

    private class Bin(val op: Char, val l: Node, val r: Node) : Node() {
        override fun eval(b: IntArray): Double {
            val a = l.eval(b)
            val c = r.eval(b)
            return when (op) {
                '+' -> a + c
                '-' -> a - c
                '*' -> a * c
                '/' -> if (c == 0.0) throw ArithmeticException("Division by zero") else a / c
                else -> throw IllegalStateException("op $op")
            }
        }

        override fun maxVar() = max(l.maxVar(), r.maxVar())
    }

    private class Parser(private val s: String) {
        private var i = 0

        fun parseAll(): Node {
            if (s.isBlank()) throw IllegalArgumentException("Empty formula")
            val n = expr()
            skipWs()
            if (i < s.length) throw IllegalArgumentException("Unexpected '${s[i]}' at position ${i + 1}")
            return n
        }

        private fun skipWs() {
            while (i < s.length && s[i].isWhitespace()) i++
        }

        private fun expr(): Node {
            var n = term()
            while (true) {
                skipWs()
                if (i < s.length && (s[i] == '+' || s[i] == '-')) {
                    val op = s[i++]
                    n = Bin(op, n, term())
                } else return n
            }
        }

        private fun term(): Node {
            var n = factor()
            while (true) {
                skipWs()
                if (i < s.length && (s[i] == '*' || s[i] == '/')) {
                    val op = s[i++]
                    n = Bin(op, n, factor())
                } else return n
            }
        }

        private fun factor(): Node {
            skipWs()
            if (i >= s.length) throw IllegalArgumentException("Incomplete formula")
            val c = s[i]
            return when {
                c == '-' -> { i++; Neg(factor()) }
                c == '+' -> { i++; factor() }
                c == '(' -> {
                    i++
                    val n = expr()
                    skipWs()
                    if (i >= s.length || s[i] != ')') throw IllegalArgumentException("Missing ')'")
                    i++
                    n
                }
                c.isDigit() || c == '.' -> {
                    val st = i
                    while (i < s.length && (s[i].isDigit() || s[i] == '.')) i++
                    Num(s.substring(st, i).toDoubleOrNull()
                        ?: throw IllegalArgumentException("Bad number '${s.substring(st, i)}'"))
                }
                c.uppercaseChar() in 'A'..'H' -> {
                    i++
                    if (i < s.length && s[i].isLetterOrDigit()) {
                        throw IllegalArgumentException("Unknown name at position $i (use A–H)")
                    }
                    Var(c.uppercaseChar() - 'A')
                }
                else -> throw IllegalArgumentException("Unexpected '$c' at position ${i + 1}")
            }
        }
    }

    companion object {
        fun parse(text: String): Formula = Formula(text, Parser(text.replace(',', '.')).parseAll())
        fun tryParse(text: String): Result<Formula> = runCatching { parse(text) }
    }
}
