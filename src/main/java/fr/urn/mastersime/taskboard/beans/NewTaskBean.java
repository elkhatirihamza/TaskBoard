package fr.urn.mastersime.taskboard.beans;

import fr.urn.mastersime.taskboard.model.Task;
import fr.urn.mastersime.taskboard.model.TaskRepository;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Named("newTask")
@RequestScoped
public class NewTaskBean {
    @NotBlank(message = "Name is required.")
    @Size(max = 50, message = "Name must be 50 characters or fewer.")
    private String name;

    @NotBlank(message = "The description is required.")
    @Size(max = 250, message = "Description must be 250 characters or fewer.")
    private String description;

    @NotNull(message = "Please select a status.")
    private Task.Status status = Task.Status.TODO;

    @Inject
    private TaskRepository taskRepository;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Task.Status getStatus() {
        return status;
    }

    public void setStatus(Task.Status status) {
        this.status = status;
    }

    public Task.Status[] getStatuses() {
        return Task.Status.values();
    }

    public String create() {
        taskRepository.add(name, description, status);
        return "tasks?faces-redirect=true";
    }
}