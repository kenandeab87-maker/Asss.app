package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.model.AccountingEngine
import com.example.data.model.CashChannel
import com.example.data.model.ComputedLedger
import com.example.data.model.CurrencyCode
import com.example.data.model.LedgerEntry
import com.example.data.model.LedgerFilter
import com.example.data.model.OperationTab
import com.example.data.model.TransactionType
import com.example.data.repository.LedgerRepository
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class LedgerViewModel(private val repository: LedgerRepository) : ViewModel() {

    val computedLedger: StateFlow<ComputedLedger> = repository.computedLedger
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = ComputedLedger()
        )

    private val _activeTab = MutableStateFlow(OperationTab.MATCH)
    val activeTab: StateFlow<OperationTab> = _activeTab.asStateFlow()

    private val _activeFilter = MutableStateFlow(LedgerFilter.ALL)
    val activeFilter: StateFlow<LedgerFilter> = _activeFilter.asStateFlow()

    private val _editingEntry = MutableStateFlow<LedgerEntry?>(null)
    val editingEntry: StateFlow<LedgerEntry?> = _editingEntry.asStateFlow()

    private val _pendingDeleteEntry = MutableStateFlow<LedgerEntry?>(null)
    val pendingDeleteEntry: StateFlow<LedgerEntry?> = _pendingDeleteEntry.asStateFlow()

    private val _showClearConfirm = MutableStateFlow(false)
    val showClearConfirm: StateFlow<Boolean> = _showClearConfirm.asStateFlow()

    private val _events = MutableSharedFlow<String>()
    val events = _events.asSharedFlow()

    val filteredEntries: StateFlow<List<LedgerEntry>> = combine(
        computedLedger,
        _activeFilter
    ) { ledger, filter ->
        if (filter == LedgerFilter.ALL) ledger.entriesNewestFirst
        else ledger.entriesNewestFirst.filter { it.type == filter.key }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    fun selectTab(tab: OperationTab) {
        _activeTab.value = tab
    }

    fun selectFilter(filter: LedgerFilter) {
        _activeFilter.value = filter
    }

    fun addMatch(
        currency: CurrencyCode,
        goodsCost: Double,
        actualCash: Double,
        channel: CashChannel,
        note: String
    ) {
        if (goodsCost < 0.0 || actualCash < 0.0) return
        val now = System.currentTimeMillis()
        val diff = actualCash - goodsCost
        val deficit = if (diff < 0.0) -diff else 0.0
        val entry = LedgerEntry(
            createdAt = now,
            displayDate = AccountingEngine.nowDisplayDate(now),
            type = TransactionType.MATCH.key,
            currency = currency.code,
            goodsCost = goodsCost,
            cashDelta = actualCash,
            deficitDelta = deficit,
            channel = channel.rawValue,
            note = note.trim()
        )
        viewModelScope.launch {
            repository.insert(entry)
            _events.emit(
                if (deficit > 0) "تم حفظ المطابقة وتسجيل عجز ${AccountingEngine.formatAmount(deficit, currency)}"
                else "تم حفظ المطابقة بنجاح — رأس المال محفوظ"
            )
        }
    }

    fun addPurchase(
        currency: CurrencyCode,
        amount: Double,
        channel: CashChannel,
        note: String
    ) {
        if (amount <= 0.0) return
        val now = System.currentTimeMillis()
        val entry = LedgerEntry(
            createdAt = now,
            displayDate = AccountingEngine.nowDisplayDate(now),
            type = TransactionType.PURCHASE.key,
            currency = currency.code,
            goodsCost = amount,
            cashDelta = -amount,
            deficitDelta = 0.0,
            channel = channel.rawValue,
            note = note.trim().ifBlank { "شراء بضاعة" }
        )
        viewModelScope.launch {
            repository.insert(entry)
            _events.emit("تم تسجيل شراء بضاعة بقيمة ${AccountingEngine.formatAmount(amount, currency)} (بدون عجز)")
        }
    }

    fun addConvert(
        fromCurrency: CurrencyCode,
        fromChannel: CashChannel,
        toChannel: CashChannel,
        amount: Double,
        rate: Double
    ) {
        if (amount <= 0.0 || rate <= 0.0) return
        val toCurrency = if (fromCurrency == CurrencyCode.SYP) CurrencyCode.USD else CurrencyCode.SYP
        val now = System.currentTimeMillis()
        val entry = LedgerEntry(
            createdAt = now,
            displayDate = AccountingEngine.nowDisplayDate(now),
            type = TransactionType.CONVERT.key,
            currency = "${fromCurrency.code}→${toCurrency.code}",
            goodsCost = 0.0,
            cashDelta = 0.0,
            deficitDelta = 0.0,
            channel = "${fromChannel.rawValue} → ${toChannel.rawValue}",
            note = "",
            convertFromCur = fromCurrency.code,
            convertFromCh = fromChannel.rawValue,
            convertToCh = toChannel.rawValue,
            convertAmount = amount,
            convertRate = rate
        )
        viewModelScope.launch {
            repository.insert(entry)
            _events.emit("تم تنفيذ التحويل بين الصناديق بدون تأثير على العجز")
        }
    }

    fun addExpense(
        currency: CurrencyCode,
        amount: Double,
        channel: CashChannel,
        note: String
    ) {
        if (amount <= 0.0 || note.isBlank()) return
        val now = System.currentTimeMillis()
        val entry = LedgerEntry(
            createdAt = now,
            displayDate = AccountingEngine.nowDisplayDate(now),
            type = TransactionType.EXPENSE.key,
            currency = currency.code,
            goodsCost = 0.0,
            cashDelta = -amount,
            deficitDelta = amount,
            channel = channel.rawValue,
            note = note.trim()
        )
        viewModelScope.launch {
            repository.insert(entry)
            _events.emit("تم تسجيل المصروف وإضافة ${AccountingEngine.formatAmount(amount, currency)} للعجز")
        }
    }

    fun addRepay(
        currency: CurrencyCode,
        amount: Double,
        channel: CashChannel,
        note: String
    ) {
        if (amount <= 0.0) return
        val now = System.currentTimeMillis()
        val entry = LedgerEntry(
            createdAt = now,
            displayDate = AccountingEngine.nowDisplayDate(now),
            type = TransactionType.REPAY.key,
            currency = currency.code,
            goodsCost = 0.0,
            cashDelta = amount,
            deficitDelta = -amount,
            channel = channel.rawValue,
            note = note.trim().ifBlank { "تعويض عجز من الأرباح" }
        )
        viewModelScope.launch {
            repository.insert(entry)
            _events.emit("تم تسجيل تعويض العجز بقيمة ${AccountingEngine.formatAmount(amount, currency)}")
        }
    }

    fun openEdit(entry: LedgerEntry) {
        _editingEntry.value = entry
    }

    fun dismissEdit() {
        _editingEntry.value = null
    }

    fun saveEdit(updated: LedgerEntry) {
        viewModelScope.launch {
            repository.update(updated)
            _editingEntry.value = null
            _events.emit("تم حفظ التعديل وإعادة احتساب الأرصدة")
        }
    }

    fun requestDelete(entry: LedgerEntry) {
        _pendingDeleteEntry.value = entry
    }

    fun dismissDelete() {
        _pendingDeleteEntry.value = null
    }

    fun confirmDelete() {
        val target = _pendingDeleteEntry.value ?: return
        viewModelScope.launch {
            repository.deleteById(target.id)
            _pendingDeleteEntry.value = null
            _events.emit("تم حذف الحركة وإعادة احتساب الأرصدة")
        }
    }

    fun requestClearAll() {
        _showClearConfirm.value = true
    }

    fun dismissClearAll() {
        _showClearConfirm.value = false
    }

    fun confirmClearAll() {
        viewModelScope.launch {
            repository.clearAll()
            _showClearConfirm.value = false
            _events.emit("تم تصفير السجل بالكامل")
        }
    }

    fun buildExportJson(): String = AccountingEngine.exportToJson(computedLedger.value)

    fun importJsonString(rawJson: String) {
        viewModelScope.launch {
            try {
                val parsed = AccountingEngine.importFromJson(rawJson)
                repository.replaceAllFromImport(parsed)
                _events.emit("تم استيراد ${parsed.size} حركة بنجاح")
            } catch (e: Exception) {
                _events.emit("فشل استيراد الملف: ${e.localizedMessage ?: "صيغة JSON غير صالحة"}")
            }
        }
    }

    fun notifyMessage(msg: String) {
        viewModelScope.launch { _events.emit(msg) }
    }

    companion object {
        fun provideFactory(repository: LedgerRepository): ViewModelProvider.Factory =
            viewModelFactory {
                initializer { LedgerViewModel(repository) }
            }
    }
}
