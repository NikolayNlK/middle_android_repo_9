package ru.yandex.loginapp

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class LoginViewModelTest {
    private lateinit var uselessTask1ViewModel: LoginViewModel
    private lateinit var dispatcher: TestDispatcher

    @Before
    @OptIn(ExperimentalCoroutinesApi::class)
    fun setUp() {
        dispatcher = StandardTestDispatcher()
        Dispatchers.setMain(dispatcher)

        uselessTask1ViewModel = createViewModel()
    }

    @After
    @OptIn(ExperimentalCoroutinesApi::class)
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun createViewModel() = LoginViewModel()

    private fun runViewModelTest(delegate: LoginViewModel.() -> Unit) = createViewModel().delegate()

    @Test
    fun `login() should set EmptyFieldsError on empty email or password`() = runViewModelTest {
        login("", "password")
        assertEquals(state.value, LoginScreenState.EmptyFieldsError)

        login("email", "")
        assertEquals(state.value, LoginScreenState.EmptyFieldsError)
    }

    @Test
    fun `login() should set EmailValidationError on invalid email`() = runViewModelTest {
        login("email", "password")
        assertEquals(state.value, LoginScreenState.EmailValidationError)
    }

    @Test
    fun `login() should set Loading on valid email and password`() = runViewModelTest {
        login("email@domain.com", "password")
        dispatcher.scheduler.runCurrent()

        assertEquals(state.value, LoginScreenState.Loading)
    }

    @Test
    fun `login() should set Success after Loading`() = runViewModelTest {
        login("email@domain.com", "password")
        dispatcher.scheduler.advanceUntilIdle()

        assertEquals(state.value, LoginScreenState.Success)
    }
}