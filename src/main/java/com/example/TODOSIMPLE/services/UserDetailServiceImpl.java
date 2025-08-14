package com.example.TODOSIMPLE.services;

import com.example.TODOSIMPLE.models.User;
import com.example.TODOSIMPLE.repositories.UserRepository;
import com.example.TODOSIMPLE.security.UserSpringSecurity;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Objects;

@Service
public class UserDetailServiceImpl implements UserDetailsService {

    @Autowired
    private UserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException { // 1  o primeiro ligar que o spring manda o login depois de interceptar o mesmo
        User user = this.userRepository.findByUsername(username);
        if(Objects.isNull(user)){
            throw new UsernameNotFoundException("Usuario não encontrado");
        }
        return new UserSpringSecurity(user.getId(), user.getProfiles(), user.getPassword(), user.getUsername()); /*retornamos a criação do nosso user detail para as futuras
                                                                                                                   requisições serem feitas */
    }
}
