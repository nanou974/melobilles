package fr.nanou974.melobilles

import fr.nanou974.melobilles.core.Landing
import fr.nanou974.melobilles.core.PlayerState
import fr.nanou974.melobilles.core.Snapshot
import fr.nanou974.melobilles.physics.BoardWorld

/** Ce qui se passe côté joueur (hors physique) et que l'interface doit montrer ou jouer. */
sealed interface SessionEvent {
    data class Landed(val landing: Landing) : SessionEvent
    data object Rescue : SessionEvent
}

enum class DropResult { OK, TOO_SOON, NO_STOCK }

/**
 * Colle la progression du joueur ([PlayerState]) et le tableau ([BoardWorld]) : aucune dépendance au rendu,
 * donc testable sans écran. Les billes de test (rafale) ne rapportent rien.
 */
class GameSession(val board: BoardWorld, val player: PlayerState = PlayerState()) {
    val events = ArrayList<SessionEvent>()
    private var clock = 0.0
    private var lastDrop = -100.0

    /** Vrai si la progression a changé depuis la dernière sauvegarde. */
    var dirty = false
        private set

    fun tryDrop(x: Float): DropResult {
        if (clock - lastDrop < DROP_DELAY) return DropResult.TOO_SOON
        if (!player.takeBall()) return DropResult.NO_STOCK
        lastDrop = clock
        board.drop(x, paying = true)
        dirty = true
        return DropResult.OK
    }

    fun buy(): Boolean = player.buy().also { if (it) dirty = true }

    /** Bille de test : ne coûte rien et ne rapporte rien. */
    fun dropFree(x: Float) = board.drop(x, paying = false)

    fun update(delta: Float) {
        clock += delta
        player.addPlayTime(delta.toDouble())
        board.update(delta)
        for (event in board.events) {
            if (event is fr.nanou974.melobilles.physics.BoardEvent.SlotHit && event.paying) {
                events += SessionEvent.Landed(player.onBallLanded(event.slot.index))
                dirty = true
            }
        }
        if (player.rescueIfStuck(board.balls.count { !it.removed })) {
            events += SessionEvent.Rescue
            dirty = true
        }
    }

    fun markSaved() {
        dirty = false
    }

    fun snapshot(): Snapshot = player.snapshot()

    companion object {
        const val DROP_DELAY = 0.5
    }
}
