package com.example

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.ViewModelProvider
import androidx.room.Room
import com.example.data.AppDatabase
import com.example.data.AppSettingsRepository
import com.example.data.FinanceRepository
import com.example.ui.MainScreen
import com.example.ui.PinLockScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.locale.AmharicStrings
import com.example.ui.locale.EnglishStrings
import com.example.ui.locale.LocalAppStrings
import com.example.viewmodel.FinanceViewModel
import com.example.viewmodel.FinanceViewModelFactory
import androidx.fragment.app.FragmentActivity

import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.ProcessLifecycleOwner

class MainActivity : FragmentActivity() {
    private lateinit var database: AppDatabase
    private lateinit var repository: FinanceRepository
    private lateinit var appSettingsRepository: AppSettingsRepository
    private lateinit var viewModel: FinanceViewModel
    
    private var backgroundTime: Long = 0L
    private val tenMinutesMillis = 10 * 60 * 1000L
    
    // We will share this state using a MutableState so compose can react
    val isAppUnlockedState = mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        ProcessLifecycleOwner.get().lifecycle.addObserver(object : DefaultLifecycleObserver {
            override fun onStop(owner: LifecycleOwner) {
                backgroundTime = System.currentTimeMillis()
            }
            override fun onStart(owner: LifecycleOwner) {
                if (backgroundTime > 0 && System.currentTimeMillis() - backgroundTime > tenMinutesMillis) {
                    isAppUnlockedState.value = false
                }
            }
        })

        database = Room.databaseBuilder(
            applicationContext,
            AppDatabase::class.java, "finance-database"
        ).build()
        
        repository = FinanceRepository(database.financeDao())
        appSettingsRepository = AppSettingsRepository(applicationContext)
        
        viewModel = ViewModelProvider(
            this,
            FinanceViewModelFactory(repository, appSettingsRepository, applicationContext)
        )[FinanceViewModel::class.java]

        setContent {
            val isDarkTheme by viewModel.isDarkMode.collectAsState()
            val language by viewModel.language.collectAsState()
            val savedPin by viewModel.pin.collectAsState()
            val themeString by viewModel.appTheme.collectAsState()
            
            // Local state to track actual unlock status per session
            val isUnlocked = isAppUnlockedState.value

            val appStrings = if (language == "am") AmharicStrings else EnglishStrings
            val pinToPass = savedPin

            var showSplash by remember { mutableStateOf(true) }

            MyApplicationTheme(darkTheme = isDarkTheme, appTheme = themeString) {
                CompositionLocalProvider(LocalAppStrings provides appStrings) {
                    Surface(
                        modifier = Modifier.fillMaxSize(),
                        color = MaterialTheme.colorScheme.background
                    ) {
                        if (showSplash) {
                            com.example.ui.SplashScreen(onTimeout = { showSplash = false })
                        } else if (pinToPass != null && !isUnlocked) {
                            PinLockScreen(
                                requiredPin = pinToPass,
                                onUnlock = {
                                    isAppUnlockedState.value = true
                                },
                                onResetPin = {
                                    viewModel.clearAllData()
                                    viewModel.setPin(null)
                                }
                            )
                        } else {
                            MainScreen(viewModel = viewModel)
                        }
                    }
                }
            }
        }
    }
}

