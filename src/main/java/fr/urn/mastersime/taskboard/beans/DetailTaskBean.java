package fr.urn.mastersime.taskboard.beans;

import java.io.Serializable;

import fr.urn.mastersime.taskboard.model.Task;
import fr.urn.mastersime.taskboard.model.TaskRepository;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Named("detailedTask")
@ViewScoped
public class DetailTaskBean implements Serializable {
    private static final long serialVersionUID = 1L;

    private String id;
    private int taskId;
    private boolean taskExists;

    @NotBlank(message = "Name is required.")
    @Size(max = 50, message = "Name must be 50 characters or fewer.")
    private String name;

    @NotBlank(message = "The description is required.")
    @Size(max = 250, message = "Description must be 250 characters or fewer.")
    private String description;

    @NotNull(message = "Please select a status.")
    private Task.Status status;

    @Inject
    private TaskRepository taskRepository;

    public void onload() {
        taskExists = false;
        if (id == null) {
            return;
        }

        try {
            taskId = Integer.parseInt(id.trim());
        } catch (NumberFormatException exception) {
            return;
        }
        if (taskId <= 0) {
            return;
        }

        Task task = taskRepository.findById(taskId);
        if (task == null) {
            return;
        }

        name = task.getName();
        description = task.getDescription();
        status = task.getStatus();
        taskExists = true;
    }

    public String update() {
        Task task = new Task(taskId, name, description, status);
        if (!taskRepository.update(task)) {
            taskExists = false;
            return null;
        }
        return "tasks?faces-redirect=true";
    }

    public String delete() {
        taskRepository.delete(taskId);
        return "tasks?faces-redirect=true";
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public boolean isTaskExists() {
        return taskExists;
    }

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
}