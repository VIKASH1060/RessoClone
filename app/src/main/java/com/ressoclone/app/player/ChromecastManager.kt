package com.ressoclone.app.player

import android.content.Context
import com.google.android.gms.cast.CastOptions
import com.google.android.gms.cast.MediaInfo
import com.google.android.gms.cast.MediaMetadata
import com.google.android.gms.cast.framework.CastContext
import com.google.android.gms.cast.framework.CastSession
import com.google.android.gms.cast.framework.CastState
import com.google.android.gms.cast.framework.CastStateListener
import com.google.android.gms.cast.framework.SessionManager
import com.google.android.gms.cast.framework.SessionManagerListener
import com.google.android.gms.cast.framework.media.LoadRequest
import com.google.android.gms.cast.framework.media.RemoteMediaClient
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ChromecastManager @Inject constructor(
    @ApplicationContext private val context: Context
) {

    private val castContext = CastContext.getSharedInstance(context)

    private val sessionManager: SessionManager = castContext.sessionManager

    private var currentMediaSession: RemoteMediaClient? = null

    init {
        castContext.addCastStateListener(object : CastStateListener {
            override fun onCastStateChanged(newState: Int) {
                when (newState) {
                    CastState.NO_DEVICES_AVAILABLE -> { /* No devices */ }
                    CastState.NOT_CONNECTED -> { /* Not connected */ }
                    CastState.CONNECTING -> { /* Connecting */ }
                    CastState.CONNECTED -> { /* Connected */ }
                }
            }
        })

        sessionManager.addSessionManagerListener(
            object : SessionManagerListener<CastSession> {
                override fun onSessionStartPending(session: CastSession) {
                    currentMediaSession = null
                }

                override fun onSessionStarted(session: CastSession, sessionId: String) {
                    currentMediaSession = session.remoteMediaClient
                }

                override fun onSessionStartFailed(session: CastSession, error: Int) {
                    currentMediaSession = null
                }

                override fun onSessionEnding(session: CastSession) {}

                override fun onSessionEnded(session: CastSession, error: Int) {
                    currentMediaSession = null
                }

                override fun onSessionResumed(session: CastSession, wasSuspended: Boolean) {
                    currentMediaSession = session.remoteMediaClient
                }

                override fun onSessionResumeFailed(session: CastSession, error: Int) {
                    currentMediaSession = null
                }

                override fun onSessionSuspended(session: CastSession, reason: Int) {
                    currentMediaSession = null
                }
            },
            CastSession::class.java
        )
    }

    val isCastAvailable: Boolean
        get() = castContext.castState != CastState.NO_DEVICES_AVAILABLE

    val isCasting: Boolean
        get() = currentMediaSession != null && isCastAvailable

    fun connectCast() {
        try {
            castContext.openCastOptionsActivity(context)
        } catch (_: Exception) {
            // Fall back: nothing to open on this device
        }
    }

    fun castTrack(mediaUrl: String, title: String, subtitle: String, coverUrl: String?) {
        val mediaClient = sessionManager.currentCastSession?.remoteMediaClient ?: return

        val mediaInfo = MediaInfo.Builder(mediaUrl)
            .setStreamType(MediaInfo.STREAM_TYPE_BUFFERED)
            .setMediaType("audio/mp3")
            .setMetadata(
                MediaMetadata.Builder()
                    .putString(MediaMetadata.KEY_TITLE, title)
                    .putString(MediaMetadata.KEY_SUBTITLE, subtitle)
                    .build()
            )
            .build()

        val request = LoadRequest.Builder()
            .setMediaInfo(mediaInfo)
            .build()

        mediaClient.load(request)
    }

    fun playCast() {
        currentMediaSession?.play()
    }

    fun pauseCast() {
        currentMediaSession?.pause()
    }

    fun stopCast() {
        currentMediaSession?.stop()
        sessionManager.endCurrentSession(true)
    }
}
