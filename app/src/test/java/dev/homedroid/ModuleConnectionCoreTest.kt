package dev.homedroid

import java.nio.file.Files
import java.nio.file.attribute.PosixFilePermission
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class ModuleConnectionCoreTest {
    @get:Rule val tmp = TemporaryFolder()

    @Test fun readsOnlyTheInstalledDefaultPassword() {
        val connection = ModuleConnection("homedroid", "/var/lib/module/default-password")
        val root = tmp.newFolder("alpine")
        val dir = root.resolve("var/lib/module").apply { mkdirs() }
        val password = dir.resolve("default-password")
        assertNull(connection.password(root))
        password.writeText("0987654321abcdef\n")
        assertEquals("0987654321abcdef", connection.password(root))
        for (invalid in listOf("", "\n", "two\nlines", "trailing space ", "x".repeat(129))) {
            password.writeText(invalid)
            assertNull(connection.password(root))
        }
    }

    @Test fun pathEscapesAndNonFilesAreRejected() {
        val root = tmp.newFolder("alpine")
        val outside = tmp.newFile("outside").apply { writeText("secret") }
        val path = root.resolve("password")
        assertNull(ModuleConnection("homedroid", "../outside").password(root))
        path.mkdir()
        assertNull(ModuleConnection("homedroid", "/password").password(root))
        path.delete()
        Files.createSymbolicLink(path.toPath(), outside.toPath())
        assertNull(ModuleConnection("homedroid", "/password").password(root))
    }

    @Test fun readsDataDirPasswordsAndRejectsEscapes() {
        val alpine = tmp.newFolder("alpine")
        val appData = tmp.newFolder("appdata")
        val outside = tmp.newFile("outside-data").apply { writeText("secret") }
        val connection = ModuleConnection("admin@homedroid.local", "@data/n8n/.homedroid-password")

        assertNull(connection.password(alpine))
        assertNull(connection.password(alpine, appData))

        val n8nDir = appData.resolve("n8n").apply { mkdirs() }
        val pwFile = n8nDir.resolve(".homedroid-password")
        pwFile.writeText("Hd1Abcdef123456\n")
        assertEquals("Hd1Abcdef123456", connection.password(alpine, appData))

        assertNull(ModuleConnection("admin@homedroid.local", "@data/../outside-data").password(alpine, appData))
        val link = n8nDir.resolve("link")
        Files.createSymbolicLink(link.toPath(), outside.toPath())
        assertNull(ModuleConnection("admin@homedroid.local", "@data/n8n/link").password(alpine, appData))
    }

    @Test fun writesReplacementPasswordsAtomicallyAndOwnerOnly() {
        val root = tmp.newFolder("alpine")
        val dir = root.resolve("var/lib/module").apply { mkdirs() }
        val password = dir.resolve("default-password").apply { writeText("old-password\n") }
        val connection = ModuleConnection("homedroid", "/var/lib/module/default-password", rotatable = true)

        assertTrue(SecretFileCore.write(root, null, connection.passwordPath, "NewPassword123!"))
        assertEquals("NewPassword123!", password.readText())
        assertEquals("NewPassword123!", connection.password(root))
        assertEquals(
            setOf(PosixFilePermission.OWNER_READ, PosixFilePermission.OWNER_WRITE),
            Files.getPosixFilePermissions(password.toPath()),
        )
        assertEquals(listOf(password.name), dir.list()!!.toList())
        assertTrue(connection.rotatable)
        assertFalse(ModuleConnection("homedroid", connection.passwordPath).rotatable)
    }

    @Test fun writesCanCreateThePasswordInsideTheAppDataDirectory() {
        val alpine = tmp.newFolder("alpine")
        val appData = tmp.newFolder("appdata")
        val dir = appData.resolve("n8n").apply { mkdirs() }
        val path = "@data/n8n/.homedroid-password"

        assertTrue(SecretFileCore.write(alpine, appData, path, "Hd1Abcdef123456"))
        assertEquals("Hd1Abcdef123456", dir.resolve(".homedroid-password").readText())
        assertEquals("Hd1Abcdef123456", ModuleConnection("admin@homedroid.local", path).password(alpine, appData))
    }

    @Test fun writeRejectsEscapesSymlinksAndInvalidValues() {
        val alpine = tmp.newFolder("alpine")
        val outsideDir = tmp.newFolder("outside")
        val outside = outsideDir.resolve("target").apply { writeText("keep") }
        val dir = alpine.resolve("var/lib/module").apply { mkdirs() }
        val target = dir.resolve("password").apply { writeText("old") }

        // Invalid secret values never reach the file.
        for (invalid in listOf("", "short\n", "has space", "x".repeat(129))) {
            assertFalse(SecretFileCore.write(alpine, null, "/var/lib/module/password", invalid))
        }
        assertEquals("old", target.readText())

        // Escaping the Alpine root or a missing parent is refused.
        assertFalse(SecretFileCore.write(alpine, null, "../outside/target", "Replacement123"))
        assertFalse(SecretFileCore.write(alpine, null, "/var/lib/missing/password", "Replacement123"))
        assertFalse(SecretFileCore.write(alpine, null, "@data/n8n/.homedroid-password", "Replacement123"))

        // A symlinked target or parent never redirects the write outside the root.
        val link = dir.resolve("link").also { Files.createSymbolicLink(it.toPath(), outside.toPath()) }
        assertFalse(SecretFileCore.write(alpine, null, "/var/lib/module/link", "Replacement123"))
        val linkedDir = alpine.resolve("linked").also { Files.createSymbolicLink(it.toPath(), outsideDir.toPath()) }
        assertFalse(SecretFileCore.write(alpine, null, "/linked/target", "Replacement123"))
        assertEquals("keep", outside.readText())
    }
}
