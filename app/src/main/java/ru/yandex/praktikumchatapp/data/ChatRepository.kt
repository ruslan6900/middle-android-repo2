package ru.yandex.praktikumchatapp.data

import kotlinx.coroutines.flow.Flow

import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*

class ChatRepository(
    private val api: ChatApi = ChatApi()
) {
    fun getReplyMessage(): Flow<String> {
        return api.getReply()
            .retryWhen { cause, attempt ->
                if (attempt < 3 && cause is Exception) {
                    delay(1000L * (1 shl attempt.toInt()))
                    true
                } else {
                    false
                }
            }
            .catch {
                emit("Не удалось получить ответ после нескольких попыток")
                delay(5000)
                emitAll(getReplyMessage())
            }
    }
}