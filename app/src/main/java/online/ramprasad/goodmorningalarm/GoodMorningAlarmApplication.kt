package online.ramprasad.goodmorningalarm

import android.app.Application
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.HiltAndroidApp
import dagger.hilt.components.SingletonComponent

@HiltAndroidApp class GoodMorningAlarmApplication : Application()

@Module
@InstallIn(SingletonComponent::class)
object AlarmModule {
    @Provides fun scheduler(): AlarmScheduler = AlarmEngine
}
