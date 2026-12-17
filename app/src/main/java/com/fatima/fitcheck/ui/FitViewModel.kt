package com.fatima.fitcheck.ui

import android.app.Application
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.fatima.fitcheck.ai.ItemTags
import com.fatima.fitcheck.ai.OutfitGenerator
import com.fatima.fitcheck.data.ClosetItem
import com.fatima.fitcheck.data.Outfit
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import android.content.Context
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.UserProfileChangeRequest
import com.fatima.fitcheck.ui.screen.onboardingQuestions
sealed interface OutfitUiState {
    data object Idle : OutfitUiState
    data object Loading : OutfitUiState
    data class Success(val outfits: List<Outfit>) : OutfitUiState
    data class Error(val message: String) : OutfitUiState
}

val sampleItems = listOf(
    ClosetItem("1", "White shirt", "Top", "white", "casual"),
    ClosetItem("2", "Black tee", "Top", "black", "casual"),
    ClosetItem("3", "Blue jeans", "Bottom", "blue", "casual"),
    ClosetItem("4", "Black trousers", "Bottom", "black", "formal"),
    ClosetItem("5", "White sneakers", "Shoes", "white", "casual"),
    ClosetItem("6", "Black heels", "Shoes", "black", "party")
)
data class UserProfile(
    val name: String,
    val phone: String,
    val email: String,
    val answers: Map<Int, String>
)
class FitViewModel(app: Application) : AndroidViewModel(app) {

    private val generator = OutfitGenerator()

    private val dir = File(app.filesDir, "closet").apply { mkdirs() }
    private val itemsFile = File(dir, "items.json")

    private val _items = MutableStateFlow<List<ClosetItem>>(emptyList())
    val items: StateFlow<List<ClosetItem>> = _items.asStateFlow()

    private val _photos = MutableStateFlow<Map<String, Bitmap>>(emptyMap())
    val photos: StateFlow<Map<String, Bitmap>> = _photos.asStateFlow()

    private val _state = MutableStateFlow<OutfitUiState>(OutfitUiState.Idle)
    val state: StateFlow<OutfitUiState> = _state.asStateFlow()

    // ---------- Account ----------
    private val auth = FirebaseAuth.getInstance()
    private val prefs = app.getSharedPreferences("fitcheck_profile", Context.MODE_PRIVATE)

    private val _profile = MutableStateFlow(readProfile())
    val profile: StateFlow<UserProfile?> = _profile.asStateFlow()

    private val _authLoading = MutableStateFlow(false)
    val authLoading: StateFlow<Boolean> = _authLoading.asStateFlow()

    private val _authError = MutableStateFlow<String?>(null)
    val authError: StateFlow<String?> = _authError.asStateFlow()

    fun isLoggedIn() = auth.currentUser != null

    private fun readProfile(): UserProfile? {
        val user = auth.currentUser ?: return null
        val uid = user.uid
        val answers = onboardingQuestions.indices.mapNotNull { i ->
            prefs.getString("${uid}_a$i", null)?.let { i to it }
        }.toMap()
        return UserProfile(
            name = user.displayName.orEmpty(),
            phone = prefs.getString("${uid}_phone", null).orEmpty(),
            email = user.email.orEmpty(),
            answers = answers
        )
    }

    fun signUp(
        name: String,
        phone: String,
        email: String,
        password: String,
        onDone: () -> Unit
    ) {
        _authLoading.value = true
        _authError.value = null
        auth.createUserWithEmailAndPassword(email, password)
            .addOnCompleteListener { task ->
                if (!task.isSuccessful) {
                    _authLoading.value = false
                    _authError.value = task.exception?.localizedMessage ?: "Sign up failed"
                    return@addOnCompleteListener
                }
                val user = task.result?.user
                if (user == null) {
                    _authLoading.value = false
                    _authError.value = "Sign up failed"
                    return@addOnCompleteListener
                }
                prefs.edit().putString("${user.uid}_phone", phone).apply()
                val change = UserProfileChangeRequest.Builder().setDisplayName(name).build()
                user.updateProfile(change).addOnCompleteListener {
                    _profile.value = readProfile()
                    _authLoading.value = false
                    onDone()
                }
            }
    }

    fun signIn(email: String, password: String, onDone: () -> Unit) {
        _authLoading.value = true
        _authError.value = null
        auth.signInWithEmailAndPassword(email, password)
            .addOnCompleteListener { task ->
                _authLoading.value = false
                if (task.isSuccessful) {
                    _profile.value = readProfile()
                    onDone()
                } else {
                    _authError.value = task.exception?.localizedMessage ?: "Login failed"
                }
            }
    }

    fun saveAnswers(answers: Map<Int, String>) {
        val uid = auth.currentUser?.uid ?: return
        val editor = prefs.edit()
        onboardingQuestions.indices.forEach { i ->
            editor.putString("${uid}_a$i", answers[i])
        }
        editor.apply()
        _profile.value = readProfile()
    }

    fun updateAnswer(index: Int, value: String) {
        val uid = auth.currentUser?.uid ?: return
        prefs.edit().putString("${uid}_a$index", value).apply()
        _profile.value = readProfile()
    }

    fun signOut() {
        auth.signOut()
        _profile.value = null
    }

    fun clearAuthError() {
        _authError.value = null
    }

    init {
        load()
    }
    private fun load() {
        if (!itemsFile.exists()) return
        try {
            val array = JSONArray(itemsFile.readText())
            val loaded = List(array.length()) { i ->
                val o = array.getJSONObject(i)
                ClosetItem(
                    id = o.getString("id"),
                    name = o.getString("name"),
                    category = o.getString("category"),
                    color = o.getString("color"),
                    style = o.getString("style")
                )
            }
            val bitmaps = mutableMapOf<String, Bitmap>()
            loaded.forEach { item ->
                val file = File(dir, "${item.id}.jpg")
                if (file.exists()) {
                    BitmapFactory.decodeFile(file.absolutePath)?.let { bitmaps[item.id] = it }
                }
            }
            _items.value = loaded
            _photos.value = bitmaps
        } catch (e: Exception) {
            Log.e("FitCheck", "load failed", e)
        }
    }
    private fun saveItems() {
        try {
            val array = JSONArray()
            _items.value.forEach {
                array.put(
                    JSONObject()
                        .put("id", it.id)
                        .put("name", it.name)
                        .put("category", it.category)
                        .put("color", it.color)
                        .put("style", it.style)
                )
            }
            itemsFile.writeText(array.toString())
        } catch (e: Exception) {
            Log.e("FitCheck", "save failed", e)
        }
    }

    fun addItem(name: String, category: String, color: String, style: String, photo: Bitmap?) {
        val id = System.currentTimeMillis().toString()
        if (photo != null) {
            try {
                File(dir, "$id.jpg").outputStream().use {
                    photo.compress(Bitmap.CompressFormat.JPEG, 90, it)
                }
                _photos.update { it + (id to photo) }
            } catch (e: Exception) {
                Log.e("FitCheck", "photo save failed", e)
            }
        }
        _items.update { it + ClosetItem(id, name, category, color, style) }
        saveItems()
    }

    fun removeItem(id: String) {
        File(dir, "$id.jpg").delete()
        _photos.update { it - id }
        _items.update { list -> list.filterNot { it.id == id } }
        saveItems()
    }

    suspend fun tagPhoto(bitmap: Bitmap): ItemTags? =
        try {
            generator.tagItem(bitmap)
        } catch (e: Exception) {
            Log.e("FitCheck", "tag failed", e)
            null
        }

    fun generate(occasion: String) {
        val current = _items.value
        val hasPair = current.any { it.category == "Top" } &&
                current.any { it.category == "Bottom" }
        val hasFull = current.any { it.category == "Full outfit" }
        if (!hasPair && !hasFull) {
            _state.value = OutfitUiState.Error(
                "Add a Top and a Bottom, or a Full outfit piece first."
            )
            return
        }
        viewModelScope.launch {
            _state.value = OutfitUiState.Loading
            _state.value = try {
                OutfitUiState.Success(generator.generate(current, occasion))
            } catch (e: Exception) {
                Log.e("FitCheck", "generate failed", e)
                OutfitUiState.Error("Could not generate outfits. Check internet and try again.")
            }
        }
    }
}