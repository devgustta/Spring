package com.example.TODOSIMPLE.services;


import com.example.TODOSIMPLE.models.Task;
import com.example.TODOSIMPLE.models.User;
import com.example.TODOSIMPLE.repositories.TaskRepository;
import com.example.TODOSIMPLE.repositories.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.xml.datatype.DatatypeConfigurationException;
import java.util.List;
import java.util.Optional;

@Service
public class TaskService {

    @Autowired
    UserService userService;

    @Autowired
    TaskRepository taskRepository;

    public Task findById(Long id){
        Optional<Task> task = taskRepository.findById(id);
        return task.orElseThrow(() -> new RuntimeException(
                "Tarefa não encontrada! id:" + id
        ));
    }

    public List<Task> findAllByUserId(Long id){
        List<Task> tasks = taskRepository.findByUser_Id(id);
        return tasks;
    }

    @Transactional
    public Task create(Task obj){
        User user = userService.findById(obj.getUser().getId()); // procura o user, para relacionar a task
        obj.setId(null);
        obj.setUser(user);
        obj = taskRepository.save(obj);
        return obj;
    }

    @Transactional
    public Task update(Task obj){
        Task newObj = findById(obj.getId()); // procura o id da task
        newObj.setDescription(obj.getDescription());
        return taskRepository.save(newObj);
    }

    public void delete(Long id){
        findById(id);
        try{
            taskRepository.deleteById(id); // temos que usar esse try, já que temos uma chave estrangeira de user em task e pod causar problema ess exclusão sem excluir as tasks primeiro
        } catch (Exception e) {
            throw new RuntimeException( "Não é possível excluir pois há entidades relacionadas");
        }
    }


}
