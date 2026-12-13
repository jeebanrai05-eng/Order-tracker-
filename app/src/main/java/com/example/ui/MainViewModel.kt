package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppDatabase
import com.example.data.AuthRepository
import com.example.data.AuthUiState
import com.example.data.OrderDayEntity
import com.example.data.OrderRepository
import com.example.data.PreferencesManager
import com.example.data.UserSettings
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import com.example.data.update.DownloadStatus
import com.example.data.update.UpdateCheckResult
import com.example.data.update.UpdateManager
import com.example.data.update.UpdateManifest
import com.example.data.CurrencyRegistry
import com.example.data.CountryCurrency
import com.example.ui.components.MONTH_NAMES
import kotlinx.coroutines.ExperimentalCoroutinesApi
import java.util.Calendar

enum class NavigationTab {
  ORDERS,
  CHART,
  SETTINGS
}

data class MonthlySummary(
  val totalOrders: Int = 0,
  val totalTips: Double = 0.0,
  val totalGas: Double = 0.0,
  val netProfit: Double = 0.0,
  val commissionEarned: Double = 0.0,
  val targetOrders: Int = 400,
  val completedOrders: Int = 0,
  val remainingOrders: Int = 400,
  val targetProgress: Float = 0f,
  val daysHittingGoal: Int = 0,
  val totalDaysWithData: Int = 0,
  val bestDay: Int = 0,
  val bestDayOrders: Int = 0
)

data class MonthComparisonState(
  val currentMonthName: String = "",
  val previousMonthName: String = "",
  val currentOrders: Int = 0,
  val previousOrders: Int = 0,
  val ordersDelta: Int = 0,
  val ordersPercentDelta: Int = 0,
  val paceDayCutoff: Int = 1,
  val currentMtdOrders: Int = 0,
  val previousMtdOrders: Int = 0,
  val mtdOrdersDelta: Int = 0,
  val currentNetProfit: Double = 0.0,
  val previousNetProfit: Double = 0.0,
  val profitDelta: Double = 0.0,
  val todayDay: Int = 1,
  val todayOrders: Int = 0,
  val prevSameDayOrders: Int = 0,
  val todayDelta: Int = 0,
  val currentActiveDays: Int = 0,
  val previousActiveDays: Int = 0,
  val currentBestDay: Int = 0,
  val currentBestOrders: Int = 0,
  val previousBestDay: Int = 0,
  val previousBestOrders: Int = 0,
  val daysBeatingLastMonth: Int = 0,
  val isViewingCurrentMonth: Boolean = true,
  val motivationHeadline: String = ""
)

enum class DaySaveStatus {
  IDLE,
  SAVING,
  SAVED_LOCAL,
  SAVED_CLOUD
}

data class SmartInsightState(
  val activeStreakDays: Int = 0,
  val avgOrdersPerActiveDay: Float = 0f,
  val projectedMonthOrders: Int = 0,
  val projectedMonthProfit: Double = 0.0,
  val todayEarnings: Double = 0.0,
  val daysElapsedInMonth: Int = 1,
  val totalDaysInMonth: Int = 30
)

data class MonthEndingIntroData(
  val endedYear: Int,
  val endedMonth: Int,
  val endedMonthName: String,
  val nextYear: Int,
  val nextMonth: Int,
  val nextMonthName: String,
  val endedSummary: MonthlySummary,
  val priorSummary: MonthlySummary,
  val currency: String,
  val dailyTargetPace: Float,
  val isAutomaticRollover: Boolean
)

@OptIn(ExperimentalCoroutinesApi::class)
class MainViewModel(application: Application) : AndroidViewModel(application) {
  private val database = AppDatabase.getDatabase(application)
  private val orderRepository = OrderRepository(database.orderDao())
  private val preferencesManager = PreferencesManager(application)
  private val authRepository = AuthRepository()

  val settings: StateFlow<UserSettings> = preferencesManager.settingsFlow
  val authState: StateFlow<AuthUiState> = authRepository.authState

  private val _currentTab = MutableStateFlow(NavigationTab.ORDERS)
  val currentTab: StateFlow<NavigationTab> = _currentTab.asStateFlow()

  private val initialCal = Calendar.getInstance()

  private val _todayYear = MutableStateFlow(initialCal.get(Calendar.YEAR))
  val todayYear: StateFlow<Int> = _todayYear.asStateFlow()

  private val _todayMonth = MutableStateFlow(initialCal.get(Calendar.MONTH) + 1)
  val todayMonth: StateFlow<Int> = _todayMonth.asStateFlow()

  private val _todayDay = MutableStateFlow(initialCal.get(Calendar.DAY_OF_MONTH))
  val todayDay: StateFlow<Int> = _todayDay.asStateFlow()

  // Automatically detected present Year and Month
  private val _selectedYear = MutableStateFlow(initialCal.get(Calendar.YEAR))
  val selectedYear: StateFlow<Int> = _selectedYear.asStateFlow()

  private val _selectedMonth = MutableStateFlow(initialCal.get(Calendar.MONTH) + 1)
  val selectedMonth: StateFlow<Int> = _selectedMonth.asStateFlow()

  fun refreshCurrentDateIfChanged(snapToTodayIfDateChanged: Boolean = true) {
    val now = Calendar.getInstance()
    val newY = now.get(Calendar.YEAR)
    val newM = now.get(Calendar.MONTH) + 1
    val newD = now.get(Calendar.DAY_OF_MONTH)
    val dateChanged = newY != _todayYear.value || newM != _todayMonth.value || newD != _todayDay.value
    _todayYear.value = newY
    _todayMonth.value = newM
    _todayDay.value = newD
    if (dateChanged && snapToTodayIfDateChanged) {
      _selectedYear.value = newY
      _selectedMonth.value = newM
    }
    checkAndTriggerMonthRolloverIntro(newY, newM)
  }

  private val _selectedMetric = MutableStateFlow("Daily Orders")
  val selectedMetric: StateFlow<String> = _selectedMetric.asStateFlow()

  private val _snackbarMessage = MutableSharedFlow<String>()
  val snackbarMessage: SharedFlow<String> = _snackbarMessage.asSharedFlow()

  fun showSnackbar(message: String) {
    viewModelScope.launch {
      _snackbarMessage.emit(message)
    }
  }

  private val _isSyncing = MutableStateFlow(false)
  val isSyncing: StateFlow<Boolean> = _isSyncing.asStateFlow()

  private val _editingDay = MutableStateFlow<Int?>(null)
  val editingDay: StateFlow<Int?> = _editingDay.asStateFlow()

  private val _daySaveStatus = MutableStateFlow(DaySaveStatus.IDLE)
  val daySaveStatus: StateFlow<DaySaveStatus> = _daySaveStatus.asStateFlow()

  fun resetDaySaveStatus() {
    _daySaveStatus.value = DaySaveStatus.IDLE
  }

  private val _authError = MutableStateFlow<String?>(null)
  val authError: StateFlow<String?> = _authError.asStateFlow()

  fun clearAuthError() {
    _authError.value = null
  }

  fun setEditingDay(day: Int?) {
    _editingDay.value = day
  }

  val updateManager = UpdateManager(application)

  private val _updateCheckResult = MutableStateFlow<UpdateCheckResult?>(null)
  val updateCheckResult: StateFlow<UpdateCheckResult?> = _updateCheckResult.asStateFlow()

  private val _downloadStatus = MutableStateFlow<DownloadStatus>(DownloadStatus.Idle)
  val downloadStatus: StateFlow<DownloadStatus> = _downloadStatus.asStateFlow()

  private val _isCheckingUpdate = MutableStateFlow(false)
  val isCheckingUpdate: StateFlow<Boolean> = _isCheckingUpdate.asStateFlow()

  private val _showUpdateCenterModal = MutableStateFlow(false)
  val showUpdateCenterModal: StateFlow<Boolean> = _showUpdateCenterModal.asStateFlow()

  fun openUpdateCenter() {
    _showUpdateCenterModal.value = true
    checkForUpdates()
  }

  fun dismissUpdateCenter() {
    _showUpdateCenterModal.value = false
    _updateCheckResult.value = null
    _downloadStatus.value = DownloadStatus.Idle
  }

  private val _monthEndingIntroData = MutableStateFlow<MonthEndingIntroData?>(null)
  val monthEndingIntroData: StateFlow<MonthEndingIntroData?> = _monthEndingIntroData.asStateFlow()

  private var rolloverCheckedThisSession = false

  private fun checkAndTriggerMonthRolloverIntro(currentYear: Int, currentMonth: Int) {
    if (rolloverCheckedThisSession) return
    rolloverCheckedThisSession = true
    val currentYm = String.format("%04d-%02d", currentYear, currentMonth)
    val lastSeenYm = preferencesManager.getLastSeenYearMonth()
    if (lastSeenYm == null) {
      preferencesManager.setLastSeenYearMonth(currentYm)
      return
    }
    if (lastSeenYm < currentYm) {
      // Calendar month rolled over -> show full-screen ending wrap for previous month & welcome new month!
      val (endedY, endedM) = previousYearMonthOf(currentYear, currentMonth)
      viewModelScope.launch {
        buildAndShowIntro(
          endedYear = endedY,
          endedMonth = endedM,
          nextYear = currentYear,
          nextMonth = currentMonth,
          isAutomatic = true
        )
      }
    }
  }

  fun launchMonthEndingIntro(
    endedYear: Int? = null,
    endedMonth: Int? = null
  ) {
    val targetEndedY: Int
    val targetEndedM: Int
    val targetNextY: Int
    val targetNextM: Int

    if (endedYear != null && endedMonth != null) {
      targetEndedY = endedYear
      targetEndedM = endedMonth
      val nextPair = nextYearMonthOf(endedYear, endedMonth)
      targetNextY = nextPair.first
      targetNextM = nextPair.second
    } else {
      // Default: wrap the previous month leading into the currently selected month
      val selY = _selectedYear.value
      val selM = _selectedMonth.value
      val prevPair = previousYearMonthOf(selY, selM)
      targetEndedY = prevPair.first
      targetEndedM = prevPair.second
      targetNextY = selY
      targetNextM = selM
    }

    viewModelScope.launch {
      buildAndShowIntro(
        endedYear = targetEndedY,
        endedMonth = targetEndedM,
        nextYear = targetNextY,
        nextMonth = targetNextM,
        isAutomatic = false
      )
    }
  }

  fun dismissMonthEndingIntro(switchToNextMonth: Boolean = true) {
    val intro = _monthEndingIntroData.value
    _monthEndingIntroData.value = null
    val now = Calendar.getInstance()
    preferencesManager.setLastSeenYearMonth(
      String.format("%04d-%02d", now.get(Calendar.YEAR), now.get(Calendar.MONTH) + 1)
    )
    if (switchToNextMonth && intro != null) {
      _selectedYear.value = intro.nextYear
      _selectedMonth.value = intro.nextMonth
    }
  }

  private suspend fun buildAndShowIntro(
    endedYear: Int,
    endedMonth: Int,
    nextYear: Int,
    nextMonth: Int,
    isAutomatic: Boolean
  ) {
    val userSettings = settings.value
    val endedOrders = orderRepository.getOrdersForMonthSnapshot(endedYear, endedMonth)
    val (priorY, priorM) = previousYearMonthOf(endedYear, endedMonth)
    val priorOrders = orderRepository.getOrdersForMonthSnapshot(priorY, priorM)

    val endedSummary = computeMonthlySummary(endedOrders, userSettings)
    val priorSummary = computeMonthlySummary(priorOrders, userSettings)

    val nextCal = Calendar.getInstance().apply {
      set(Calendar.YEAR, nextYear)
      set(Calendar.MONTH, nextMonth - 1)
      set(Calendar.DAY_OF_MONTH, 1)
    }
    val nextDaysCount = nextCal.getActualMaximum(Calendar.DAY_OF_MONTH).coerceAtLeast(1)
    val target = if (userSettings.targetOrders > 0) userSettings.targetOrders else 400
    val dailyPace = target.toFloat() / nextDaysCount.toFloat()

    _monthEndingIntroData.value = MonthEndingIntroData(
      endedYear = endedYear,
      endedMonth = endedMonth,
      endedMonthName = MONTH_NAMES.getOrElse(endedMonth - 1) { "Previous" },
      nextYear = nextYear,
      nextMonth = nextMonth,
      nextMonthName = MONTH_NAMES.getOrElse(nextMonth - 1) { "Next" },
      endedSummary = endedSummary,
      priorSummary = priorSummary,
      currency = userSettings.currency,
      dailyTargetPace = dailyPace,
      isAutomaticRollover = isAutomatic
    )
  }

  private fun previousYearMonthOf(year: Int, month: Int): Pair<Int, Int> {
    return if (month <= 1) Pair(year - 1, 12) else Pair(year, month - 1)
  }

  private fun nextYearMonthOf(year: Int, month: Int): Pair<Int, Int> {
    return if (month >= 12) Pair(year + 1, 1) else Pair(year, month + 1)
  }

  private val _showThemeStudio = MutableStateFlow(false)
  val showThemeStudio: StateFlow<Boolean> = _showThemeStudio.asStateFlow()

  fun openThemeStudio() { _showThemeStudio.value = true }
  fun closeThemeStudio() { _showThemeStudio.value = false }

  fun updateDutyEndReminder(enabled: Boolean, hour: Int, minute: Int) {
    preferencesManager.updateDutyEndReminder(enabled, hour, minute)
    if (enabled) {
      com.example.notification.DutyReminderManager.scheduleReminder(getApplication(), hour, minute)
    } else {
      com.example.notification.DutyReminderManager.cancelReminder(getApplication())
    }
  }

  fun triggerTestDutyReminder() {
    com.example.notification.DutyReminderManager.triggerTestNotification(getApplication())
  }

  fun triggerTestUpdateNotification() {
    com.example.notification.AppUpdateNotificationManager.triggerTestUpdateNotification(getApplication())
  }

  init {
    val initialSettings = preferencesManager.loadSettings()
    if (initialSettings.dutyEndReminderEnabled) {
      com.example.notification.DutyReminderManager.scheduleReminder(
        application,
        initialSettings.dutyEndHour,
        initialSettings.dutyEndMinute
      )
    }

    viewModelScope.launch {
      checkAndTriggerMonthRolloverIntro(
        initialCal.get(Calendar.YEAR),
        initialCal.get(Calendar.MONTH) + 1
      )
    }

    viewModelScope.launch {
      kotlinx.coroutines.delay(2500)
      try {
        val result = updateManager.checkUpdate()
        if (result is UpdateCheckResult.UpdateAvailable) {
          _updateCheckResult.value = result
          com.example.notification.AppUpdateNotificationManager.showUpdateAvailableNotification(
            context = getApplication(),
            versionName = result.manifest.versionName,
            versionCode = result.manifest.versionCode,
            releaseNotes = result.manifest.releaseNotes
          )
        }
      } catch (_: Exception) {}
    }
  }

  // Flow of orders for the selected year and month
  val ordersList: StateFlow<List<OrderDayEntity>> = combine(_selectedYear, _selectedMonth) { year, month ->
    Pair(year, month)
  }.flatMapLatest { (year, month) ->
    orderRepository.getOrdersForMonth(year, month)
  }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  // Flow of orders for the previous month relative to (selectedYear, selectedMonth)
  val previousMonthOrdersList: StateFlow<List<OrderDayEntity>> = combine(_selectedYear, _selectedMonth) { year, month ->
    previousYearMonthOf(year, month)
  }.flatMapLatest { (prevYear, prevMonth) ->
    orderRepository.getOrdersForMonth(prevYear, prevMonth)
  }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  // Map of dayOfMonth -> OrderDayEntity
  val ordersMap: StateFlow<Map<Int, OrderDayEntity>> = ordersList.combine(_selectedMonth) { list, _ ->
    list.associateBy { it.day }
  }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyMap())

  // Map of dayOfMonth -> OrderDayEntity for Previous Month (for day-by-day comparison)
  val previousMonthOrdersMap: StateFlow<Map<Int, OrderDayEntity>> = previousMonthOrdersList.combine(_selectedMonth) { list, _ ->
    list.associateBy { it.day }
  }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyMap())

  // Summary computations
  val monthlySummary: StateFlow<MonthlySummary> = combine(ordersList, settings) { orders, userSettings ->
    computeMonthlySummary(orders, userSettings)
  }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), MonthlySummary())

  val previousMonthSummary: StateFlow<MonthlySummary> = combine(previousMonthOrdersList, settings) { orders, userSettings ->
    computeMonthlySummary(orders, userSettings)
  }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), MonthlySummary())

  // Live Month-Over-Month + Day-by-Day Comparison State
  val monthComparison: StateFlow<MonthComparisonState> = combine(
    ordersList,
    previousMonthOrdersList,
    settings,
    _selectedYear,
    _selectedMonth
  ) { currOrders, prevOrders, userSettings, selYear, selMonth ->
    val currSum = computeMonthlySummary(currOrders, userSettings)
    val prevSum = computeMonthlySummary(prevOrders, userSettings)

    val (_, prevM) = previousYearMonthOf(selYear, selMonth)
    val currMonthName = MONTH_NAMES.getOrElse(selMonth - 1) { "Current" }
    val prevMonthName = MONTH_NAMES.getOrElse(prevM - 1) { "Previous" }

    val nowCal = Calendar.getInstance()
    val nowY = nowCal.get(Calendar.YEAR)
    val nowM = nowCal.get(Calendar.MONTH) + 1
    val nowD = nowCal.get(Calendar.DAY_OF_MONTH)
    val isCurrent = (selYear == nowY && selMonth == nowM)

    val paceCutoff = if (isCurrent) nowD else 31
    val currMtd = currOrders.filter { it.day <= paceCutoff }.sumOf { it.orders }
    val prevMtd = prevOrders.filter { it.day <= paceCutoff }.sumOf { it.orders }
    val mtdDelta = currMtd - prevMtd

    val totalDelta = currSum.totalOrders - prevSum.totalOrders
    val pctDelta = if (prevSum.totalOrders > 0) {
      ((totalDelta.toFloat() / prevSum.totalOrders.toFloat()) * 100f).toInt()
    } else if (currSum.totalOrders > 0) 100 else 0

    val currByDay = currOrders.associateBy { it.day }
    val prevByDay = prevOrders.associateBy { it.day }

    val activeDayForCompare = if (isCurrent) nowD else (currOrders.maxOfOrNull { it.day } ?: 1)
    val todayOrd = currByDay[activeDayForCompare]?.orders ?: 0
    val prevSameDayOrd = prevByDay[activeDayForCompare]?.orders ?: 0
    val todayDelta = todayOrd - prevSameDayOrd

    val daysBeating = (1..31).count { d ->
      val c = currByDay[d]?.orders ?: 0
      val p = prevByDay[d]?.orders ?: 0
      c > 0 && c > p
    }

    val headline = when {
      isCurrent && todayOrd == 0 && prevSameDayOrd > 0 ->
        "Beat $prevMonthName Day $activeDayForCompare's $prevSameDayOrd orders today!"
      isCurrent && todayDelta > 0 ->
        "On fire! +$todayDelta more than $prevMonthName Day $activeDayForCompare!"
      isCurrent && todayDelta < 0 ->
        "Just ${kotlin.math.abs(todayDelta) + 1} more orders today to overtake $prevMonthName!"
      mtdDelta > 0 ->
        "Leading $prevMonthName pace by +$mtdDelta orders!"
      mtdDelta < 0 ->
        "${kotlin.math.abs(mtdDelta)} orders behind $prevMonthName pace — push hard!"
      currSum.totalOrders > 0 ->
        "Neck & neck with $prevMonthName! Every order counts."
      else ->
        "Log today's orders to start your live win streak!"
    }

    MonthComparisonState(
      currentMonthName = currMonthName,
      previousMonthName = prevMonthName,
      currentOrders = currSum.totalOrders,
      previousOrders = prevSum.totalOrders,
      ordersDelta = totalDelta,
      ordersPercentDelta = pctDelta,
      paceDayCutoff = paceCutoff,
      currentMtdOrders = currMtd,
      previousMtdOrders = prevMtd,
      mtdOrdersDelta = mtdDelta,
      currentNetProfit = currSum.netProfit,
      previousNetProfit = prevSum.netProfit,
      profitDelta = currSum.netProfit - prevSum.netProfit,
      todayDay = activeDayForCompare,
      todayOrders = todayOrd,
      prevSameDayOrders = prevSameDayOrd,
      todayDelta = todayDelta,
      currentActiveDays = currSum.totalDaysWithData,
      previousActiveDays = prevSum.totalDaysWithData,
      currentBestDay = currSum.bestDay,
      currentBestOrders = currSum.bestDayOrders,
      previousBestDay = prevSum.bestDay,
      previousBestOrders = prevSum.bestDayOrders,
      daysBeatingLastMonth = daysBeating,
      isViewingCurrentMonth = isCurrent,
      motivationHeadline = headline
    )
  }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), MonthComparisonState())

  // Smart Pace, Streak & End-of-Month Earnings Projection
  val smartInsight: StateFlow<SmartInsightState> = combine(
    ordersList,
    settings,
    _selectedYear,
    _selectedMonth
  ) { orders, userSettings, selYear, selMonth ->
    val cal = Calendar.getInstance().apply {
      set(Calendar.YEAR, selYear)
      set(Calendar.MONTH, selMonth - 1)
      set(Calendar.DAY_OF_MONTH, 1)
    }
    val totalDays = cal.getActualMaximum(Calendar.DAY_OF_MONTH).coerceAtLeast(28)
    val nowCal = Calendar.getInstance()
    val isCurrentMonth = (selYear == nowCal.get(Calendar.YEAR) && selMonth == nowCal.get(Calendar.MONTH) + 1)
    val todayD = nowCal.get(Calendar.DAY_OF_MONTH)
    val elapsedDays = if (isCurrentMonth) todayD.coerceIn(1, totalDays) else totalDays

    val byDay = orders.associateBy { it.day }
    val anchorDay = if (isCurrentMonth) {
      if ((byDay[todayD]?.orders ?: 0) > 0) todayD else (todayD - 1).coerceAtLeast(1)
    } else {
      orders.filter { it.orders > 0 }.maxOfOrNull { it.day } ?: 1
    }
    var streak = 0
    var d = anchorDay
    while (d >= 1 && (byDay[d]?.orders ?: 0) > 0) {
      streak++
      d--
    }

    val activeOrderDays = orders.count { it.orders > 0 }
    val totalOrders = orders.sumOf { it.orders }
    val avgPerActiveDay = if (activeOrderDays > 0) totalOrders.toFloat() / activeOrderDays.toFloat() else 0f

    val projectedOrders = if (isCurrentMonth && elapsedDays > 0 && totalOrders > 0) {
      ((totalOrders.toDouble() / elapsedDays.toDouble()) * totalDays.toDouble()).toInt()
    } else {
      totalOrders
    }

    val target = if (userSettings.targetOrders > 0) userSettings.targetOrders else 400
    val projNormal = projectedOrders.coerceAtMost(target)
    val projExtra = (projectedOrders - target).coerceAtLeast(0)
    val projCommission = (projNormal * userSettings.normalComm) + (projExtra * userSettings.extraComm)
    val avgNetTipsPerOrderDay = if (activeOrderDays > 0) {
      (orders.sumOf { it.tip } - orders.sumOf { it.gas }) / elapsedDays.toDouble()
    } else {
      0.0
    }
    val projectedTipsGas = if (isCurrentMonth) avgNetTipsPerOrderDay * totalDays else (orders.sumOf { it.tip } - orders.sumOf { it.gas })
    val projectedProfit = userSettings.baseSalary + projCommission + projectedTipsGas

    val todayRec = byDay[if (isCurrentMonth) todayD else anchorDay]
    val todayEarnings = if (todayRec != null) {
      (todayRec.orders * userSettings.normalComm) + todayRec.tip - todayRec.gas
    } else 0.0

    SmartInsightState(
      activeStreakDays = streak,
      avgOrdersPerActiveDay = avgPerActiveDay,
      projectedMonthOrders = projectedOrders,
      projectedMonthProfit = projectedProfit,
      todayEarnings = todayEarnings,
      daysElapsedInMonth = elapsedDays,
      totalDaysInMonth = totalDays
    )
  }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), SmartInsightState())

  private fun computeMonthlySummary(orders: List<OrderDayEntity>, userSettings: UserSettings): MonthlySummary {
    val totalOrders = orders.sumOf { it.orders }
    val totalTips = orders.sumOf { it.tip }
    val totalGas = orders.sumOf { it.gas }

    val normalTarget = if (userSettings.targetOrders > 0) userSettings.targetOrders else 400
    val normalOrders = totalOrders.coerceAtMost(normalTarget)
    val extraOrders = (totalOrders - normalTarget).coerceAtLeast(0)

    val commission = (normalOrders * userSettings.normalComm) + (extraOrders * userSettings.extraComm)
    val netProfit = userSettings.baseSalary + commission + totalTips - totalGas

    val remaining = (normalTarget - totalOrders).coerceAtLeast(0)
    val progress = (totalOrders.toFloat() / normalTarget.toFloat()).coerceIn(0f, 1f)

    val daysWithData = orders.count { it.orders > 0 || it.tip > 0.0 || it.gas > 0.0 }
    val daysHitGoal = orders.count {
      val dayEarnings = (it.orders * userSettings.normalComm) + it.tip - it.gas
      userSettings.dailyEarningsGoal > 0 && dayEarnings >= userSettings.dailyEarningsGoal
    }
    val bestEntity = orders.maxByOrNull { it.orders }

    return MonthlySummary(
      totalOrders = totalOrders,
      totalTips = totalTips,
      totalGas = totalGas,
      netProfit = netProfit,
      commissionEarned = commission,
      targetOrders = normalTarget,
      completedOrders = totalOrders,
      remainingOrders = remaining,
      targetProgress = progress,
      daysHittingGoal = daysHitGoal,
      totalDaysWithData = daysWithData,
      bestDay = bestEntity?.day ?: 0,
      bestDayOrders = bestEntity?.orders ?: 0
    )
  }

  fun setTab(tab: NavigationTab) {
    _currentTab.value = tab
  }

  fun setMetric(metric: String) {
    _selectedMetric.value = metric
  }

  fun nextMonth() {
    val month = _selectedMonth.value
    val year = _selectedYear.value
    if (month == 12) {
      _selectedMonth.value = 1
      _selectedYear.value = year + 1
    } else {
      _selectedMonth.value = month + 1
    }
  }

  fun previousMonth() {
    val month = _selectedMonth.value
    val year = _selectedYear.value
    if (month == 1) {
      _selectedMonth.value = 12
      _selectedYear.value = year - 1
    } else {
      _selectedMonth.value = month - 1
    }
  }

  fun setYearAndMonth(year: Int, month: Int) {
    _selectedYear.value = year
    _selectedMonth.value = month
  }

  fun saveDayRecord(
    day: Int,
    orders: Int,
    tip: Double,
    gas: Double,
    notes: String = "",
    targetYear: Int = _selectedYear.value,
    targetMonth: Int = _selectedMonth.value
  ) {
    viewModelScope.launch {
      _daySaveStatus.value = DaySaveStatus.SAVING
      val id = String.format("%04d-%02d-%02d", targetYear, targetMonth, day)
      val entity = OrderDayEntity(
        id = id,
        year = targetYear,
        month = targetMonth,
        day = day,
        orders = orders,
        tip = tip,
        gas = gas,
        notes = notes,
        updatedAt = System.currentTimeMillis()
      )
      val syncedCloud = orderRepository.saveOrderDay(entity)
      _daySaveStatus.value = if (syncedCloud) DaySaveStatus.SAVED_CLOUD else DaySaveStatus.SAVED_LOCAL
    }
  }

  fun quickIncrementOrder(day: Int, delta: Int = 1) {
    val year = _selectedYear.value
    val month = _selectedMonth.value
    val existing = ordersMap.value[day]
    val newOrders = ((existing?.orders ?: 0) + delta).coerceAtLeast(0)
    saveDayRecord(
      day = day,
      orders = newOrders,
      tip = existing?.tip ?: 0.0,
      gas = existing?.gas ?: 0.0,
      notes = existing?.notes ?: "",
      targetYear = year,
      targetMonth = month
    )
  }

  fun updateUserSettings(settings: UserSettings) {
    preferencesManager.updateAll(settings)
  }

  fun updateCurrency(currency: String) {
    preferencesManager.updateCurrency(currency)
  }

  fun detectAndApplyCurrency(): CountryCurrency {
    val detected = CurrencyRegistry.detectDeviceCountryCurrency(getApplication())
    preferencesManager.updateCurrency(detected.currencyCode)
    return detected
  }

  fun updateBaseSalary(salary: Double) {
    preferencesManager.updateBaseSalary(salary)
  }

  fun updateTargetOrders(target: Int) {
    preferencesManager.updateTargetOrders(target)
  }

  fun updateNormalComm(rate: Double) {
    preferencesManager.updateNormalComm(rate)
  }

  fun updateExtraComm(rate: Double) {
    preferencesManager.updateExtraComm(rate)
  }

  fun setDarkMode(enabled: Boolean) {
    preferencesManager.updateDarkMode(enabled)
  }

  fun login(email: String, pass: String) {
    viewModelScope.launch {
      _isSyncing.value = true
      _authError.value = null
      val res = authRepository.login(email, pass)
      _isSyncing.value = false
      res.onSuccess {
        _authError.value = null
        _snackbarMessage.emit("Welcome back, $it!")
        syncCloudData()
      }.onFailure {
        val err = it.localizedMessage ?: "Login failed"
        _authError.value = err
        _snackbarMessage.emit(err)
      }
    }
  }

  fun signup(email: String, pass: String) {
    viewModelScope.launch {
      _isSyncing.value = true
      _authError.value = null
      val res = authRepository.signup(email, pass)
      _isSyncing.value = false
      res.onSuccess {
        _authError.value = null
        _snackbarMessage.emit("Account created successfully!")
        syncCloudData()
      }.onFailure {
        val err = it.localizedMessage ?: "Sign up failed"
        _authError.value = err
        _snackbarMessage.emit(err)
      }
    }
  }

  fun signInWithGoogle(context: android.content.Context) {
    viewModelScope.launch {
      _isSyncing.value = true
      _authError.value = null
      val res = authRepository.signInWithGoogle(context)
      _isSyncing.value = false
      res.onSuccess {
        _authError.value = null
        _snackbarMessage.emit("Welcome, $it! Signed in with Google")
        syncCloudData()
      }.onFailure {
        val err = it.localizedMessage ?: "Google sign in cancelled or unavailable"
        _authError.value = err
        _snackbarMessage.emit(err)
      }
    }
  }

  fun quickDriverLogin() {
    viewModelScope.launch {
      _isSyncing.value = true
      val defaultEmail = "driver@ordercom.com"
      val defaultPass = "Driver@1234"
      val loginRes = authRepository.login(defaultEmail, defaultPass)
      if (loginRes.isSuccess) {
        _isSyncing.value = false
        _snackbarMessage.emit("Welcome! Signed in as $defaultEmail")
        syncCloudData()
      } else {
        val signupRes = authRepository.signup(defaultEmail, defaultPass)
        if (signupRes.isSuccess) {
          _isSyncing.value = false
          _snackbarMessage.emit("Driver Account created & synced as $defaultEmail!")
          syncCloudData()
        } else {
          authRepository.setLocalDriverSession(defaultEmail, "Delivery Driver")
          _isSyncing.value = false
          _snackbarMessage.emit("Logged in as $defaultEmail (Driver Session Ready)")
        }
      }
    }
  }

  fun forgotPassword(email: String) {
    viewModelScope.launch {
      if (email.isBlank()) {
        _snackbarMessage.emit("Please enter your email address")
        return@launch
      }
      val res = authRepository.sendPasswordReset(email)
      res.onSuccess {
        _snackbarMessage.emit("Password reset link sent to $email")
      }.onFailure {
        _snackbarMessage.emit(it.localizedMessage ?: "Failed to send reset link")
      }
    }
  }

  fun logout() {
    authRepository.logout()
    viewModelScope.launch {
      _snackbarMessage.emit("Logged out successfully")
    }
  }

  fun syncCloudData() {
    viewModelScope.launch {
      _isSyncing.value = true
      val res = orderRepository.syncWithCloud()
      val remoteSettings = orderRepository.fetchSettingsFromCloud()
      if (remoteSettings != null) {
        preferencesManager.updateAll(remoteSettings)
      }
      _isSyncing.value = false
      res.onSuccess { count ->
        _snackbarMessage.emit("Cloud backup synced ($count records & settings)")
      }.onFailure {
        _snackbarMessage.emit("Sync notice: ${it.localizedMessage}")
      }
    }
  }

  fun getDaysInSelectedMonth(): Int {
    val cal = Calendar.getInstance()
    cal.set(Calendar.YEAR, _selectedYear.value)
    cal.set(Calendar.MONTH, _selectedMonth.value - 1)
    cal.set(Calendar.DAY_OF_MONTH, 1)
    return cal.getActualMaximum(Calendar.DAY_OF_MONTH)
  }

  fun updateTheme(theme: String) {
    preferencesManager.updateTheme(theme)
  }

  fun updateAutoMidnightReminder(enabled: Boolean) {
    preferencesManager.updateAutoMidnightReminder(enabled)
  }

  fun saveFullConfiguration(newSettings: UserSettings) {
    preferencesManager.updateAll(newSettings)
    viewModelScope.launch {
      val cloudRes = orderRepository.saveSettingsToCloud(newSettings)
      if (cloudRes.isSuccess && authRepository.currentUser != null) {
        _snackbarMessage.emit("Configuration & Daily Goal saved to Cloud Backup!")
      } else {
        _snackbarMessage.emit("Configuration saved locally!")
      }
    }
  }

  fun clearAllData() {
    viewModelScope.launch {
      orderRepository.clearAllData()
      _snackbarMessage.emit("All order data has been cleared.")
    }
  }

  suspend fun exportAllDataCsv(): String {
    val curr = settings.value.currency
    return orderRepository.exportAllDataCsv(curr)
  }

  suspend fun exportReport(): String {
    val curr = settings.value.currency
    return orderRepository.exportMonthReportText(_selectedYear.value, _selectedMonth.value, curr)
  }

  fun checkForUpdates(customUrl: String? = null) {
    viewModelScope.launch {
      _isCheckingUpdate.value = true
      val url = if (!customUrl.isNullOrBlank()) customUrl.trim() else UpdateManager.DEFAULT_MANIFEST_URL
      val result = updateManager.checkUpdate(url)
      _isCheckingUpdate.value = false
      _updateCheckResult.value = result
      when (result) {
        is UpdateCheckResult.UpToDate -> {
          _snackbarMessage.emit("App is up to date (${result.currentVersionName})")
        }
        is UpdateCheckResult.Error -> {
          _snackbarMessage.emit(result.message)
        }
        is UpdateCheckResult.UpdateAvailable -> {
          _snackbarMessage.emit("New update found: ${result.manifest.versionName}!")
          com.example.notification.AppUpdateNotificationManager.showUpdateAvailableNotification(
            context = getApplication(),
            versionName = result.manifest.versionName,
            versionCode = result.manifest.versionCode,
            releaseNotes = result.manifest.releaseNotes
          )
        }
      }
    }
  }

  fun startDownloadUpdate(manifest: UpdateManifest) {
    viewModelScope.launch {
      updateManager.downloadAndVerify(manifest).collect { status ->
        _downloadStatus.value = status
      }
    }
  }

  fun installDownloadedApk(apkUri: android.net.Uri) {
    updateManager.promptInstallApk(apkUri)
  }

  fun dismissUpdateDialog() {
    _updateCheckResult.value = null
    _downloadStatus.value = DownloadStatus.Idle
    _showUpdateCenterModal.value = false
  }
}
