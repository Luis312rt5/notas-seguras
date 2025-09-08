package com.notas.notas_seguras.security;

import com.notas.notas_seguras.entity.User;
import com.notas.notas_seguras.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.event.EventListener;
import org.springframework.security.authentication.event.AuthenticationFailureBadCredentialsEvent;
import org.springframework.security.authentication.event.AuthenticationSuccessEvent;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
public class LoginAttemptService {

    @Autowired
    private UserRepository userRepository;

    private static final int MAX_FAILED_ATTEMPTS = 5;
    private static final int LOCK_TIME_DURATION_MINUTES = 10;

    @EventListener
    public void onAuthenticationFailure(AuthenticationFailureBadCredentialsEvent event) {
        String email = (String) event.getAuthentication().getPrincipal();

        userRepository.findByEmail(email).ifPresent(user -> {
            int newFails = user.getFailedAttempts() + 1;
            user.setFailedAttempts(newFails);

            if (newFails >= MAX_FAILED_ATTEMPTS) {
                user.setAccountNonLocked(false);
                user.setLockTime(LocalDateTime.now()); // 👈 guardamos cuándo se bloqueó
            }

            userRepository.save(user);
        });
    }

    @EventListener
    public void onAuthenticationSuccess(AuthenticationSuccessEvent event) {
        String email = event.getAuthentication().getName();

        userRepository.findByEmail(email).ifPresent(user -> {
            // Si estaba bloqueado, revisamos si ya pasó el tiempo
            if (!user.isAccountNonLocked()) {
                if (user.getLockTime() != null) {
                    LocalDateTime unlockTime = user.getLockTime().plusMinutes(LOCK_TIME_DURATION_MINUTES);
                    if (LocalDateTime.now().isAfter(unlockTime)) {
                        user.setAccountNonLocked(true);
                        user.setFailedAttempts(0);
                        user.setLockTime(null);
                    }
                }
            } else {
                // Si estaba bien, reseteamos el contador normal
                user.setFailedAttempts(0);
            }

            userRepository.save(user);
        });
    }
}
