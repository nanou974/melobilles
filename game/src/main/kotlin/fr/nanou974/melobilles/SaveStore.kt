package fr.nanou974.melobilles

import com.badlogic.gdx.Gdx
import fr.nanou974.melobilles.core.SaveCodec
import fr.nanou974.melobilles.core.Snapshot

/** Sauvegarde locale : un fichier texte, écrit d'abord en temporaire puis renommé pour ne jamais être à moitié écrit. */
class SaveStore(private val name: String = "save.txt") {
    fun load(): Snapshot? {
        val file = Gdx.files.local(name)
        if (!file.exists()) return null
        val text = runCatching { file.readString("UTF-8") }.getOrNull() ?: return null
        val snapshot = SaveCodec.decode(text)
        if (snapshot == null) {
            // Fichier illisible : on le garde de côté plutôt que de l'écraser.
            runCatching { file.copyTo(Gdx.files.local("save.bad.txt")) }
        }
        return snapshot
    }

    fun save(snapshot: Snapshot) {
        runCatching {
            val tmp = Gdx.files.local("$name.tmp")
            tmp.writeString(SaveCodec.encode(snapshot), false, "UTF-8")
            tmp.moveTo(Gdx.files.local(name))
        }
    }
}
