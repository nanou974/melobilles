package fr.nanou974.melobilles.core

/** Résultat d'une bille arrivée dans une case. */
data class Landing(val slot: Int, val gain: Double, val leveledUp: Boolean, val level: Int)

/** Photo de la progression du joueur : c'est ce qui est sauvegardé. */
data class Snapshot(
    val balance: Double = EconomyConfig.START_BALANCE,
    val stock: Int = EconomyConfig.START_STOCK,
    val purchases: Long = 0,
    val xp: Double = 0.0,
    val rescues: Long = 0,
    val ballsDropped: Long = 0,
    val ballsLanded: Long = 0,
    val billetsEarned: Double = 0.0,
    val billetsSpent: Double = 0.0,
    val bestGain: Double = 0.0,
    val playSeconds: Double = 0.0,
    val landedPerSlot: List<Long> = List(BoardLayout.SLOT_COUNT) { 0L },
)

/**
 * La progression du joueur : Billets, stock de billes, expérience et statistiques.
 * Aucune dépendance au rendu ni à la physique.
 */
class PlayerState(snapshot: Snapshot = Snapshot()) {
    var balance = snapshot.balance
        private set
    var stock = snapshot.stock
        private set
    var purchases = snapshot.purchases
        private set
    var xp = snapshot.xp
        private set
    var rescues = snapshot.rescues
        private set
    var ballsDropped = snapshot.ballsDropped
        private set
    var ballsLanded = snapshot.ballsLanded
        private set
    var billetsEarned = snapshot.billetsEarned
        private set
    var billetsSpent = snapshot.billetsSpent
        private set
    var bestGain = snapshot.bestGain
        private set
    var playSeconds = snapshot.playSeconds
        private set
    private val landedPerSlot = LongArray(BoardLayout.SLOT_COUNT) { snapshot.landedPerSlot.getOrElse(it) { 0L } }

    val level: Int get() = Economy.levelFor(xp)
    val levelProgress: Double get() = Economy.levelProgress(xp)
    val price: Double get() = Economy.ballPrice(purchases)
    val canBuy: Boolean get() = balance >= price

    fun landedInSlot(slot: Int): Long = landedPerSlot[slot]

    /** Achète une bille blanche : déduit son prix du solde et l'ajoute au stock. */
    fun buy(): Boolean {
        val cost = price
        if (balance < cost) return false
        balance -= cost
        billetsSpent += cost
        stock++
        purchases++
        return true
    }

    /**
     * Lâcher une bille : utilise une bille offerte s'il y en a une, sinon le prix de la bille est
     * déduit automatiquement du solde. Renvoie faux si les Billets ne suffisent pas.
     */
    fun launch(): Boolean {
        if (stock <= 0 && !buy()) return false
        return takeBall()
    }

    /** Retire une bille du stock pour la lâcher. Une bille ne sert qu'une fois. */
    fun takeBall(): Boolean {
        if (stock <= 0) return false
        stock--
        ballsDropped++
        return true
    }

    /** Une bille payante est arrivée dans la case [slot] : encaisse le gain et l'expérience. */
    fun onBallLanded(slot: Int): Landing {
        val levelBefore = level
        val gain = Economy.slotGain(slot, levelBefore)
        balance += gain
        billetsEarned += gain
        xp += gain
        ballsLanded++
        landedPerSlot[slot]++
        if (gain > bestGain) bestGain = gain
        val levelAfter = level
        return Landing(slot, gain, levelAfter > levelBefore, levelAfter)
    }

    /**
     * Filet de sécurité : si le joueur n'a plus de bille, qu'aucune n'est en jeu et qu'il ne peut pas en acheter,
     * une bille blanche lui est offerte. Il n'est ainsi jamais bloqué.
     * @return vrai si une bille de secours vient d'être offerte
     */
    fun rescueIfStuck(ballsInPlay: Int): Boolean {
        if (stock > 0 || ballsInPlay > 0 || canBuy) return false
        stock++
        rescues++
        return true
    }

    fun addPlayTime(seconds: Double) {
        if (seconds > 0) playSeconds += seconds
    }

    fun snapshot() = Snapshot(
        balance, stock, purchases, xp, rescues, ballsDropped, ballsLanded,
        billetsEarned, billetsSpent, bestGain, playSeconds, landedPerSlot.toList(),
    )
}
