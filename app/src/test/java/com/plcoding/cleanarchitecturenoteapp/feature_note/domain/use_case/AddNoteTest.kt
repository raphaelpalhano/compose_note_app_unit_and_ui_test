package com.plcoding.cleanarchitecturenoteapp.feature_note.domain.use_case

import com.plcoding.cleanarchitecturenoteapp.feature_note.domain.data.repository.FakeNoteRepository
import com.plcoding.cleanarchitecturenoteapp.feature_note.domain.model.Note
import kotlinx.coroutines.runBlocking
import org.junit.Before
import org.junit.Test
import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.flow.first


class AddNoteTest {

    private lateinit var fakeNoteRepository: FakeNoteRepository
    private lateinit var addNote: AddNote

    @Before
    fun setup() {
        fakeNoteRepository = FakeNoteRepository()
        addNote = AddNote(fakeNoteRepository)
    }


    @Test
    fun `I can add note with success` () = runBlocking {
        addNote(Note(title = "test", color = 10, timestamp = 10L, content = "test unit"))
        val notes = fakeNoteRepository.getNotes().first()
        assertThat(notes.size).isEqualTo(1)
        assertThat(notes[0].title).isEqualTo("test")
        assertThat(notes[0].color).isEqualTo(10)
        assertThat(notes[0].timestamp).isEqualTo(10L)
        assertThat(notes[0].content).isEqualTo("test unit")
    }

}