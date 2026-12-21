package br.com.xdplans.launcher

import br.com.xdplans.launcher.data.nextRecent
import br.com.xdplans.launcher.ui.foldName
import org.junit.Assert.assertEquals
import org.junit.Test

class HomeTest {
    @Test fun reabrirMoveParaFrenteSemDuplicar() {
        assertEquals(listOf("b", "a", "c"), nextRecent(listOf("a", "b", "c"), "b"))
    }

    @Test fun recentesLimitadosAUmaLinha() {
        assertEquals(listOf("f", "a", "b", "c", "d"), nextRecent(listOf("a", "b", "c", "d", "e"), "f"))
    }

    @Test fun buscaIgnoraAcentosECaixa() {
        assertEquals("configuracoes", "CONFIGURAÇÕES".foldName())
    }
}
