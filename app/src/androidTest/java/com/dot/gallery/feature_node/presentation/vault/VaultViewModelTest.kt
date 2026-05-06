package com.dot.gallery.feature_node.presentation.vault

import androidx.test.ext.junit.runners.AndroidJUnit4
import com.dot.gallery.feature_node.domain.model.Vault
import com.dot.gallery.feature_node.domain.repository.MediaRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.util.UUID

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(AndroidJUnit4::class)
class VaultViewModelTest {

    private val repository = mockk<MediaRepository>(relaxed = true)
    private lateinit var viewModel: VaultViewModel
    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        // MediaDistributor and other dependencies are also needed but if relaxed mockk is used, 
        // it might work if we only test specific methods.
        // However, VaultViewModel has many init blocks and flows.
        viewModel = VaultViewModel(repository, mockk(relaxed = true), mockk(relaxed = true), mockk(relaxed = true))
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun setVault_locksPreviousVault() = runTest {
        val vault1 = Vault(uuid = UUID.randomUUID(), name = "Vault1")
        val vault2 = Vault(uuid = UUID.randomUUID(), name = "Vault2")
        
        viewModel.currentVault.value = vault1
        
        viewModel.setVault(vault2) {}
        advanceUntilIdle()
        
        coVerify { repository.lockVault(vault1) }
    }

    @Test
    fun setVault_locksTargetVault() = runTest {
        val vault1 = Vault(uuid = UUID.randomUUID(), name = "Vault1")
        val vault2 = Vault(uuid = UUID.randomUUID(), name = "Vault2")
        
        viewModel.currentVault.value = vault1
        
        viewModel.setVault(vault2) {}
        advanceUntilIdle()
        
        coVerify { repository.lockVault(vault2) }
    }

    @Test
    fun unlockVault_callsRepository() = runTest {
        val vault = Vault(uuid = UUID.randomUUID(), name = "TestVault")
        val password = "password"
        
        coEvery { repository.unlockVault(vault, password) } returns true
        
        var result = false
        viewModel.unlockVault(vault, password) { result = it }
        advanceUntilIdle()
        
        coVerify { repository.unlockVault(vault, password) }
        assert(result)
    }
}
