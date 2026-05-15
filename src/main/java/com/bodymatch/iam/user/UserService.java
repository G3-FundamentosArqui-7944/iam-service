package com.bodymatch.iam.user;

import com.bodymatch.iam.role.Role;
import com.bodymatch.iam.role.RoleRepository;
import com.bodymatch.iam.role.Roles;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class UserService {
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;

    public UserService(UserRepository userRepository, RoleRepository roleRepository) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
    }

    public List<User> findAll() {
        return userRepository.findAll();
    }

    public Optional<User> findById(Long id) {
        return userRepository.findById(id);
    }

    public Optional<User> findByEmail(String email) {
        return userRepository.findByEmail(email);
    }

    @Transactional
    public Optional<User> assignRoles(Long userId, List<String> roleNames) {
        var user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + userId));
        if (roleNames == null || roleNames.isEmpty()) {
            throw new IllegalArgumentException("At least one role must be provided");
        }
        var resolved = new ArrayList<Role>();
        for (var name : roleNames) {
            var roleEnum = Roles.valueOf(name);
            var persisted = roleRepository.findByName(roleEnum)
                    .orElseThrow(() -> new IllegalArgumentException("Role not found: " + name));
            resolved.add(persisted);
        }
        user.replaceRoles(resolved);
        userRepository.save(user);
        return Optional.of(user);
    }
}
