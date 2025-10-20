package com.bezkoder.springjwt.repository;

import com.bezkoder.springjwt.models.Note;
import com.bezkoder.springjwt.models.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface NoteRepository extends JpaRepository<Note, Long> {

    // Obtener todas las notas de un usuario
    List<Note> findByUser(User user);

    // Obtener una nota específica de un usuario (para verificar propiedad)
    Optional<Note> findByIdAndUser(Long id, User user);
}