package com.example.habbittracker.data.remote

import com.example.habbittracker.data.remote.dto.LoginRequest
import com.example.habbittracker.data.remote.dto.RegisterRequest
import kotlinx.coroutines.runBlocking
import okhttp3.*
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.*
import org.junit.Test

class AuthRoutesTest {
    @Test fun publicRequestsUseHttpsWithoutSession() = runBlocking {
        val sent = mutableListOf<Request>()
        val client = OkHttpClient.Builder().addInterceptor { chain ->
            val request = chain.request()
            sent.add(request)
            Response.Builder().request(request).protocol(Protocol.HTTP_1_1)
                .code(200).message("OK")
                .body("""{"token":"test","user":{"id":"1","nickname":"Demo","email":"a@example.org","role":"USER"}}""".toResponseBody())
                .build()
        }.build()
        val api = RetrofitClient.createAuthApi(client)
        assertEquals("test", api.register(RegisterRequest("a@example.org", "Demo", "example")).token)
        assertEquals("test", api.login(LoginRequest("a@example.org", "example")).token)
        assertEquals(listOf("https://api.coinhabit.komarovdev.ru/api/auth/register",
            "https://api.coinhabit.komarovdev.ru/api/auth/login"), sent.map { it.url.toString() })
        sent.forEach {
            assertEquals("POST", it.method)
            assertNull(it.header("Authorization"))
        }
    }
}
