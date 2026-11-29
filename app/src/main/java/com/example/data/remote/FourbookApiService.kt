package com.example.data.remote

import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.Cookie
import okhttp3.CookieJar
import okhttp3.HttpUrl
import okhttp3.Interceptor
import okhttp3.MultipartBody
import okhttp3.OkHttpClient
import okhttp3.RequestBody
import okhttp3.Response as OkHttpResponse
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.*
import java.util.concurrent.TimeUnit
import javax.crypto.Cipher
import javax.crypto.spec.IvParameterSpec
import javax.crypto.spec.SecretKeySpec

// ----------------------------------------------------
// Models for SDN 4 Pintar Server API (https://sdn4putrajawa.my.id)
// ----------------------------------------------------

data class RemoteAuthRequest(
    val username: String,
    val password: String
)

data class RemoteRegisterRequest(
    val username: String,
    val password: String,
    val fullName: String,
    val role: String,
    val studentNumber: String,
    val avatarColor: String = "0xFF1877F2",
    val avatarIcon: String = "messi_kid",
    val bio: String = ""
)

data class RemoteSwitchUserRequest(
    val userId: Long
)

data class RemoteAuthResponse(
    val status: Boolean = false,
    val success: Boolean = false,
    val message: String? = null,
    val user: RemoteUserItem? = null,
    val data: RemoteAuthData? = null
)

data class RemoteAuthData(
    val user: RemoteUserItem? = null
)

data class RemoteUsersResponse(
    val status: Boolean = false,
    val success: Boolean = false,
    val message: String? = null,
    val data: RemoteUsersData? = null
)

data class RemoteUsersData(
    val all_users: List<RemoteUserItem>? = null,
    val user: RemoteUserItem? = null
)

data class RemoteUserItem(
    val id: Long = 0,
    val username: String = "",
    val password: String = "",
    val fullName: String = "",
    val role: String = "MURID",
    val studentNumber: String? = null,
    val avatarColor: String? = null,
    val avatarIcon: String? = null,
    val bio: String? = null,
    val customPhotoUri: String? = null
)

data class RemoteComment(
    val id: Long = 0,
    val userId: Long = 0,
    val userName: String = "",
    val userRole: String = "MURID",
    val userAvatarColor: String? = null,
    val userPhotoUri: String? = null,
    val commentText: String? = null,
    val text: String? = null,
    val timestamp: Long = 0L
)

data class RemotePost(
    val id: Long = 0,
    val uploaderId: Long = 0,
    val uploaderName: String = "",
    val uploaderRole: String = "MURID",
    val uploaderAvatarColor: String? = null,
    val uploaderAvatarIcon: String? = null,
    val uploaderPhotoUri: String? = null,
    val title: String? = null,
    val description: String? = null,
    val category: String? = null,
    val feeling: String? = null,
    val postType: String? = null,
    val mediaUri: String? = null,
    val mediaType: String? = null,
    val embedUrl: String? = null,
    val likeCount: Int = 0,
    val timestamp: Long = 0L,
    val comments: List<RemoteComment>? = null
)

data class RemotePostsResponse(
    val status: Boolean = false,
    val success: Boolean = false,
    val message: String? = null,
    val posts: List<RemotePost>? = null,
    val data: RemotePostsData? = null
)

data class RemotePostsData(
    val posts: List<RemotePost>? = null
)

data class RemoteCreatePostRequest(
    val title: String,
    val description: String,
    val category: String = "Umum",
    val postType: String = "TEXT_STATUS",
    val mediaUri: String = "",
    val embedUrl: String = "",
    val uploaderId: Long = 0,
    val uploaderName: String = "",
    val uploaderRole: String = "MURID",
    val uploaderAvatarColor: String = "0xFF1877F2",
    val uploaderAvatarIcon: String = "student"
)

data class RemoteCreatePostResponse(
    val status: Boolean = false,
    val success: Boolean = false,
    val message: String? = null,
    val data: RemoteCreatePostData? = null
)

data class RemoteCreatePostData(
    val post: RemotePost? = null
)

data class RemoteToggleReactionRequest(
    val postId: Long,
    val reaction: String = "LIKE",
    val userId: Long = 0
)

data class RemoteAddCommentRequest(
    val postId: Long,
    val commentText: String,
    val userId: Long = 0
)

data class RemoteDeletePostRequest(
    val postId: Long,
    val userId: Long = 0
)

data class RemoteApiResponse(
    val status: Boolean = false,
    val success: Boolean = false,
    val message: String? = null
)

data class RemoteAppVersionInfo(
    val versionCode: Int = 1,
    val versionName: String = "1.0",
    val apkUrl: String = "https://github.com/esdecikuya-4/SDN4-Pintar/releases/latest/download/sdn4pintar.apk",
    val apkSizeMb: String = "25 MB",
    val releaseNotes: String = "",
    val releaseDate: String = "",
    val forceUpdate: Boolean = false
)

data class RemoteAppVersionResponse(
    val status: Boolean = false,
    val success: Boolean = false,
    val message: String? = null,
    val data: RemoteAppVersionInfo? = null
)

data class RemoteAnnouncementItem(
    val id: Long = 0,
    val title: String = "",
    val content: String = "",
    val category: String = "UMUM",
    val targetGrade: String = "Semua Kelas",
    val authorName: String = "Teten Kurniawan",
    val authorRole: String = "Guru",
    val isPinned: Boolean = false,
    val createdAt: Long = 0L
)

data class RemoteAnnouncementsData(
    val announcements: List<RemoteAnnouncementItem>? = null
)

data class RemoteAnnouncementsResponse(
    val status: Boolean = false,
    val success: Boolean = false,
    val data: RemoteAnnouncementsData? = null
)

data class RemoteCreateAnnouncementRequest(
    val title: String,
    val content: String,
    val category: String,
    val targetGrade: String,
    val authorName: String,
    val isPinned: Boolean = false
)

data class RemoteLearningMaterialItem(
    val id: Long = 0,
    val title: String = "",
    val subject: String = "IPAS",
    val gradeLevel: String = "Kelas 4",
    val summary: String = "",
    val contentBody: String = "",
    val keyPoints: String = "",
    val mediaUrl: String = "",
    val teacherName: String = "Teten Kurniawan",
    val estimatedMinutes: Int = 10,
    val createdAt: Long = 0L
)

data class RemoteMaterialsData(
    val materials: List<RemoteLearningMaterialItem>? = null
)

data class RemoteMaterialsResponse(
    val status: Boolean = false,
    val success: Boolean = false,
    val data: RemoteMaterialsData? = null
)

data class RemoteCreateMaterialRequest(
    val title: String,
    val subject: String,
    val gradeLevel: String,
    val summary: String,
    val contentBody: String,
    val keyPoints: String = "",
    val mediaUrl: String = "",
    val teacherName: String = "Teten Kurniawan",
    val estimatedMinutes: Int = 10
)

data class RemoteSaveHabitRequest(
    val studentId: Long,
    val studentName: String,
    val gradeLevel: String,
    val date: String,
    val readBook15Min: Boolean,
    val prayersOrWorship: Boolean,
    val homeworkDone: Boolean,
    val helpedParents: Boolean,
    val parentOrTeacherNote: String
)

data class RemoteDailyHabitItem(
    val id: Long = 0,
    val studentId: Long = 0,
    val studentName: String = "",
    val gradeLevel: String = "Kelas 4",
    val date: String = "",
    val readBook15Min: Boolean = false,
    val prayersOrWorship: Boolean = false,
    val homeworkDone: Boolean = false,
    val helpedParents: Boolean = false,
    val parentOrTeacherNote: String = "",
    val updatedAt: Long = 0L
)

data class RemoteHabitsData(
    val habits: List<RemoteDailyHabitItem>? = null
)

data class RemoteHabitsResponse(
    val status: Boolean = false,
    val success: Boolean = false,
    val data: RemoteHabitsData? = null
)

data class RemoteDeleteSchoolItemRequest(
    val id: Long = 0,
    val title: String = ""
)

// ----------------------------------------------------
// Retrofit Service Interface
// ----------------------------------------------------

interface FourbookApiService {
    @GET("api/version.php")
    suspend fun checkAppVersion(): Response<RemoteAppVersionResponse>

    @POST("api/auth.php?action=login")
    suspend fun login(@Body request: RemoteAuthRequest): Response<RemoteAuthResponse>

    @POST("api/auth.php?action=register")
    suspend fun register(@Body request: RemoteRegisterRequest): Response<RemoteAuthResponse>

    @POST("api/auth.php?action=switch_user")
    suspend fun switchUser(@Body request: RemoteSwitchUserRequest): Response<RemoteAuthResponse>

    @GET("api/auth.php?action=get_current")
    suspend fun getAllUsers(): Response<RemoteUsersResponse>

    @GET("api/posts.php?action=get_posts")
    suspend fun getPosts(): Response<RemotePostsResponse>

    @POST("api/posts.php?action=create_post")
    suspend fun createPost(@Body request: RemoteCreatePostRequest): Response<RemoteCreatePostResponse>

    @Multipart
    @POST("api/posts.php?action=create_post")
    suspend fun createPostMultipart(
        @Part("title") title: RequestBody,
        @Part("description") description: RequestBody,
        @Part("category") category: RequestBody,
        @Part("postType") postType: RequestBody,
        @Part("embedUrl") embedUrl: RequestBody,
        @Part("uploaderId") uploaderId: RequestBody,
        @Part("uploaderName") uploaderName: RequestBody,
        @Part("uploaderRole") uploaderRole: RequestBody,
        @Part("uploaderAvatarColor") uploaderAvatarColor: RequestBody,
        @Part("uploaderAvatarIcon") uploaderAvatarIcon: RequestBody,
        @Part mediaFile: MultipartBody.Part?
    ): Response<RemoteCreatePostResponse>

    @POST("api/posts.php?action=toggle_reaction")
    suspend fun toggleReaction(@Body request: RemoteToggleReactionRequest): Response<RemoteApiResponse>

    @POST("api/posts.php?action=add_comment")
    suspend fun addComment(@Body request: RemoteAddCommentRequest): Response<RemoteApiResponse>

    @POST("api/posts.php?action=delete_post")
    suspend fun deletePost(@Body request: RemoteDeletePostRequest): Response<RemoteApiResponse>

    @GET("api/announcements.php?action=list")
    suspend fun getAnnouncements(): Response<RemoteAnnouncementsResponse>

    @POST("api/announcements.php?action=create")
    suspend fun createAnnouncement(@Body request: RemoteCreateAnnouncementRequest): Response<RemoteApiResponse>

    @POST("api/announcements.php?action=delete")
    suspend fun deleteAnnouncement(@Body request: RemoteDeleteSchoolItemRequest): Response<RemoteApiResponse>

    @GET("api/materials.php?action=list")
    suspend fun getLearningMaterials(): Response<RemoteMaterialsResponse>

    @POST("api/materials.php?action=create")
    suspend fun createLearningMaterial(@Body request: RemoteCreateMaterialRequest): Response<RemoteApiResponse>

    @POST("api/materials.php?action=delete")
    suspend fun deleteLearningMaterial(@Body request: RemoteDeleteSchoolItemRequest): Response<RemoteApiResponse>

    @GET("api/habits.php?action=list")
    suspend fun getDailyHabits(): Response<RemoteHabitsResponse>

    @POST("api/habits.php?action=save")
    suspend fun saveDailyHabit(@Body request: RemoteSaveHabitRequest): Response<RemoteApiResponse>
}

// ----------------------------------------------------
// Persistent In-Memory CookieJar for PHP Session (PHPSESSID)
// ----------------------------------------------------

class FourbookCookieJar : CookieJar {
    private val cookieStore = mutableListOf<Cookie>()

    override fun saveFromResponse(url: HttpUrl, cookies: List<Cookie>) {
        synchronized(cookieStore) {
            cookieStore.removeAll { existing ->
                cookies.any { it.name == existing.name && it.matches(url) }
            }
            cookieStore.addAll(cookies)
        }
    }

    override fun loadForRequest(url: HttpUrl): List<Cookie> {
        val now = System.currentTimeMillis()
        return synchronized(cookieStore) {
            cookieStore.removeAll { it.expiresAt < now }
            cookieStore.filter { it.matches(url) }
        }
    }

    fun hasSession(): Boolean {
        val now = System.currentTimeMillis()
        return synchronized(cookieStore) {
            cookieStore.any { it.name == "PHPSESSID" && it.expiresAt >= now }
        }
    }

    fun clear() {
        synchronized(cookieStore) {
            cookieStore.clear()
        }
    }
}

// ----------------------------------------------------
// InfinityFree Anti-Bot AES Cookie Challenge Interceptor
// ----------------------------------------------------

class InfinityFreeChallengeInterceptor(
    private val cookieJar: FourbookCookieJar
) : Interceptor {

    private val challengeLock = Any()

    override fun intercept(chain: Interceptor.Chain): OkHttpResponse {
        val request = chain.request()
        val response = chain.proceed(request)

        val contentType = response.header("Content-Type").orEmpty()
        if (!contentType.contains("text/html", ignoreCase = true)) {
            return response
        }

        val peekText = try {
            response.peekBody(8192).string()
        } catch (_: Exception) {
            return response
        }

        if (!peekText.contains("slowAES.decrypt")) {
            return response
        }

        val testCookieValue = solveChallenge(peekText) ?: return response
        synchronized(challengeLock) {
            val cookie = Cookie.Builder()
                .name("__test")
                .value(testCookieValue)
                .domain(request.url.host)
                .path("/")
                .expiresAt(System.currentTimeMillis() + 6L * 3600L * 1000L)
                .build()
            cookieJar.saveFromResponse(request.url, listOf(cookie))
        }

        response.close()
        return chain.proceed(request.newBuilder().build())
    }

    companion object {
        private val KEY_REGEX = Regex("""a=toNumbers\("([0-9a-fA-F]+)"\)""")
        private val IV_REGEX = Regex("""b=toNumbers\("([0-9a-fA-F]+)"\)""")
        private val CIPHER_REGEX = Regex("""c=toNumbers\("([0-9a-fA-F]+)"\)""")

        internal fun solveChallenge(html: String): String? {
            val aHex = KEY_REGEX.find(html)?.groupValues?.getOrNull(1) ?: return null
            val bHex = IV_REGEX.find(html)?.groupValues?.getOrNull(1) ?: return null
            val cHex = CIPHER_REGEX.find(html)?.groupValues?.getOrNull(1) ?: return null

            return try {
                val keyBytes = hexToBytes(aHex)
                val ivBytes = hexToBytes(bHex)
                val cipherBytes = hexToBytes(cHex)
                val cipher = Cipher.getInstance("AES/CBC/NoPadding")
                cipher.init(Cipher.DECRYPT_MODE, SecretKeySpec(keyBytes, "AES"), IvParameterSpec(ivBytes))
                bytesToHex(cipher.doFinal(cipherBytes))
            } catch (_: Exception) {
                null
            }
        }

        private fun hexToBytes(hex: String): ByteArray {
            val len = hex.length
            val data = ByteArray(len / 2)
            var i = 0
            while (i < len - 1) {
                data[i / 2] = ((Character.digit(hex[i], 16) shl 4) + Character.digit(hex[i + 1], 16)).toByte()
                i += 2
            }
            return data
        }

        private fun bytesToHex(bytes: ByteArray): String {
            val sb = StringBuilder(bytes.size * 2)
            for (b in bytes) {
                sb.append(String.format("%02x", b.toInt() and 0xFF))
            }
            return sb.toString()
        }
    }
}

// ----------------------------------------------------
// API Client Singleton
// ----------------------------------------------------

object FourbookApiClient {
    // Live Server Hosting SDN 4 Putrajawa (Portal Sakola & Pembelajaran v1.0)
    var BASE_URL: String = "https://sdn4putrajawa.my.id/"
        private set

    val cookieJar = FourbookCookieJar()

    val okHttpClient: OkHttpClient by lazy {
        val logging = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BASIC
        }
        OkHttpClient.Builder()
            .cookieJar(cookieJar)
            .addInterceptor(InfinityFreeChallengeInterceptor(cookieJar))
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .writeTimeout(15, TimeUnit.SECONDS)
            .addInterceptor(logging)
            .build()
    }

    fun updateBaseUrl(newUrl: String) {
        val formatted = if (newUrl.endsWith("/")) newUrl else "$newUrl/"
        BASE_URL = formatted
        cookieJar.clear()
        retrofitInstance = null
    }

    private var retrofitInstance: Retrofit? = null

    private fun getClient(): Retrofit {
        return retrofitInstance ?: synchronized(this) {
            val moshi = Moshi.Builder()
                .addLast(KotlinJsonAdapterFactory())
                .build()

            Retrofit.Builder()
                .baseUrl(BASE_URL)
                .client(okHttpClient)
                .addConverterFactory(MoshiConverterFactory.create(moshi))
                .build()
                .also { retrofitInstance = it }
        }
    }

    val service: FourbookApiService
        get() = getClient().create(FourbookApiService::class.java)
}
