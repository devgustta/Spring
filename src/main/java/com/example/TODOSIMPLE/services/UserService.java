package com.example.TODOSIMPLE.services;


import com.example.TODOSIMPLE.models.User;
import com.example.TODOSIMPLE.models.enums.ProfileEnum;
import com.example.TODOSIMPLE.repositories.TaskRepository;
import com.example.TODOSIMPLE.repositories.UserRepository;
import com.example.TODOSIMPLE.security.UserSpringSecurity;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
public class UserService {

    @Autowired
    BCryptPasswordEncoder bCryptPasswordEncoder;

    @Autowired
    private UserRepository userRepository;


    public User findById(Long id) {
        UserSpringSecurity userSpringSecurity = authenticated();
        if(!Objects.nonNull(userSpringSecurity)
                || (!userSpringSecurity.hasRole(ProfileEnum.ADMIN) && !id.equals(userSpringSecurity.getId())))
            throw new RuntimeException("Acesso negado");

        Optional<User> user = this.userRepository.findById(id);
        return user.orElseThrow(() -> new RuntimeException("Usuario não encontrado"));
    }

    @Transactional
    public User createUser(User obj){
        obj.setId(null); // garantindo que o id sempre é nulo na criação do usuario, para não termos problemas de um agente malicioso interferir em outro usuario
        obj.setPassword(this.bCryptPasswordEncoder.encode(obj.getPassword())); // setando a senha ja criptografada
        obj.setProfiles(Stream.of(ProfileEnum.USER.getCode()).collect(Collectors.toSet())); // garantindo que o usuario ira ser criado com a ROLE_USER, passando a lista de ROLE
        obj = userRepository.save(obj);
        return obj;
    }

    @Transactional
    public User updateUser(User obj){
        User newObj = findById(obj.getId());
        newObj.setPassword(this.bCryptPasswordEncoder.encode(obj.getPassword())); // pegando e setando a senha nova

        return userRepository.save(newObj);
    }

    public void delete(Long id){
        findById(id);
        try{
            userRepository.deleteById(id); // temos que usar esse try, já que temos uma chave estrangeira de user em task e pod causar problema ess exclusão sem excluir as tasks primeiro
        } catch (Exception e) {
            throw new RuntimeException("Não é possível excluir pois há entidades relacionadas");
        }
    }

    public static UserSpringSecurity  authenticated(){
        try{
            return (UserSpringSecurity) SecurityContextHolder.getContext().getAuthentication().getPrincipal(); // pegamos o usuario autenticado no contexto que setamos na classe Authorization
            // se retornar null é pq não tem nenhum usuario naquele contexto logado
        } catch (Exception e) {
            throw null;
        }
    }

}
