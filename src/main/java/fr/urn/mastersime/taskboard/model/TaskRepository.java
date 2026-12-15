package fr.urn.mastersime.taskboard.model;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.TreeMap;

import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.faces.context.FacesContext;
import jakarta.servlet.ServletContext;

@ApplicationScoped
public class TaskRepository {
    private final TreeMap<Integer, Task> tasks = new TreeMap<>();
    private int nextId = 1;

    @PostConstruct
    public void loadTasks() {
        FacesContext facesContext = FacesContext.getCurrentInstance();
        if (facesContext == null) {
            return;
        }

        Object context = facesContext.getExternalContext().getContext();
        if (!(context instanceof ServletContext servletContext)) {
            return;
        }

        String realPath = servletContext.getRealPath("/WEB-INF/tasks.txt");
        if (realPath == null) {
            return;
        }

        try (BufferedReader reader = Files.newBufferedReader(Path.of(realPath), StandardCharsets.UTF_8)) {
            String line;
            while ((line = reader.readLine()) != null) {
                loadTask(line);
            }
        } catch (IOException exception) {
            throw new IllegalStateException("Impossible de lire /WEB-INF/tasks.txt", exception);
        }
    }

    public synchronized Task add(String name, String description, Task.Status status) {
        Task task = new Task(nextId++, name, description, status);
        tasks.put(task.getId(), task);
        return task;
    }

    public synchronized Task findById(int id) {
        return tasks.get(id);
    }

    public synchronized List<Task> findByStatus(Task.Status status) {
        List<Task> result = new ArrayList<>();
        if (status == null) {
            return result;
        }

        for (Task task : tasks.values()) {
            if (task.getStatus() == status) {
                result.add(task);
            }
        }
        return result;
    }

    public synchronized boolean update(Task task) {
        if (task == null || !tasks.containsKey(task.getId())) {
            return false;
        }
        tasks.put(task.getId(), task);
        return true;
    }

    public synchronized boolean delete(int id) {
        return tasks.remove(id) != null;
    }

    private void loadTask(String line) {
        int firstComma = line.indexOf(',');
        int secondComma = firstComma < 0 ? -1 : line.indexOf(',', firstComma + 1);
        int lastComma = line.lastIndexOf(',');
        if (firstComma <= 0 || secondComma <= firstComma || lastComma <= secondComma) {
            return;
        }

        try {
            int id = Integer.parseInt(line.substring(0, firstComma).trim());
            String name = line.substring(firstComma + 1, secondComma).trim();
            String description = line.substring(secondComma + 1, lastComma).trim();
            Task.Status status = Task.Status.valueOf(line.substring(lastComma + 1).trim());
            if (id <= 0 || name.isEmpty() || tasks.containsKey(id)) {
                return;
            }

            tasks.put(id, new Task(id, name, description, status));
            nextId = Math.max(nextId, id + 1);
        } catch (IllegalArgumentException exception) {
            return;
        }
    }
}