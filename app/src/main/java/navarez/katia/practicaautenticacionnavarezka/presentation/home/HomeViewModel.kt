package navarez.katia.practicaautenticacionnavarezka.presentation.home

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.Firebase
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.firestore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import navarez.katia.practicaautenticacionnavarezka.presentation.model.Artist

class HomeViewModel : ViewModel() {

    private var db: FirebaseFirestore = Firebase.firestore

    private val _artist = MutableStateFlow<List<Artist>>(emptyList())
    val artist: StateFlow<List<Artist>> = _artist

    init {
//        repeat(20) {
//            loadData()
//        }
        getArtists()
    }

//    private fun loadData() {
//        val random = (1..10000).random()
//        val artist = Artist(
//            name = "Random $random",
//            description = "Descripción número $random",
//            image = "https://imagenes.elpais.com/resizer/v2/4GFYMYJE5ZDWXGOEOYWI7XSIAQ.webp?auth=939bbdc075663f2fb475da43632698c9eb82ad785bba2edc8c09a60e67f7fc6e&width=414"
//        )
//        db.collection("artists")
//            .add(artist)
//    }

    private fun getArtists() {
        viewModelScope.launch {
            val result: List<Artist> = withContext(Dispatchers.IO) {
                getAllArtists()
            }
            _artist.value = result
        }
    }

    private suspend fun getAllArtists(): List<Artist> {
        return try {
            db.collection("artists")
                .get()
                .await()
                .documents
                .mapNotNull { snapshot ->
                    snapshot.toObject(Artist::class.java)
                }
        } catch (e: Exception) {
            Log.i("katia", e.toString())
            emptyList()
        }
    }
}