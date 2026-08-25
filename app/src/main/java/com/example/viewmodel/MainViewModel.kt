package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDatabase
import com.example.data.model.*
import com.example.data.repository.AppRepository
import com.example.util.DateUtils
import com.example.util.Strings
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

enum class AppScreen {
    CONSENT,
    LOCK,
    PANIC_SAFE,
    DASHBOARD,
    INTIMACY_LOG_FORM,
    SELF_LOG_FORM,
    PERIOD_TRACKER,
    CALENDAR,
    TIMELINE,
    ANALYTICS,
    PARTNERS,
    PARTNER_FORM,
    SETTINGS,
    USER_PROFILE,
    ERD_DOCS
}

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: AppRepository = AppRepository(AppDatabase.getDatabase(application))

    // UI state flows from Room
    val userProfile = repository.userProfile.stateIn(viewModelScope, SharingStarted.Eagerly, null)
    val allPartners = repository.allPartners.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
    val allIntimacyLogs = repository.allIntimacyLogs.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
    val allSelfLogs = repository.allSelfLogs.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
    val allPeriodCycles = repository.allPeriodCycles.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
    val allMemories = repository.allMemories.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
    val customPlaces = repository.allPlaces.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
    val customActivities = repository.allActivities.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
    val reminders = repository.allReminders.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    // Screen navigation
    private val _currentScreen = MutableStateFlow<AppScreen>(AppScreen.DASHBOARD)
    val currentScreen: StateFlow<AppScreen> = _currentScreen.asStateFlow()

    // Selected partner filter (null = All Partners)
    private val _selectedPartnerFilterId = MutableStateFlow<String?>(null)
    val selectedPartnerFilterId: StateFlow<String?> = _selectedPartnerFilterId.asStateFlow()

    // Language state (Bangla default)
    private val _language = MutableStateFlow<String>("bn")
    val language: StateFlow<String> = _language.asStateFlow()

    // Stealth mode state
    private val _isStealthMode = MutableStateFlow<Boolean>(false)
    val isStealthMode: StateFlow<Boolean> = _isStealthMode.asStateFlow()

    // Selected date in calendar view
    private val _selectedCalendarDate = MutableStateFlow<String>(DateUtils.getCurrentDate())
    val selectedCalendarDate: StateFlow<String> = _selectedCalendarDate.asStateFlow()

    // Active log edit state
    private val _editingIntimacyLog = MutableStateFlow<IntimacyLog?>(null)
    val editingIntimacyLog: StateFlow<IntimacyLog?> = _editingIntimacyLog.asStateFlow()

    private val _editingPartner = MutableStateFlow<Partner?>(null)
    val editingPartner: StateFlow<Partner?> = _editingPartner.asStateFlow()

    private val _editingPeriodCycle = MutableStateFlow<PeriodCycle?>(null)
    val editingPeriodCycle: StateFlow<PeriodCycle?> = _editingPeriodCycle.asStateFlow()

    // Panic calculator decoy state
    val calcExpression = MutableStateFlow("0")
    val calcResult = MutableStateFlow("")

    // Notification toast / banner message
    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    init {
        viewModelScope.launch {
            repository.initDefaultDataIfNeeded()
            userProfile.collect { profile ->
                if (profile != null) {
                    if (!profile.isConsentAccepted) {
                        _currentScreen.value = AppScreen.CONSENT
                    } else if (profile.passcodeHash.isNotBlank() && _currentScreen.value == AppScreen.DASHBOARD) {
                        _currentScreen.value = AppScreen.LOCK
                    }
                    _language.value = profile.language
                    _isStealthMode.value = profile.stealthModeEnabled
                }
            }
        }
    }

    fun navigateTo(screen: AppScreen) {
        _currentScreen.value = screen
    }

    fun toggleLanguage() {
        val newLang = if (_language.value == "bn") "en" else "bn"
        _language.value = newLang
        viewModelScope.launch {
            userProfile.value?.let {
                repository.saveProfile(it.copy(language = newLang))
            }
        }
    }

    fun toggleStealthMode() {
        val newStealth = !_isStealthMode.value
        _isStealthMode.value = newStealth
        viewModelScope.launch {
            userProfile.value?.let {
                repository.saveProfile(it.copy(stealthModeEnabled = newStealth))
            }
        }
    }

    fun triggerPanicLock() {
        _currentScreen.value = AppScreen.PANIC_SAFE
    }

    fun setSelectedPartnerFilter(partnerId: String?) {
        _selectedPartnerFilterId.value = partnerId
    }

    fun setSelectedCalendarDate(dateStr: String) {
        _selectedCalendarDate.value = dateStr
    }

    fun startNewIntimacyLog(prefillPartnerId: String? = null) {
        val partnerId = prefillPartnerId
            ?: _selectedPartnerFilterId.value
            ?: allPartners.value.firstOrNull()?.id
            ?: ""
        val now = DateUtils.getCurrentDate()
        val dayOfWeek = DateUtils.getDayOfWeek(now, _language.value)
        _editingIntimacyLog.value = IntimacyLog(
            partnerId = partnerId,
            date = now,
            dayOfWeek = dayOfWeek
        )
        _currentScreen.value = AppScreen.INTIMACY_LOG_FORM
    }

    fun editIntimacyLog(log: IntimacyLog) {
        _editingIntimacyLog.value = log
        _currentScreen.value = AppScreen.INTIMACY_LOG_FORM
    }

    fun updateUserProfile(profile: UserProfile) {
        viewModelScope.launch {
            repository.saveProfile(profile)
            showToast(if (_language.value == "bn") "প্রোফাইল সংরক্ষিত হয়েছে" else "Profile updated")
            _currentScreen.value = AppScreen.DASHBOARD
        }
    }

    fun saveIntimacyLog(log: IntimacyLog) {
        viewModelScope.launch {
            repository.saveIntimacyLog(log)
            _editingIntimacyLog.value = null
            _currentScreen.value = AppScreen.DASHBOARD
            showToast(if (_language.value == "bn") "লগ সফলভাবে সংরক্ষিত হয়েছে" else "Log saved successfully")
        }
    }

    fun deleteIntimacyLog(id: String) {
        viewModelScope.launch {
            repository.deleteIntimacyLog(id)
            showToast(if (_language.value == "bn") "রেকর্ডটি মুছে ফেলা হয়েছে" else "Record deleted successfully")
        }
    }

    fun saveSelfLog(log: SelfLog) {
        viewModelScope.launch {
            repository.saveSelfLog(log)
            _currentScreen.value = AppScreen.DASHBOARD
            showToast(if (_language.value == "bn") "সেলফ লগ সংরক্ষিত হয়েছে" else "Self log saved securely")
        }
    }

    fun deleteSelfLog(id: String) {
        viewModelScope.launch {
            repository.deleteSelfLog(id)
        }
    }

    fun startNewPeriodCycle(partnerId: String) {
        _editingPeriodCycle.value = PeriodCycle(
            partnerId = partnerId,
            startDate = DateUtils.getCurrentDate()
        )
        _currentScreen.value = AppScreen.PERIOD_TRACKER
    }

    fun savePeriodCycle(cycle: PeriodCycle) {
        viewModelScope.launch {
            repository.savePeriodCycle(cycle)
            _editingPeriodCycle.value = null
            showToast(if (_language.value == "bn") "পিরিয়ড তথ্য সংরক্ষিত হয়েছে" else "Period cycle saved")
        }
    }

    fun deletePeriodCycle(id: String) {
        viewModelScope.launch {
            repository.deletePeriodCycle(id)
        }
    }

    fun startNewPartner() {
        _editingPartner.value = Partner(
            name = "",
            isLifePartner = false
        )
        _currentScreen.value = AppScreen.PARTNER_FORM
    }

    fun editPartner(partner: Partner) {
        _editingPartner.value = partner
        _currentScreen.value = AppScreen.PARTNER_FORM
    }

    fun savePartner(partner: Partner) {
        viewModelScope.launch {
            repository.savePartner(partner)
            _editingPartner.value = null
            _currentScreen.value = AppScreen.PARTNERS
            showToast(if (_language.value == "bn") "সঙ্গীর তথ্য সংরক্ষিত হয়েছে" else "Partner profile updated")
        }
    }

    fun deletePartner(partner: Partner) {
        viewModelScope.launch {
            repository.deletePartner(partner)
            showToast(if (_language.value == "bn") "সঙ্গী সরানো হয়েছে" else "Partner removed")
        }
    }

    fun saveMemory(memory: Memory) {
        viewModelScope.launch {
            repository.saveMemory(memory)
            showToast(if (_language.value == "bn") "স্মৃতি যুক্ত হয়েছে" else "Memory saved")
        }
    }

    fun deleteMemory(id: String) {
        viewModelScope.launch {
            repository.deleteMemory(id)
        }
    }

    fun addCustomPlace(name: String) {
        viewModelScope.launch {
            repository.addCustomPlace(name)
        }
    }

    fun addCustomActivity(name: String, isSexual: Boolean) {
        viewModelScope.launch {
            repository.addCustomActivity(name, isSexual)
        }
    }

    fun acceptConsent() {
        viewModelScope.launch {
            val current = userProfile.value ?: UserProfile()
            repository.saveProfile(current.copy(isConsentAccepted = true))
            _currentScreen.value = AppScreen.DASHBOARD
        }
    }

    fun updatePasscode(newPasscode: String) {
        viewModelScope.launch {
            val current = userProfile.value ?: UserProfile()
            repository.saveProfile(current.copy(passcodeHash = newPasscode))
            showToast(if (_language.value == "bn") "পাসকোড হালনাগাদ করা হয়েছে" else "Passcode updated")
        }
    }

    fun updatePanicScreenType(type: String) {
        viewModelScope.launch {
            val current = userProfile.value ?: UserProfile()
            repository.saveProfile(current.copy(panicScreenType = type))
        }
    }

    fun showToast(msg: String) {
        _toastMessage.value = msg
    }

    fun clearToast() {
        _toastMessage.value = null
    }

    fun getString(key: String): String {
        return Strings.get(key, _language.value)
    }

    // Helper for calculator decoy in panic mode
    fun onCalcInput(char: String) {
        when (char) {
            "C" -> {
                calcExpression.value = "0"
                calcResult.value = ""
            }
            "=" -> {
                try {
                    val exp = calcExpression.value
                    // Secret escape sequence: if 1234= or passcode= entered, exit panic mode
                    val passcode = userProfile.value?.passcodeHash ?: "1234"
                    if (exp == "1234" || (passcode.isNotEmpty() && exp == passcode)) {
                        _currentScreen.value = AppScreen.DASHBOARD
                        return
                    }
                    // Simple evaluation for decoy
                    val parts = exp.split("+", "-", "*", "/")
                    if (parts.size >= 2) {
                        val num1 = parts[0].toDoubleOrNull() ?: 0.0
                        val num2 = parts[1].toDoubleOrNull() ?: 0.0
                        val res = when {
                            exp.contains("+") -> num1 + num2
                            exp.contains("-") -> num1 - num2
                            exp.contains("*") -> num1 * num2
                            exp.contains("/") -> if (num2 != 0.0) num1 / num2 else 0.0
                            else -> 0.0
                        }
                        calcResult.value = if (res % 1.0 == 0.0) res.toInt().toString() else "%.2f".format(res)
                    }
                } catch (e: Exception) {
                    calcResult.value = "Error"
                }
            }
            else -> {
                if (calcExpression.value == "0") {
                    calcExpression.value = char
                } else {
                    calcExpression.value += char
                }
            }
        }
    }
}
