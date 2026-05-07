package com.dot.gallery.feature_node.presentation.vault

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import com.dot.gallery.core.presentation.components.SetupButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.dot.gallery.R
import com.dot.gallery.core.presentation.components.SetupWizard
import com.dot.gallery.feature_node.domain.model.Vault
import com.dot.gallery.feature_node.presentation.util.printError
import com.dot.gallery.ui.core.Icons
import com.dot.gallery.ui.core.icons.Encrypted

@Composable
fun VaultSetup(
    navigateUp: () -> Unit,
    onCreate: () -> Unit,
    vm: VaultViewModel
) {
    val context = LocalContext.current

    var nameError by remember { mutableStateOf("") }
    var passwordError by remember { mutableStateOf("") }
    var newVault by remember { mutableStateOf(Vault(name = "")) }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }

    SetupWizard(
        icon = Icons.Encrypted,
        title = stringResource(R.string.vault_setup_title),
        subtitle = stringResource(R.string.vault_setup_subtitle),
        bottomBar = {
            SetupButton(
                onClick = navigateUp,
                modifier = Modifier.weight(1f),
                applyHorizontalPadding = false,
                applyBottomPadding = false,
                applyInsets = false,
                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                text = stringResource(id = R.string.action_cancel)
            )
            SetupButton(
                onClick = {
                    if (password.isEmpty()) {
                        passwordError = context.getString(R.string.vault_password_empty)
                        return@SetupButton
                    }
                    if (password != confirmPassword) {
                        passwordError = context.getString(R.string.vault_passwords_do_not_match)
                        return@SetupButton
                    }
                    vm.setVault(
                        vault = newVault,
                        password = password,
                        onFailed = {
                            val newError = if (it.contains("Already exists")) {
                                context.getString(R.string.vault_already_exists, newVault.name)
                            } else it
                            printError("Error: $newError")
                            nameError = newError
                        },
                        onSuccess = {
                            onCreate()
                        }
                    )
                },
                enabled = nameError.isEmpty() && passwordError.isEmpty() && newVault.name.isNotEmpty() && password.isNotEmpty(),
                modifier = Modifier.weight(1f),
                applyHorizontalPadding = false,
                applyBottomPadding = false,
                applyInsets = false,
                text = stringResource(id = R.string.get_started)
            )
        },
        content = {
            OutlinedTextField(
                modifier = Modifier.fillMaxWidth(),
                value = newVault.name,
                onValueChange = { newName ->
                    nameError = ""
                    newVault = newVault.copy(name = newName.filter { it.isLetterOrDigit() })
                },
                label = { Text(text = stringResource(R.string.vault_setup_name)) },
                singleLine = true,
                isError = nameError.isNotEmpty()
            )

            OutlinedTextField(
                modifier = Modifier.fillMaxWidth(),
                value = password,
                onValueChange = { 
                    password = it
                    passwordError = ""
                },
                label = { Text(text = stringResource(R.string.vault_password)) },
                singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number
                ),
                isError = passwordError.isNotEmpty()
            )

            OutlinedTextField(
                modifier = Modifier.fillMaxWidth(),
                value = confirmPassword,
                onValueChange = { 
                    confirmPassword = it
                    passwordError = ""
                },
                label = { Text(text = stringResource(R.string.vault_confirm_password)) },
                singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number
                ),
                isError = passwordError.isNotEmpty()
            )

            AnimatedVisibility(visible = passwordError.isNotEmpty()) {
                Text(
                    text = passwordError,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.error
                )
            }

            Column(
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            shape = RoundedCornerShape(12.dp)
                        )
                        .padding(16.dp),
                    text = stringResource(R.string.vault_setup_password_summary),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )

                Text(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            color = MaterialTheme.colorScheme.tertiaryContainer,
                            shape = RoundedCornerShape(12.dp)
                        )
                        .padding(16.dp),
                    text = "Your files are accessed on the fly and never stored decrypted on the device.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onTertiaryContainer,
                    textAlign = TextAlign.Center
                )
            }

            AnimatedVisibility(visible = nameError.isNotEmpty()) {
                Text(
                    text = nameError,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.error
                )
            }
        }
    )
}
