package com.example.lunar.wallpaper

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.example.lunar.model.SimpleDate
import com.example.lunar.widget.LunarWidgetUpdater
import java.util.concurrent.TimeUnit

class HolidayWallpaperWorker(
  appContext: Context,
  workerParams: WorkerParameters,
) : CoroutineWorker(appContext, workerParams) {

  override suspend fun doWork(): Result {
    val repo = WallpaperPreferencesRepository(applicationContext)
    val settings = repo.getCurrentSettings()
    if (!settings.autoChangeOnHoliday) {
      return Result.success()
    }

    val today = SimpleDate.today()
    val todayIso = today.formatIso()
    val match = HolidayWallpaperMatcher.matchForDate(today)

    val needsUpdate = settings.lastAutoAppliedDateIso != todayIso ||
      settings.activeAppTheme != match.theme

    if (needsUpdate) {
      repo.recordApplied(match.theme, todayIso, isAuto = true)
    }
    LunarWidgetUpdater.updateAll(applicationContext)
    return Result.success()
  }
}

object HolidayWallpaperScheduler {
  private const val PERIODIC_WORK_NAME = "holiday_lunar_wallpaper_periodic"

  fun syncSchedule(context: Context, enabled: Boolean) {
    val workManager = WorkManager.getInstance(context)
    if (enabled) {
      val periodic = PeriodicWorkRequestBuilder<HolidayWallpaperWorker>(12, TimeUnit.HOURS)
        .build()
      workManager.enqueueUniquePeriodicWork(
        PERIODIC_WORK_NAME,
        ExistingPeriodicWorkPolicy.UPDATE,
        periodic
      )
      val immediate = OneTimeWorkRequestBuilder<HolidayWallpaperWorker>().build()
      workManager.enqueue(immediate)
    } else {
      workManager.cancelUniqueWork(PERIODIC_WORK_NAME)
    }
  }
}
