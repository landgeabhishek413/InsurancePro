// package com.example.miniproject.repository;

// public class UserRepository {
    
// }

package com.example.miniproject.repository;

import com.example.miniproject.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByUsername(String username);
}
