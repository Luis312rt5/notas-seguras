package com.bezkoder.springjwt.security;

import com.bezkoder.springjwt.models.User;
import com.bezkoder.springjwt.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

@Service
public class LoginAttemptService {

    private static final int MAX_ATTEMPTS = 5;
    private static final long LOCK_TIME_DURATION = 15; // minutos

    @Autowired
    private UserRepository userRepository;

    // Incrementar intentos fallidos
    public void loginFailed(String username) {
        User user = userRepository.findByUsername(username).orElse(null);

        if (user != null) {
            int attempts = user.getFailedAttempts() + 1;
            user.setFailedAttempts(attempts);

            if (attempts >= MAX_ATTEMPTS) {
                user.setAccountLocked(true);
                user.setLockTime(LocalDateTime.now());
            }

            userRepository.save(user);
        }
    }

    // Resetear intentos fallidos (login exitoso)
    public void loginSucceeded(String username) {
        User user = userRepository.findByUsername(username).orElse(null);

        if (user != null) {
            user.setFailedAttempts(0);
            user.setAccountLocked(false);
            user.setLockTime(null);
            userRepository.save(user);
        }
    }

    // Verificar si el usuario está bloqueado
    public boolean isBlocked(String username) {
        User user = userRepository.findByUsername(username).orElse(null);

        if (user == null) {
            return false;
        }

        if (user.isAccountLocked()) {
            // Verificar si han pasado 15 minutos
            if (user.getLockTime() != null) {
                long minutesPassed = ChronoUnit.MINUTES.between(user.getLockTime(), LocalDateTime.now());

                if (minutesPassed >= LOCK_TIME_DURATION) {
                    // Desbloquear automáticamente
                    user.setAccountLocked(false);
                    user.setFailedAttempts(0);
                    user.setLockTime(null);
                    userRepository.save(user);
                    return false;
                }

                return true;
            }
        }

        return false;
    }

    // Obtener tiempo restante de bloqueo
    public long getRemainingLockTime(String username) {
        User user = userRepository.findByUsername(username).orElse(null);

        if (user != null && user.isAccountLocked() && user.getLockTime() != null) {
            long minutesPassed = ChronoUnit.MINUTES.between(user.getLockTime(), LocalDateTime.now());
            long remaining = LOCK_TIME_DURATION - minutesPassed;
            return remaining > 0 ? remaining : 0;
        }

        return 0;
    }
}