package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.PackPackRepository
import com.example.data.local.TradeRecordEntity
import com.example.data.local.WalletProfileEntity
import com.example.data.local.WalletTransactionEntity
import com.example.domain.ActiveTrade
import com.example.domain.CandleStick
import com.example.domain.MarketAsset
import com.example.domain.MarketSimulator
import com.example.domain.PaymentMethod
import com.example.domain.TradeDirection
import com.example.domain.currentMonthKeyAndNameBn
import com.example.domain.formatUsd
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

data class TradeResultBanner(
    val record: TradeRecordEntity
)

class PackPackViewModel(
    private val repository: PackPackRepository
) : ViewModel() {

    private val simulator = MarketSimulator(viewModelScope)

    val profile: StateFlow<WalletProfileEntity?> = repository.profileFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val trades: StateFlow<List<TradeRecordEntity>> = repository.tradesFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val transactions: StateFlow<List<WalletTransactionEntity>> = repository.transactionsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val candlesByAsset: StateFlow<Map<MarketAsset, List<CandleStick>>> = simulator.candlesByAsset

    private val _selectedAsset = MutableStateFlow(MarketAsset.GOLD)
    val selectedAsset: StateFlow<MarketAsset> = _selectedAsset.asStateFlow()

    private val _selectedStakeUsd = MutableStateFlow(25.0)
    val selectedStakeUsd: StateFlow<Double> = _selectedStakeUsd.asStateFlow()

    private val _selectedDurationSec = MutableStateFlow(15)
    val selectedDurationSec: StateFlow<Int> = _selectedDurationSec.asStateFlow()

    private val _activeTrade = MutableStateFlow<ActiveTrade?>(null)
    val activeTrade: StateFlow<ActiveTrade?> = _activeTrade.asStateFlow()

    private val _lastResultBanner = MutableStateFlow<TradeResultBanner?>(null)
    val lastResultBanner: StateFlow<TradeResultBanner?> = _lastResultBanner.asStateFlow()

    private val _snackbarEvents = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val snackbarEvents: SharedFlow<String> = _snackbarEvents.asSharedFlow()

    private var tradeTimerJob: Job? = null

    init {
        viewModelScope.launch {
            repository.ensureInitialized()
        }
    }

    fun selectAsset(asset: MarketAsset) {
        if (_activeTrade.value != null) {
            _snackbarEvents.tryEmit("চলমান রাউন্ড শেষ হলে মার্কেট পরিবর্তন করুন")
            return
        }
        _selectedAsset.value = asset
    }

    fun selectStake(amount: Double) {
        _selectedStakeUsd.value = amount.coerceIn(10.0, 1000.0)
    }

    fun selectDuration(seconds: Int) {
        if (_activeTrade.value == null) {
            _selectedDurationSec.value = seconds
        }
    }

    fun dismissResultBanner() {
        _lastResultBanner.value = null
    }

    fun startTrade(direction: TradeDirection) {
        if (_activeTrade.value != null) {
            _snackbarEvents.tryEmit("একটি রাউন্ড ইতিমধ্যেই চলছে")
            return
        }
        val currentProfile = profile.value ?: return
        val stake = _selectedStakeUsd.value
        if (stake < 10.0 || stake > 1000.0) {
            _snackbarEvents.tryEmit("সর্বনিম্ন $10 থেকে সর্বোচ্চ $1000 পর্যন্ত ট্রেড করা যাবে")
            return
        }
        if (currentProfile.balanceUsd < stake) {
            _snackbarEvents.tryEmit("পর্যাপ্ত ডেমো ব্যালেন্স নেই! ওয়ালেট থেকে ডেমো ডলার রিফিল বা ডিপোজিট করুন")
            return
        }

        val asset = _selectedAsset.value
        val currentPrice = candlesByAsset.value[asset]?.lastOrNull()?.close ?: asset.basePrice
        val duration = _selectedDurationSec.value

        _lastResultBanner.value = null
        _activeTrade.value = ActiveTrade(
            asset = asset,
            direction = direction,
            stakeUsd = stake,
            entryPrice = currentPrice,
            totalSeconds = duration,
            remainingSeconds = duration
        )

        tradeTimerJob?.cancel()
        tradeTimerJob = viewModelScope.launch {
            var remaining = duration
            while (remaining > 0 && isActive) {
                delay(1000L)
                remaining--
                val currentActive = _activeTrade.value
                if (currentActive != null) {
                    _activeTrade.value = currentActive.copy(remainingSeconds = remaining)
                }
            }
            val finishedTrade = _activeTrade.value ?: return@launch
            val exitPrice = candlesByAsset.value[finishedTrade.asset]?.lastOrNull()?.close
                ?: finishedTrade.entryPrice
            val settled = repository.settleTrade(
                assetId = finishedTrade.asset.id,
                assetNameBn = finishedTrade.asset.nameBn,
                direction = finishedTrade.direction.code,
                stakeUsd = finishedTrade.stakeUsd,
                entryPrice = finishedTrade.entryPrice,
                exitPrice = exitPrice,
                durationSeconds = finishedTrade.totalSeconds
            )
            _activeTrade.value = null
            _lastResultBanner.value = TradeResultBanner(settled)
        }
    }

    fun refillDemoBalance(amountUsd: Double) {
        viewModelScope.launch {
            repository.refillDemoBalance(amountUsd)
                .onSuccess { newBal ->
                    _snackbarEvents.emit("ডেমো ব্যালেন্স ${newBal.formatUsd()} সেট করা হয়েছে")
                }
                .onFailure {
                    _snackbarEvents.emit(it.message ?: "ত্রুটি হয়েছে")
                }
        }
    }

    fun updatePaymentSettings(method: PaymentMethod, phone: String, transferMode: String, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            repository.updatePaymentSettings(method.code, phone, transferMode)
                .onSuccess {
                    val modeText = if (transferMode == "CASH_OUT") "ক্যাশ আউট" else "সেন্ড মানি"
                    _snackbarEvents.emit("${method.nameBn} সেটিংস সেভ হয়েছে ($phone • $modeText)")
                    onDone()
                }
                .onFailure {
                    _snackbarEvents.emit(it.message ?: "নম্বর সেভ করা যায়নি")
                }
        }
    }

    fun depositDemo(
        method: PaymentMethod,
        amountUsd: Double,
        phone: String,
        transferMode: String,
        onDone: (String) -> Unit
    ) {
        viewModelScope.launch {
            repository.depositDemo(method.code, amountUsd, phone, transferMode)
                .onSuccess { trxId ->
                    _snackbarEvents.emit("${method.nameBn} ডেমো ডিপোজিট সফল (+${amountUsd.formatUsd()})")
                    onDone(trxId)
                }
                .onFailure {
                    _snackbarEvents.emit(it.message ?: "ডিপোজিট ব্যর্থ হয়েছে")
                }
        }
    }

    fun withdrawDemo(
        method: PaymentMethod,
        amountUsd: Double,
        phone: String,
        transferMode: String,
        onDone: (String) -> Unit
    ) {
        viewModelScope.launch {
            repository.withdrawDemo(method.code, amountUsd, phone, transferMode)
                .onSuccess { trxId ->
                    _snackbarEvents.emit("${method.nameBn} ডেমো উইথড্র সফল (-${amountUsd.formatUsd()})")
                    onDone(trxId)
                }
                .onFailure {
                    _snackbarEvents.emit(it.message ?: "উইথড্র ব্যর্থ হয়েছে")
                }
        }
    }

    fun claimMonthlyBonus() {
        viewModelScope.launch {
            val (monthKey, monthNameBn) = currentMonthKeyAndNameBn()
            repository.claimMonthlyBonus(monthKey, monthNameBn)
                .onSuccess { bonus ->
                    _snackbarEvents.emit("$monthNameBn বোনাস +${bonus.formatUsd()} যুক্ত হয়েছে!")
                }
                .onFailure {
                    _snackbarEvents.emit(it.message ?: "বোনাস সংগ্রহ করা যায়নি")
                }
        }
    }

    fun applyReferralCode(code: String, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            repository.applyReferralCode(code)
                .onSuccess { bonus ->
                    _snackbarEvents.emit("রেফারেল কোড সফল! +${bonus.formatUsd()} বোনাস যুক্ত হয়েছে")
                    onSuccess()
                }
                .onFailure {
                    _snackbarEvents.emit(it.message ?: "কোড গ্রহণযোগ্য নয়")
                }
        }
    }

    fun simulateReferralPartner() {
        viewModelScope.launch {
            repository.recordReferralCommission("ডেমো বন্ধু")
                .onSuccess { comm ->
                    _snackbarEvents.emit("রেফারেল কমিশন +${comm.formatUsd()} ওয়ালেটে যোগ হয়েছে!")
                }
        }
    }

    companion object {
        fun provideFactory(repository: PackPackRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return PackPackViewModel(repository) as T
                }
            }
    }
}
