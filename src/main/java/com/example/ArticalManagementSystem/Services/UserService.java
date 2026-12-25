package com.example.ArticalManagementSystem.Services;

import com.example.ArticalManagementSystem.Repositories.UserRepository;
import com.example.ArticalManagementSystem.dtos.request.UserDto;
import com.example.ArticalManagementSystem.entities.Roles;
import com.example.ArticalManagementSystem.entities.UserEntity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.Optional;

@Service
public class UserService implements UserDetailsService {
    private UserRepository userRepository;
    private BCryptPasswordEncoder bCryptPasswordEncoder;
    public UserService(UserRepository userRepository, BCryptPasswordEncoder bCryptPasswordEncoder) {
        this.userRepository = userRepository;
        this.bCryptPasswordEncoder = bCryptPasswordEncoder;
    }

    public UserEntity findAllByUsername(String username) {
        return userRepository
                .findByUsernameAndEnabled(username,true)
                .orElseThrow(()-> new UsernameNotFoundException("User Not Found"));
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
         UserEntity userEntity = findAllByUsername(username);

         return User.builder()
                 .username(userEntity.getUsername())
                 .password(
                userEntity.getPassword() == null
                        ? ""
                        : userEntity.getPassword()
                 )
                 .roles(userEntity.getRole().name())
                 .build();
    }

    public Boolean addUser(UserDto userDto) {
                String username = userDto.username();
                String password = userDto.password();
                Boolean enable = userDto.enable();
                Roles role = userDto.roles();

                UserEntity userEntity = new UserEntity();
                userEntity.setUsername(username);
                userEntity.setRole(Roles.USER);
                userEntity.setEmail(userDto.email());
                userEntity.setPassword(bCryptPasswordEncoder.encode(password));
                userEntity.setEnabled(enable);

                userRepository.save(userEntity);

                return true;
    }

    public UserEntity saveOrGetGoogleUser(
            String googleId,
            String email,
            String username) {

        Optional<UserEntity> existingUser =
                userRepository.findByGoogleId(googleId);

        if (existingUser.isPresent()) {
            return existingUser.get();
        }

        // Same email असलेले account असेल तर
        // सुरक्षित account linking आवश्यक आहे
        if (userRepository.findByEmail(email).isPresent()) {
            throw new IllegalStateException(
                    "Account linking required"
            );
        }

        UserEntity user = new UserEntity();

        user.setUsername(username);
        user.setEmail(email);
        user.setPassword(null);
        user.setGoogleId(googleId);
        user.setRole(Roles.USER);
        user.setEnabled(true);

        return userRepository.save(user);
    }

}
