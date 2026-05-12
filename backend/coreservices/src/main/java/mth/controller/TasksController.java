package mth.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import mth.models.Tasks;
import mth.services.TasksService;

@CrossOrigin(origins = "*")
@RestController
@RequestMapping("/tasks")
public class TasksController {

    @Autowired
    TasksService tasksService;

    @PostMapping("/add")
    public Object addTask(@RequestBody Tasks task) {
        return tasksService.addTask(task);
    }

    @GetMapping("/list")
    public Object listTasks() {
        return tasksService.listTasks();
    }

    @DeleteMapping("/delete/{id}")
    public Object deleteTask(@PathVariable Long id) {
        tasksService.deleteTask(id);
        return "Task deleted successfully";
    }
}
