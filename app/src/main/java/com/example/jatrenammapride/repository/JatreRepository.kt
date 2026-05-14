package com.example.jatrenammapride.repository
import com.example.jatrenammapride.model.FairLocation
import com.example.jatrenammapride.model.Event
import com.example.jatrenammapride.model.Jatre
import com.example.jatrenammapride.model.LostItem
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class JatreRepository {

    private val db by lazy { FirebaseFirestore.getInstance() }

    // Get all jatres
    fun getJatres(): Flow<List<Jatre>> = callbackFlow {
        try {
            val listener = db.collection("jatres")
                .addSnapshotListener { snapshot, error ->
                    if (error != null) {
                        trySend(emptyList())
                        return@addSnapshotListener
                    }
                    val jatres = snapshot?.documents?.mapNotNull { doc ->
                        val data = doc.data ?: return@mapNotNull null
                        Jatre(
                            id = doc.id,
                            name = data["name"] as? String ?: "",
                            description = data["description"] as? String ?: "",
                            location = data["location"] as? String ?: "",
                            district = data["district"] as? String ?: "",
                            howToReach = data["howToReach"] as? String ?: "",
                            importantNotice = data["importantNotice"] as? String ?: "",
                            startDate = data["startDate"] as? Long ?: 0L,
                            endDate = data["endDate"] as? Long ?: 0L,
                            imageUrl = data["imageUrl"] as? String ?: ""
                        )
                    } ?: emptyList()
                    trySend(jatres)
                }
            awaitClose { listener.remove() }
        } catch (e: Exception) {
            trySend(emptyList())
            close()
        }
    }

    // Get events for a specific jatre
    fun getEvents(jatreId: String): Flow<List<Event>> = callbackFlow {
        try {
            val listener = db.collection("jatres")
                .document(jatreId)
                .collection("events")
                .orderBy("startTime")
                .addSnapshotListener { snapshot, error ->
                    if (error != null) {
                        trySend(emptyList())
                        return@addSnapshotListener
                    }
                    val events = snapshot?.documents?.mapNotNull { doc ->
                        val data = doc.data ?: return@mapNotNull null
                        Event(
                            id = doc.id,
                            title = data["title"] as? String ?: "",
                            description = data["description"] as? String ?: "",
                            location = data["location"] as? String ?: "",
                            startTime = data["startTime"] as? Long ?: 0L,
                            endTime = data["endTime"] as? Long ?: 0L,
                            category = data["category"] as? String ?: ""
                        )
                    } ?: emptyList()
                    trySend(events)
                }
            awaitClose { listener.remove() }
        } catch (e: Exception) {
            trySend(emptyList())
            close()
        }
    }

    // Get lost items for a specific jatre
    fun getLostItems(jatreId: String): Flow<List<LostItem>> = callbackFlow {
        try {
            val listener = db.collection("jatres")
                .document(jatreId)
                .collection("lost_items")
                .orderBy("timestamp")
                .addSnapshotListener { snapshot, error ->
                    if (error != null) {
                        trySend(emptyList())
                        return@addSnapshotListener
                    }
                    val items = snapshot?.documents?.mapNotNull { doc ->
                        val data = doc.data ?: return@mapNotNull null
                        LostItem(
                            id = doc.id,
                            title = data["title"] as? String ?: "",
                            description = data["description"] as? String ?: "",
                            imageUrl = data["imageUrl"] as? String ?: "",
                            contactNumber = data["contactNumber"] as? String ?: "",
                            isResolved = data["isResolved"] as? Boolean ?: false,
                            timestamp = data["timestamp"] as? Long ?: 0L
                        )
                    } ?: emptyList()
                    trySend(items)
                }
            awaitClose { listener.remove() }
        } catch (e: Exception) {
            trySend(emptyList())
            close()
        }
    }

    // Add lost item to specific jatre
    suspend fun uploadLostItem(
        jatreId: String,
        title: String,
        description: String,
        contactNumber: String
    ) {
        try {
            val item = hashMapOf(
                "title" to title,
                "description" to description,
                "contactNumber" to contactNumber,
                "imageUrl" to "",
                "isResolved" to false,
                "timestamp" to System.currentTimeMillis()
            )
            db.collection("jatres")
                .document(jatreId)
                .collection("lost_items")
                .add(item)
                .await()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    // Mark lost item as resolved
    suspend fun markAsResolved(jatreId: String, itemId: String) {
        try {
            db.collection("jatres")
                .document(jatreId)
                .collection("lost_items")
                .document(itemId)
                .update("isResolved", true)
                .await()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
    fun getLocations(jatreId: String): Flow<List<FairLocation>> = callbackFlow {
        try {
            val listener = db.collection("jatres")
                .document(jatreId)
                .collection("locations")
                .addSnapshotListener { snapshot, error ->
                    if (error != null) {
                        trySend(emptyList())
                        return@addSnapshotListener
                    }
                    val locations = snapshot?.documents?.mapNotNull { doc ->
                        val data = doc.data ?: return@mapNotNull null
                        FairLocation(
                            id = doc.id,
                            title = data["title"] as? String ?: "",
                            description = data["description"] as? String ?: "",
                            latitude = data["latitude"] as? Double ?: 0.0,
                            longitude = data["longitude"] as? Double ?: 0.0,
                            type = data["type"] as? String ?: "other"
                        )
                    } ?: emptyList()
                    trySend(locations)
                }
            awaitClose { listener.remove() }
        } catch (e: Exception) {
            trySend(emptyList())
            close()
        }
    }

    suspend fun saveLocation(
        jatreId: String,
        location: FairLocation
    ) {
        try {
            val data = hashMapOf(
                "title" to location.title,
                "description" to location.description,
                "latitude" to location.latitude,
                "longitude" to location.longitude,
                "type" to location.type
            )
            if (location.id.isEmpty()) {
                db.collection("jatres")
                    .document(jatreId)
                    .collection("locations")
                    .add(data)
                    .await()
            } else {
                db.collection("jatres")
                    .document(jatreId)
                    .collection("locations")
                    .document(location.id)
                    .set(data)
                    .await()
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
    suspend fun addJatre(jatre: Jatre) {
        try {
            val data = hashMapOf(
                "name" to jatre.name,
                "description" to jatre.description,
                "location" to jatre.location,
                "district" to jatre.district,
                "howToReach" to jatre.howToReach,
                "importantNotice" to jatre.importantNotice,
                "startDate" to jatre.startDate,
                "endDate" to jatre.endDate,
                "imageUrl" to jatre.imageUrl
            )
            db.collection("jatres").add(data).await()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    suspend fun updateJatre(jatre: Jatre) {
        try {
            val data = hashMapOf(
                "name" to jatre.name,
                "description" to jatre.description,
                "location" to jatre.location,
                "district" to jatre.district,
                "howToReach" to jatre.howToReach,
                "importantNotice" to jatre.importantNotice,
                "startDate" to jatre.startDate,
                "endDate" to jatre.endDate,
                "imageUrl" to jatre.imageUrl
            )
            db.collection("jatres")
                .document(jatre.id)
                .set(data)
                .await()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    suspend fun deleteJatre(jatreId: String) {
        try {
            db.collection("jatres")
                .document(jatreId)
                .delete()
                .await()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    suspend fun addEvent(jatreId: String, event: Event) {
        try {
            val data = hashMapOf(
                "title" to event.title,
                "description" to event.description,
                "location" to event.location,
                "startTime" to event.startTime,
                "endTime" to event.endTime,
                "category" to event.category
            )
            if (event.id.isEmpty()) {
                db.collection("jatres")
                    .document(jatreId)
                    .collection("events")
                    .add(data)
                    .await()
            } else {
                db.collection("jatres")
                    .document(jatreId)
                    .collection("events")
                    .document(event.id)
                    .set(data)
                    .await()
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    suspend fun deleteEvent(jatreId: String, eventId: String) {
        try {
            db.collection("jatres")
                .document(jatreId)
                .collection("events")
                .document(eventId)
                .delete()
                .await()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
