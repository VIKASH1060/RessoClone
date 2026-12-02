package com.ressoclone.app.cast

import android.content.Context
import android.net.Uri
import com.google.android.gms.cast.CastOptions
import com.google.android.gms.cast.MediaInformation
import com.google.android.gms.cast.MediaMetadata
import com.google.android.gms.cast.framework.CastContext
import com.google.android.gms.cast.framework.CastSession
import com.google.android.gms.cast.framework.SessionManagerListener
import com.google.android.gms.cast.framework.media.CastMediaOptions
import com.google.android.gms.cast.framework.media.RemoteMediaClient
import dagger.hilt.android.qualifiers.ApplicationContext
import java.net.URL
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CastManager @Inject constructor(
    @ApplicationContext private val context: Context
) {

    private val castContext: CastContext by lazy {
        CastContext.getSharedInstance(context)
    }

    private var castSession: CastSession? = null

    init {
        castContext.registerSessionManagerListener(
            object : SessionManagerListener<CastSession> {
                override fun onSessionStartPending(session: CastSession) {
                    castSession = null
                }

                override fun onSessionStarted(session: CastSession, sessionId: String) {
                    castSession = session
                }

                override fun onSessionStartFailed(session: CastSession, error: Int) {
                    castSession = null
                }

                override fun onSessionEnding(session: CastSession) {}

                override fun onSessionEnded(session: CastSession, error: Int) {
                    castSession = null
                }

                override fun onSessionResumed(session: CastSession, wasSuspended: Boolean) {
                    castSession = session
                }

                override fun onSessionResumeFailed(session: CastSession, error: Int) {
                    castSession = null
                }

                override fun onSessionSuspended(session: CastSession, reason: Int) {
                    castSession = null
                }
            },
            CastSession::class.java
        )
    }

    fun isConnected(): Boolean = castSession != null && castSession?.isConnected == true

    fun castTrack(
        trackTitle: String,
        trackArtist: String,
        trackAlbum: String?,
        trackCoverUrl: String?,
        trackAudioUrl: String,
        trackDurationMs: Long
    ) {
        if (!isConnected()) return

        val mediaMetadata = MediaMetadata()
        mediaMetadata.putString(MediaMetadata.KEY_TITLE, trackTitle)
        mediaMetadata.putString(MediaMetadata.KEY_ARTIST, trackArtist)
        trackAlbum?.let { mediaMetadata.putString(MediaMetadata.KEY_ALBUM_NAME, it) }
        trackCoverUrl?.let { url ->
            try {
                mediaMetadata.addImage(URL(url))
            } catch (_: Exception) {
            }
        }

        val mediaInformation = MediaInformation.Builder()
            .setContentId(trackAudioUrl)
            .setContentUri(Uri.parse(trackAudioUrl))
            .setStreamType(MediaInformation.STREAM_TYPE_BUFFERED)
            .setMediaType("audio/mp3")
            .setMediaMetadata(mediaMetadata)
            .setStreamDuration(trackDurationMs)
            .build()

        val remoteMediaClient = castSession?.remoteMediaClient
        remoteMediaClient?.load(mediaInformation, true, 0)
    }

    fun play() {
        castSession?.remoteMediaClient?.play()
    }

    fun pause() {
        castSession?.remoteMediaClient?.pause()
    }

    fun stop() {
        castSession?.remoteMediaClient?.stop()
    }

    fun seekTo(positionMs: Long) {
        castSession?.remoteMediaClient?.seekTo(positionMs)
    }
}
