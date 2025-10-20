package com.bezkoder.springjwt.controllers;

import com.bezkoder.springjwt.models.Note;
import com.bezkoder.springjwt.models.User;
import com.bezkoder.springjwt.payload.request.NoteRequest;
import com.bezkoder.springjwt.payload.response.MessageResponse;
import com.bezkoder.springjwt.payload.response.NoteResponse;
import com.bezkoder.springjwt.repository.NoteRepository;
import com.bezkoder.springjwt.repository.UserRepository;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/notes")
public class NoteController {

    @Autowired
    NoteRepository noteRepository;

    @Autowired
    UserRepository userRepository;

    // Obtener el usuario actual autenticado
    private User getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
    }

    // Crear nota
    @PostMapping
    public ResponseEntity<?> createNote(@Valid @RequestBody NoteRequest noteRequest) {
        User currentUser = getCurrentUser();

        Note note = new Note(noteRequest.getTitle(), noteRequest.getContent(), currentUser);
        Note savedNote = noteRepository.save(note);

        NoteResponse response = new NoteResponse(
                savedNote.getId(),
                savedNote.getTitle(),
                savedNote.getContent(),
                currentUser.getUsername(),
                savedNote.getCreatedAt(),
                savedNote.getUpdatedAt()
        );

        return ResponseEntity.ok(response);
    }

    // Obtener todas MIS notas
    @GetMapping
    public ResponseEntity<List<NoteResponse>> getMyNotes() {
        User currentUser = getCurrentUser();

        List<Note> notes = noteRepository.findByUser(currentUser);

        List<NoteResponse> response = notes.stream()
                .map(note -> new NoteResponse(
                        note.getId(),
                        note.getTitle(),
                        note.getContent(),
                        currentUser.getUsername(),
                        note.getCreatedAt(),
                        note.getUpdatedAt()
                ))
                .collect(Collectors.toList());

        return ResponseEntity.ok(response);
    }

    // Obtener UNA nota mía
    @GetMapping("/{id}")
    public ResponseEntity<?> getNoteById(@PathVariable Long id) {
        User currentUser = getCurrentUser();

        Note note = noteRepository.findByIdAndUser(id, currentUser)
                .orElseThrow(() -> new RuntimeException("Nota no encontrada o no tienes permiso"));

        NoteResponse response = new NoteResponse(
                note.getId(),
                note.getTitle(),
                note.getContent(),
                currentUser.getUsername(),
                note.getCreatedAt(),
                note.getUpdatedAt()
        );

        return ResponseEntity.ok(response);
    }

    // Actualizar nota
    @PutMapping("/{id}")
    public ResponseEntity<?> updateNote(@PathVariable Long id,
                                        @Valid @RequestBody NoteRequest noteRequest) {
        User currentUser = getCurrentUser();

        Note note = noteRepository.findByIdAndUser(id, currentUser)
                .orElseThrow(() -> new RuntimeException("Nota no encontrada o no tienes permiso"));

        note.setTitle(noteRequest.getTitle());
        note.setContent(noteRequest.getContent());
        note.preUpdate(); // Actualiza el timestamp

        Note updatedNote = noteRepository.save(note);

        NoteResponse response = new NoteResponse(
                updatedNote.getId(),
                updatedNote.getTitle(),
                updatedNote.getContent(),
                currentUser.getUsername(),
                updatedNote.getCreatedAt(),
                updatedNote.getUpdatedAt()
        );

        return ResponseEntity.ok(response);
    }

    // Eliminar nota
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteNote(@PathVariable Long id) {
        User currentUser = getCurrentUser();

        Note note = noteRepository.findByIdAndUser(id, currentUser)
                .orElseThrow(() -> new RuntimeException("Nota no encontrada o no tienes permiso"));

        noteRepository.delete(note);

        return ResponseEntity.ok(new MessageResponse("Nota eliminada exitosamente"));
    }
}