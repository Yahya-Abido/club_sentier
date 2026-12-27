package com.sentiersnature.app

import com.sentiersnature.app.data.Formats
import com.sentiersnature.app.util.Validation
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDate

/** Tests unitaires des règles du plan de tests (T-02, T-05, T-06). */
class ValidationTest {

    @Test fun prenomVide_estRefuse() = assertNotNull(Validation.nomPersonne("  ", "prénom"))
    @Test fun prenomValide_estAccepte() = assertNull(Validation.nomPersonne("Nora", "prénom"))

    @Test fun duree_zero_estRefusee() = assertNotNull(Validation.duree("0"))
    @Test fun duree_1441_estRefusee() = assertNotNull(Validation.duree("1441"))
    @Test fun duree_vide_estRefusee() = assertNotNull(Validation.duree(""))
    @Test fun duree_105_estAcceptee() = assertNull(Validation.duree("105"))

    @Test fun dateFuture_estRefusee() {
        val aujourdhui = LocalDate.of(2026, 12, 8)
        assertNotNull(Validation.date("2026-12-09", aujourdhui))
        assertNull(Validation.date("2026-12-08", aujourdhui))
    }

    @Test fun note_horsBornes_estRefusee() {
        assertNotNull(Validation.note(0))
        assertNotNull(Validation.note(6))
        assertNull(Validation.note(4))
    }

    @Test fun commentaire_trop_long_estRefuse() = assertNotNull(Validation.commentaire("a".repeat(301)))

    @Test fun formatDuree() {
        assertEquals("1 h 45", Formats.duree(105))
        assertEquals("2 h 10", Formats.duree(130))
        assertEquals("45 min", Formats.duree(45))
        assertEquals("2 h", Formats.duree(120))
    }
}
