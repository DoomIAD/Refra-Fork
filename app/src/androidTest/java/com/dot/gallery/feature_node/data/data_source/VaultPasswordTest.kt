package com.dot.gallery.feature_node.data.data_source

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.dot.gallery.feature_node.domain.model.Vault
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.util.UUID

@RunWith(AndroidJUnit4::class)
class VaultPasswordTest {

    private lateinit var context: Context
    private lateinit var keychainHolder: KeychainHolder

    @Before
    fun setup() {
        context = ApplicationProvider.getApplicationContext()
        keychainHolder = KeychainHolder(context)
    }

    @Test
    fun createVaultWithPassword_isLockedByDefault() {
        val vault = Vault(uuid = UUID.randomUUID(), name = "TestVault")
        keychainHolder.writeVaultInfo(vault, transferable = true, password = "strongpassword")
        
        assertTrue("Vault should be locked initially", keychainHolder.isLocked(vault))
    }

    @Test
    fun unlockVault_withCorrectPassword_success() {
        val vault = Vault(uuid = UUID.randomUUID(), name = "TestVault")
        val password = "strongpassword"
        keychainHolder.writeVaultInfo(vault, transferable = true, password = password)
        
        val success = keychainHolder.unlockVault(vault, password)
        assertTrue("Unlock should succeed with correct password", success)
        assertFalse("Vault should be unlocked", keychainHolder.isLocked(vault))
        assertNotNull("Data key should be loaded", keychainHolder.loadDataKey(vault))
    }

    @Test
    fun unlockVault_withWrongPassword_fails() {
        val vault = Vault(uuid = UUID.randomUUID(), name = "TestVault")
        keychainHolder.writeVaultInfo(vault, transferable = true, password = "correctpassword")
        
        val success = keychainHolder.unlockVault(vault, "wrongpassword")
        assertFalse("Unlock should fail with wrong password", success)
        assertTrue("Vault should still be locked", keychainHolder.isLocked(vault))
    }

    @Test
    fun multipleVaults_haveIndependentCredentials() {
        val vault1 = Vault(uuid = UUID.randomUUID(), name = "Vault1")
        val vault2 = Vault(uuid = UUID.randomUUID(), name = "Vault2")
        
        keychainHolder.writeVaultInfo(vault1, transferable = true, password = "pass1")
        keychainHolder.writeVaultInfo(vault2, transferable = true, password = "pass2")
        
        keychainHolder.unlockVault(vault1, "pass1")
        
        assertFalse("Vault1 should be unlocked", keychainHolder.isLocked(vault1))
        assertTrue("Vault2 should still be locked", keychainHolder.isLocked(vault2))
    }
}
