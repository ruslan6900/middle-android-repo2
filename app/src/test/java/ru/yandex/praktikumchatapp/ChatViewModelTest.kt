import junit.framework.TestCase.assertEquals
import junit.framework.TestCase.assertTrue
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Before
import org.junit.Test
import ru.yandex.praktikumchatapp.presentation.ChatViewModel
import ru.yandex.praktikumchatapp.presentation.Message

@ExperimentalCoroutinesApi
class ChatViewModelTest {

    private var testDispatcher: TestDispatcher = StandardTestDispatcher()

    private lateinit var viewModel: ChatViewModel

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        viewModel = ChatViewModel(isWithReplies = false)
    }

    @After
    fun teardown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `send message should update state with MyMessage`() = runTest {
        val testMessage = "Тестовый ответ"

        viewModel = ChatViewModel(isWithReplies = false)
        viewModel.setMessageText(testMessage)
        viewModel.sendMyMessage()

        val state = viewModel.state.value

        assertEquals(1, state.messages.size)

        val message = state.messages.first()

        assertTrue(message is Message.MyMessage)
        assertEquals(testMessage, (message as Message.MyMessage).text)
    }


    @Test
    fun testReceiveMessage_concurrentMessages() = runTest {
        val messagesToSend = (1..100).map { "Message $it" }
        viewModel = ChatViewModel(isWithReplies = false)

        messagesToSend.forEach { text ->
            viewModel.setMessageText(text)
            viewModel.sendMyMessage()
        }

        val state = viewModel.state.value

        assertEquals(100, state.messages.size)

        state.messages.forEachIndexed { index, message ->
            assertTrue(message is Message.MyMessage)
            assertEquals("Message ${index + 1}", (message as Message.MyMessage).text)
        }
    }
}