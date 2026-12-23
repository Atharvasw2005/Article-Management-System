package com.example.ArticalManagementSystem.Services;

import com.example.ArticalManagementSystem.Repositories.UserRepository;
import com.example.ArticalManagementSystem.dtos.request.UserDto;
import com.example.ArticalManagementSystem.entities.UserEntity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Collections;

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
                 .password(userEntity.getPassword())
                 .authorities(Collections.emptyList())
                 .build();
    }

    public Boolean addUser(UserDto userDto) {
                String username = userDto.username();
                String password = userDto.password();
                Boolean enable = userDto.enable();

                UserEntity userEntity = new UserEntity();
                userEntity.setUsername(username);
                userEntity.setPassword(bCryptPasswordEncoder.encode(password));
                userEntity.setEnabled(enable);

                userRepository.save(userEntity);

                return true;
    }
}
