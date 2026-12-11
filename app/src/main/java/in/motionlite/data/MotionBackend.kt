package `in`.motionlite.data

import android.content.Context
import `in`.motionlite.data.remote.MotionApiClient
import `in`.motionlite.data.session.MotionSessionStore

object MotionBackend {
    fun create(context: Context): MotionRepository {
        val appContext = context.applicationContext
        return MotionRepository(
            api = MotionApiClient.api(appContext),
            sessionStore = MotionSessionStore(appContext)
        )
    }
}
