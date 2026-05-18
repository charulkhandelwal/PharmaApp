import android.content.Context
import android.util.Log
import com.example.pharmaapp.Api.ApiService
import com.example.pharmaapp.utils.SessionManager
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object ApiClient {

    private const val BASE_URL = "https://healthcare-backend-hnc4.onrender.com/v1/"

    fun getClient(context: Context): ApiService {

        val sessionManager = SessionManager(context.applicationContext)

        val interceptor = Interceptor { chain ->
            val requestBuilder = chain.request().newBuilder()

            val token = sessionManager.getToken()
            Log.d("TOKEN_API", "Token: $token")

            if (!token.isNullOrEmpty()) {
                requestBuilder.addHeader("Authorization", "Bearer $token")
            }

            chain.proceed(requestBuilder.build())
        }

        /*val interceptor = Interceptor { chain ->
            val requestBuilder = chain.request().newBuilder()

            // Hardcoded token for testing (Remove quotes inside the string)
            val token = "eyJhbGciOiJIUzUxMiIsInR5cCI6IkpXVCJ9.eyJfaWQiOiI2OWZjMTQyMjRkNGU4ZjQxZGFmNWM3ZjciLCJyb2xlIjoicGhhcm1hY3kiLCJzdGF0dXMiOiJhY3RpdmUiLCJpYXQiOjE3NzgxMjc5MzQsImV4cCI6MTc3ODkxNDQ3OX0.lQ0YBZvG5tDkasqLjjXEBfGEvGq5w0KedjfEyWXojfJSRTLQWIpIona_ElaQqMOpSIYjN6TUICuLQMHl1CI8Vg"

            // 🚀 Yahan sirf ek baar "Bearer " check karein
            if (token.isNotEmpty()) {
                requestBuilder.header("Authorization", "Bearer $token")
            }

            chain.proceed(requestBuilder.build())
        }*/
        val client = OkHttpClient.Builder()
            .addInterceptor(interceptor)
            .build()

        val retrofit = Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()

        return retrofit.create(ApiService::class.java)
    }
}