package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.repository.SouqLiveRepository
import com.example.ui.i18n.AppLanguage
import com.example.ui.i18n.LocalAppLanguage
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.i18n.loadSavedLanguage
import com.example.ui.i18n.saveAppLanguage
import com.example.ui.i18n.stringsFor
import com.example.ui.screens.LiveCommerceRootScreen
import com.example.ui.theme.SouqLiveTheme
import com.example.ui.viewmodel.SouqLiveViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SouqLiveTheme {
                AppContent()
            }
        }
    }
}

@Composable
private fun AppContent() {
    val context = LocalContext.current
    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }
    var pendingMerchantWizard by remember { mutableStateOf(false) }
    var appLanguage by remember { mutableStateOf(loadSavedLanguage(context)) }
    val appStrings = remember(appLanguage) { stringsFor(appLanguage) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    val user = currentUser
    val sessionKey = user?.uid ?: "guest"

    CompositionLocalProvider(
        LocalAppLanguage provides appLanguage,
        LocalAppStrings provides appStrings,
    ) {
        key(sessionKey) {
            val viewModel: SouqLiveViewModel = viewModel(
                key = sessionKey,
                factory = viewModelFactory {
                    initializer {
                        val app = checkNotNull(this[APPLICATION_KEY]) {
                            "APPLICATION_KEY missing from CreationExtras"
                        }
                        val databaseId = app.getString(R.string.firestore_database_id)
                        val db = FirebaseFirestore.getInstance(databaseId)
                        SouqLiveViewModel(
                            repository = SouqLiveRepository(db),
                            currentUserId = user?.uid.orEmpty(),
                            currentUserName = user?.displayName?.takeIf { it.isNotBlank() } ?: "زائر سوق لايف",
                            currentUserEmail = user?.email.orEmpty(),
                            isSignedIn = user != null,
                        )
                    }
                }
            )
            LiveCommerceRootScreen(
                viewModel = viewModel,
                openMerchantWizardOnStart = user != null && pendingMerchantWizard,
                onMerchantWizardConsumed = { pendingMerchantWizard = false },
                onRequestMerchantWizardOnAuth = { pendingMerchantWizard = true },
                onSelectLanguage = { newLang: AppLanguage ->
                    appLanguage = newLang
                    saveAppLanguage(context, newLang)
                },
            )
        }
    }
}
