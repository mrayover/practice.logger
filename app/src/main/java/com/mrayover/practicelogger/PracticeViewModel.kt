package com.mrayover.practicelogger

import android.app.Application
import android.os.SystemClock
import androidx.compose.runtime.*
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

data class SessionCatalog(val bundles: List<SessionBundle> = emptyList(), val ready: Boolean = false, val error: String? = null, val selectedId: String? = null) {
    val draft get() = bundles.find { it.session.status == "DRAFT" }
    val unfinished get() = bundles.filter { it.session.status == "IN_PROGRESS" }
    val active get() = unfinished.find { it.session.id == selectedId } ?: unfinished.firstOrNull()
    val history get() = bundles.filter { it.session.status == "COMPLETED" }
}

internal data class PendingBlockReflection(val sessionId: String, val placementId: String, val lastBlock: Boolean)

class PracticeViewModel(application: Application, private val savedState: SavedStateHandle) : AndroidViewModel(application) {
    private val db = BlockDatabase.appInstance(application)
    private val repository = SessionRepository(db)
    val catalog = combine(repository.sessions, savedState.getStateFlow<String?>("selectedSession", null)) { bundles, selected ->
        SessionCatalog(bundles, ready = true, selectedId = selected)
    }
        .catch { emit(SessionCatalog(error = "Could not open practice sessions. Close and reopen the app to retry.")) }
        .stateIn(viewModelScope, SharingStarted.Eagerly, SessionCatalog())
    private var timerRunning by mutableStateOf(false)
    var running: Boolean
        get() = timerRunning
        private set(value) {
            if (timerRunning && !value) PracticeTimingOwner.release(this)
            timerRunning = value
        }
    var busy by mutableStateOf(false)
        private set
    var error by mutableStateOf<String?>(null)
        private set
    var destination by mutableStateOf<String?>(null)
        private set
    var completedId by mutableStateOf<String?>(null)
        private set
    internal var pendingBlockReflection by mutableStateOf<PendingBlockReflection?>(null)
        private set
    internal var reflectionSessionId by mutableStateOf<String?>(null)
        private set
    var noteSaved by mutableStateOf(false)
        private set
    var blockNoteSavedFor by mutableStateOf<String?>(null)
        private set
    var workspacePlacementId by mutableStateOf<String?>(null)
        private set
    var preparing by mutableStateOf(false)
        private set
    private var foreground = false
    private var pauseGeneration = 0
    private var focusedPlacementId: String? = null
    var clicking by mutableStateOf(false)
        private set
    var workingBpm by mutableIntStateOf(120)
        private set
    var clickError by mutableStateOf<String?>(null)
        private set
    private val audioPreferences = AudioPreferences(application)
    var metronomeConfig by mutableStateOf(audioPreferences.applyTo(MetronomeConfig())); private set
    var metronomePulse by mutableStateOf(MetronomePulse()); private set
    private val metronome = MetronomeAudio(application, { metronomePulse = it }) { message -> clicking = false; clickError = message }
    private val stopObservingAudio = audioPreferences.observe {
        metronomeConfig = audioPreferences.applyTo(metronomeConfig); metronome.configure(metronomeConfig)
    }
    fun configureMetronome(value: MetronomeConfig) {
        try {
            audioPreferences.saveMode(value.mode)
            metronomeConfig = audioPreferences.applyTo(value); metronome.configure(metronomeConfig)
        } catch (_: Exception) { clickError = "Audio setting could not be saved. Try again." }
    }
    internal fun metronomeFramesWritten() = metronome.sampleFramesWritten
    internal fun metronomeNonZeroFramesWritten() = metronome.nonZeroClickFramesWritten

    fun enterFocusedPlacement(placement: Placement) {
        if (focusedPlacementId != placement.id) {
            stopClick(); focusedPlacementId = placement.id; workingBpm = initialWorkingBpm(placement)
        }
    }
    fun leaveFocusedPlacement() { stopClick(); focusedPlacementId = null }
    fun stopClick() { metronome.stop(); clicking = false }
    fun changeWorkingBpm(bpm: Int) {
        require(bpm in 30..300)
        workingBpm = bpm
        metronome.changeTempo(bpm)
        if (clicking) persistUsedBpm(bpm)
    }
    private fun persistUsedBpm(bpm: Int) {
        val bundle = catalog.value.active ?: return
        val placementId = focusedPlacementId ?: return
        viewModelScope.launch {
            mutex.withLock {
                try { repository.saveUsedBpm(bundle.session.id, placementId, bpm) }
                catch (cancelled: CancellationException) { throw cancelled }
                catch (_: Exception) { stopClick(); clickError = "Click stopped because its BPM could not be saved. Check storage and retry." }
            }
        }
    }
    fun startClick() {
        if (!foreground || busy || focusedPlacementId == null || focusedPlacementId != catalog.value.active?.current?.id) return
        clickError = null
        if (metronome.start(workingBpm)) { clicking = true; persistUsedBpm(workingBpm) }
    }
    private var completionArmedFor: String? = null
    internal var completionSignals by mutableIntStateOf(0); private set
    internal fun completionFramesWritten() = metronome.completionFramesWritten
    private var anchor: Long? = null
    private var timingSessionId: String? = null
    private var timingPlacementId: String? = null
    private val mutex = Mutex()

    init {
        metronome.configure(metronomeConfig)
        viewModelScope.launch {
            while (isActive) {
                delay(250)
                if (foreground && (running || preparing) && anchor != null) mutex.withLock {
                    if (foreground && (running || preparing)) try { flush(SystemClock.elapsedRealtime()) }
                    catch (cancelled: CancellationException) { throw cancelled }
                    catch (_: Exception) {
                        running = false; anchor = null
                        error = "The timer stopped because its checkpoint could not be saved. Check available storage and retry."
                    }
                }
            }
        }
    }
    fun navigationHandled() { destination = null }
    fun dismissError() { error = null }
    fun noteChanged() { noteSaved = false }
    private suspend fun flush(until: Long) {
        val start = anchor ?: return
        val id = timingSessionId ?: return
        val placementId = checkNotNull(timingPlacementId)
        val delta = until - start
        if (delta <= 0) return
        if (preparing) {
            repository.checkpointPrep(id, placementId, delta)
            anchor = until
            return
        }
        val updated = repository.checkpoint(id, delta, placementId)
        anchor = until
        if (updated.timingMode != "FREE" && !updated.overtimeAccepted && updated.activeMs >= updated.configuredMs) {
            val alert = running && foreground && completionArmedFor == updated.id
            completionArmedFor = null
            running = false; anchor = null
            if (alert) {
                completionSignals++
                // A committed running crossing is the only source of this one-shot cue.
                // Audio failure must never undo the checkpoint or prevent the visual zero state.
                runCatching { metronome.playCompletion() }
            }
        }
    }
    private fun operation(action: suspend () -> Unit) {
        if (busy) return
        busy = true
        viewModelScope.launch {
            try { mutex.withLock { action() } }
            catch (cancelled: CancellationException) { throw cancelled }
            catch (e: RoutineUnavailableException) { running = false; anchor = null; error = e.message }
            catch (_: Exception) { running = false; anchor = null; error = "Changes could not be saved. Your stored session is retained. Close and reopen if the problem continues." }
            finally { busy = false }
        }
    }
    fun setForeground(value: Boolean) {
        foreground = value
        if (!value) {
            stopClick()
            pause()
        } else if (preparing) {
            viewModelScope.launch {
                mutex.withLock {
                    if (foreground && preparing && anchor == null) anchor = SystemClock.elapsedRealtime()
                }
            }
        }
    }
    fun pause() {
        pauseGeneration++
        val until = SystemClock.elapsedRealtime()
        running = false
        viewModelScope.launch {
            mutex.withLock {
                try { flush(until); anchor = null }
                catch (cancelled: CancellationException) { throw cancelled }
                catch (_: Exception) { anchor = null; error = "Could not save the last timer checkpoint. Previously saved practice time is retained." }
            }
        }
    }
    fun beginBlock(sessionId: String, placementId: String, prep: Boolean) {
        val generation = pauseGeneration
        operation {
            if (workspacePlacementId == placementId || !foreground || generation != pauseGeneration) return@operation
            val bundle = checkNotNull(db.sessions().find(sessionId))
            val current = checkNotNull(bundle.current)
            check(bundle.session.status == "IN_PROGRESS" && current.id == placementId)
            if (!foreground || generation != pauseGeneration) return@operation
            if (prep) {
                preparing = true
                timingSessionId = sessionId
                timingPlacementId = placementId
                anchor = SystemClock.elapsedRealtime()
            } else if (current.timingMode == "FREE" || current.overtimeAccepted || current.activeMs < current.configuredMs) {
                startClock(current, overtime = false, generation = generation)
                if (!running) return@operation
            }
            // A recovered Block at zero opens paused so overtime still requires Continue.
            workspacePlacementId = placementId
        }
    }

    fun resume(overtime: Boolean = false) {
        val generation = pauseGeneration
        operation {
            if (running || !foreground || generation != pauseGeneration) return@operation
            val id = checkNotNull(catalog.value.active).session.id
            val current = checkNotNull(db.sessions().find(id)?.current)
            if (current.id != workspacePlacementId) return@operation
            startClock(current, overtime, generation)
        }
    }

    private suspend fun startClock(current: Placement, overtime: Boolean, generation: Int) {
        if (!foreground || generation != pauseGeneration) return
        if (!PracticeTimingOwner.acquire(this)) {
            error = "Pause the Transcribe timer before resuming Block practice."
            return
        }
        try {
            if (preparing) flush(SystemClock.elapsedRealtime())
            if (overtime) repository.continueOvertime(current.sessionId)
            else check(current.timingMode == "FREE" || current.overtimeAccepted || current.activeMs < current.configuredMs)
            if (!foreground || generation != pauseGeneration) return
            preparing = false
            completionArmedFor = current.id.takeIf { !overtime && !current.overtimeAccepted && current.activeMs < current.configuredMs }
            timingSessionId = current.sessionId
            timingPlacementId = current.id
            anchor = SystemClock.elapsedRealtime()
            running = true
        } finally {
            if (!running) PracticeTimingOwner.release(this)
        }
    }
    fun addBlock(id: String) = operation { repository.addBlock(id) }
    fun addBlocksToBuilder(ids: List<String>) = operation {
        repository.addBlocks(ids)
        destination = "builder"
    }
    fun startWeekBlock(id: String) = operation {
        check(!running && !clicking)
        selectSession(repository.startBlock(id))
    }
    fun move(id: String, direction: Int) = operation { repository.move(id, direction) }
    fun remove(id: String) = operation { repository.remove(id) }
    fun duration(id: String, minutes: String) = operation {
        val value = minutes.trim().toIntOrNull(); require(value != null && value > 0)
        repository.setDuration(id, value.toLong() * 60_000L)
    }
    fun discardDraft() = operation { repository.discardDraft(); destination = "home" }
    private suspend fun selectSession(id: String) {
        check(db.sessions().find(id)?.session?.status == "IN_PROGRESS")
        preparing = false
        workspacePlacementId = null
        savedState["selectedSession"] = id
        catalog.first { it.active?.session?.id == id }
        destination = "focus"
    }
    fun openSession(id: String) {
        if (busy) return
        leaveFocusedPlacement()
        val until = SystemClock.elapsedRealtime()
        running = false
        operation { flush(until); anchor = null; selectSession(id) }
    }
    fun start() = operation { selectSession(repository.start()) }
    fun startRoutine(id: String) {
        if (busy) return
        leaveFocusedPlacement()
        val until = SystemClock.elapsedRealtime()
        running = false
        operation { flush(until); anchor = null; selectSession(repository.startRoutine(id)) }
    }
    fun startGoal(id: String) {
        if (busy) return
        // Goal detail is outside Focused Practice; never interrupt a running session.
        if (running || clicking) { error = "Save your current practice for later before starting a Goal session."; return }
        operation { selectSession(repository.startGoal(id)) }
    }
    fun finish(outcome: String, note: String, preserveNote: Boolean = false) {
        if (busy) return
        stopClick()
        val until = SystemClock.elapsedRealtime()
        running = false
        operation {
            flush(until); anchor = null
            val id = checkNotNull(catalog.value.active).session.id
            val placementId = checkNotNull(workspacePlacementId)
            val finished = repository.finishBlock(id, outcome, note, preserveNote, placementId)
            preparing = false
            workspacePlacementId = null
            if (outcome == "COMPLETED") {
                pendingBlockReflection = PendingBlockReflection(id, placementId, finished)
            } else {
                advanceAfterBlock(id, placementId, finished)
            }
        }
    }

    internal fun continueAfterBlockReflection(review: BlockReflection?) = operation {
        val pending = pendingBlockReflection ?: return@operation
        if (review != null) {
            check(review.placementId == pending.placementId)
            repository.saveBlockReflection(review)
        }
        advanceAfterBlock(pending.sessionId, pending.placementId, pending.lastBlock)
        pendingBlockReflection = null
    }

    private suspend fun advanceAfterBlock(id: String, placementId: String, finished: Boolean) {
        if (finished) {
            catalog.first { catalog -> catalog.history.any { it.session.id == id } }
            completedId = id
            reflectionSessionId = id
            destination = "summary"
        } else {
            catalog.first { it.active?.current?.id != placementId }
        }
    }

    internal fun finishSessionReflection(id: String, review: SessionReflection?, note: String) = operation {
        if (reflectionSessionId != id) return@operation
        if (review != null) {
            check(review.sessionId == id)
            repository.saveSessionReflection(review, note)
            if (review.hasAnswers || note.isNotBlank()) {
                catalog.first { catalog ->
                    catalog.history.any { bundle ->
                        bundle.session.id == id &&
                            (!review.hasAnswers || bundle.reflection == review) &&
                            (note.isBlank() || bundle.session.note == note.trim())
                    }
                }
            }
        }
        reflectionSessionId = null
    }

    fun saveBlockNote(sessionId: String, placementId: String, note: String) = operation {
        repository.saveBlockNote(sessionId, placementId, note)
        blockNoteSavedFor = placementId
    }
    fun saveForLater(sessionId: String, placementId: String, note: String, preserveNote: Boolean = false) {
        if (busy) return
        stopClick()
        val until = SystemClock.elapsedRealtime()
        running = false
        operation {
            flush(until); anchor = null
            if (!preserveNote) repository.saveBlockNote(sessionId, placementId, note)
            preparing = false
            workspacePlacementId = null
            destination = "home"
        }
    }
    fun saveNote(id: String, note: String) = operation { repository.saveSessionNote(id, note); noteSaved = true }
    override fun onCleared() { PracticeTimingOwner.release(this); stopObservingAudio(); metronome.stop(); super.onCleared() }
    // The shared database belongs to the application, not an individual screen.
}
