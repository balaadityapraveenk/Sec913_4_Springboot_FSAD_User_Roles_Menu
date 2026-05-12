package mth.services;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import mth.models.Tasks;
import mth.repository.TasksRepository;

@Service
public class TasksService {

    @Autowired
    TasksRepository tasksRepository;

    public Tasks addTask(Tasks task) {
        return tasksRepository.save(task);
    }

    public List<Tasks> listTasks() {
        return tasksRepository.findAll();
    }

    public void deleteTask(Long id) {
        tasksRepository.deleteById(id);
    }
}
