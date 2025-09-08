package com.notas.notas_seguras.controller;

import com.notas.notas_seguras.entity.Note;
import com.notas.notas_seguras.entity.User;
import com.notas.notas_seguras.repository.NoteRepository;
import com.notas.notas_seguras.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/notes")
public class NoteController {

    @Autowired
    private NoteRepository noteRepository;

    @Autowired
    private UserRepository userRepository;

    // Crear una nota
    @PostMapping
    public Note createNote(@RequestBody Note note, Authentication authentication) {
        String email = authentication.getName();
        User user = userRepository.findByEmail(email).orElseThrow();
        note.setOwner(user);
        return noteRepository.save(note);
    }

    // Listar mis notas
    @GetMapping
    public List<Note> getMyNotes(Authentication authentication) {
        String email = authentication.getName();
        User user = userRepository.findByEmail(email).orElseThrow();
        return noteRepository.findByOwner(user);
    }
}
