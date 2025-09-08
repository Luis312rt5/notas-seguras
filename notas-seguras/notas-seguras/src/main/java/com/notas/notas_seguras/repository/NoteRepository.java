package com.notas.notas_seguras.repository;

import com.notas.notas_seguras.entity.Note;
import com.notas.notas_seguras.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface NoteRepository extends JpaRepository<Note, Long> {
    List<Note> findByOwner(User owner);
}
