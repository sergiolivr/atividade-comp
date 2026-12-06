class ErroSintatico(mensagem: String) : Exception(mensagem)

class Parser(texto: String) {
    private val entrada = texto.replace(" ", "") + "$"
    private var pos = 0

    private val tok: Char
        get() = entrada[pos]

    private fun casa(esperado: Char) {
        if (tok == esperado) pos++ else erro("esperado '$esperado'")
    }

    private fun erro(msg: String): Nothing {
        throw ErroSintatico("Erro no caractere ${pos + 1}: $msg, encontrado '$tok'")
    }

    // S -> a [ A ] S'
    private fun S() {
        if (tok == 'a') {
            casa('a'); casa('['); A(); casa(']'); Sl()
        } else {
            erro("esperado 'a'")
        }
    }

    // S' -> [ A ] S' | λ
    private fun Sl() {
        when (tok) {
            '[' -> { casa('['); A(); casa(']'); Sl() }
            '$', ']' -> {}  // λ
            else -> erro("esperado '[', ']' ou fim")
        }
    }

    // A -> B | S
    private fun A() {
        when (tok) {
            'c', ':', ']' -> B()
            'a' -> S()
            else -> erro("esperado 'a', 'c', ':' ou ']'")
        }
    }

    // B -> C B'
    private fun B() {
        when (tok) {
            'c', ':', ']' -> { C(); Bl() }
            else -> erro("esperado 'c', ':' ou ']'")
        }
    }

    // B' -> : C | λ
    private fun Bl() {
        when (tok) {
            ':' -> { casa(':'); C() }
            ']' -> {}  // λ
            else -> erro("esperado ':' ou ']'")
        }
    }

    // C -> c | λ
    private fun C() {
        when (tok) {
            'c' -> casa('c')
            ':', ']' -> {}  // λ
            else -> erro("esperado 'c', ':' ou ']'")
        }
    }

    fun analisar(): Boolean {
        S()
        if (tok != '$') erro("esperado fim da entrada")
        return true
    }
}

fun main() {
    val testes = listOf("a[c:c][c]", "a[c:c:[c]", "a[c:c][a[c]]")
    for (s in testes) {
        try {
            Parser(s).analisar()
            println("%-15s -> ACEITA".format(s))
        } catch (e: ErroSintatico) {
            println("%-15s -> %s".format(s, e.message))
        }
    }
}
