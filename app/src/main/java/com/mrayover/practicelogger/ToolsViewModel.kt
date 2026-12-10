package com.mrayover.practicelogger

import android.app.Application
import android.os.SystemClock
import androidx.compose.runtime.*
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class ToolsViewModel(app: Application) : AndroidViewModel(app) {
    var bpm by mutableIntStateOf(120); private set
    var clicking by mutableStateOf(false); private set
    var listening by mutableStateOf(false); private set
    internal var pitch by mutableStateOf<TuningPitch?>(null); private set
    var message by mutableStateOf<String?>(null); private set
    var stopwatchMs by mutableLongStateOf(0); private set
    var stopwatchRunning by mutableStateOf(false); private set
    var minutes by mutableIntStateOf(5); private set
    var remainingMs by mutableLongStateOf(300_000); private set
    var countdownRunning by mutableStateOf(false); private set
    internal var clockNow: () -> Long = SystemClock::elapsedRealtime
    private val stopwatch = ToolClock { clockNow() }
    private val countdown = ToolClock { clockNow() }
    private val audioPreferences = AudioPreferences(app)
    var metronomeConfig by mutableStateOf(audioPreferences.applyTo(MetronomeConfig())); private set
    var metronomePulse by mutableStateOf(MetronomePulse()); private set
    private val click = MetronomeAudio(app, { metronomePulse = it }) { error -> releaseCompanionOutput(); clicking = false; message = error }
    private val stopObservingAudio = audioPreferences.observe {
        metronomeConfig = audioPreferences.applyTo(metronomeConfig); click.configure(metronomeConfig)
    }
    fun configureMetronome(value: MetronomeConfig) {
        try {
            audioPreferences.saveMode(value.mode)
            metronomeConfig = audioPreferences.applyTo(value); click.configure(metronomeConfig)
        } catch (_: Exception) { message = "Audio setting could not be saved. Try again." }
    }
    internal fun metronomeFramesWritten() = click.sampleFramesWritten
    internal fun metronomeNonZeroFramesWritten() = click.nonZeroClickFramesWritten
    private val tuner = TunerAudio(app, { pitch = it }, { error -> listening = false; pitch = null; message = error })
    internal val tunerFramesRead get() = tuner.framesRead
    private var foreground = false
    private var screen: String? = null

    init {
        click.configure(metronomeConfig)
        viewModelScope.launch {
            while (true) { delay(100); updateClocks() }
        }
    }
    fun enter(value: String) { stopAll(); screen = value; message = null }
    fun leave() { stopAll(); screen = null }
    fun setForeground(value: Boolean) { foreground = value; if (!value) stopAll() }
    fun changeBpm(delta: Int) { applyMetronomeBpm((bpm + delta).coerceIn(30,300)) }
    fun applyMetronomeBpm(value: Int) { require(value in 30..300); bpm = value; click.changeTempo(value) }
    private var companion: LibraryAudioController? = null
    private var outputHeld = false
    private fun releaseCompanionOutput() {
        if (outputHeld) { outputHeld = false; companion?.releaseCompanionOutput() }
    }
    private fun stopClickOutput() { click.stop(); clicking = false; releaseCompanionOutput() }
    internal fun bindTranscribeOutput(player: LibraryAudioController): () -> Unit {
        companion = player
        val unregister = player.registerCompanion(::stopClickOutput)
        val focus = player.onFocusInterrupted(::stopClickOutput)
        return { stopClickOutput(); unregister(); focus(); companion = null }
    }
    fun toggleClick() {
        message = null
        if (clicking) stopClickOutput()
        else if (foreground && screen == "metronome") {
            val shared = companion
            if (shared != null) {
                if (!shared.acquireCompanionOutput()) { message = "Audio output is in use. Try again."; return }
                outputHeld = true
            }
            clicking = click.start(bpm, requestFocus = shared == null)
            if (!clicking) releaseCompanionOutput()
        }
    }
    fun toggleTuner() {
        message = null
        if (listening) { tuner.stop(); listening = false; pitch = null }
        else if (foreground && screen == "tuner") { pitch = null; listening = tuner.start() }
    }
    fun permissionDenied() { message = "Microphone access is needed for tuning. You can allow it in Android app settings." }
    fun toggleStopwatch() {
        if (stopwatch.running) stopwatch.pause() else if (foreground && screen == "timer") stopwatch.start()
        updateClocks()
    }
    fun resetStopwatch() { stopwatch.reset(); updateClocks() }
    fun selectMinutes(value: Int) {
        if (!countdown.running && value.coerceIn(1, 180) != minutes) { minutes = value.coerceIn(1, 180); countdown.reset(); updateClocks() }
    }
    fun toggleCountdown() {
        if (countdown.running) countdown.pause()
        else if (foreground && screen == "timer") {
            if (countdown.elapsed >= minutes * 60_000L) countdown.reset()
            countdown.start()
        }
        updateClocks()
    }
    fun resetCountdown() { countdown.reset(); updateClocks() }
    internal fun updateClocks() {
        stopwatchMs = stopwatch.elapsed; stopwatchRunning = stopwatch.running
        remainingMs = (minutes * 60_000L - countdown.elapsed).coerceAtLeast(0)
        if (remainingMs == 0L && countdown.running) {
            countdown.pause()
            if (foreground && screen == "timer") { completionSignals++; runCatching { click.playCompletion() } }
        }
        countdownRunning = countdown.running
    }
    internal fun completionFramesWritten() = click.completionFramesWritten
    internal var completionSignals = 0; private set
    private fun stopAll() {
        stopClickOutput(); tuner.stop(); listening = false; pitch = null
        stopwatch.pause(); countdown.pause(); updateClocks()
    }
    override fun onCleared() { stopObservingAudio(); stopAll() }
}
