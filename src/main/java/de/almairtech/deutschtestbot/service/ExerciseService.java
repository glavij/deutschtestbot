package de.almairtech.deutschtestbot.service;

import de.almairtech.deutschtestbot.model.Exercise;
import de.almairtech.deutschtestbot.repository.ExerciseRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ExerciseService {

    private final ExerciseRepository repository;

    public ExerciseService(ExerciseRepository repository) {
        this.repository = repository;
    }

    public List<Exercise> getExercises(String level, String skill) {
        return repository.findByLevelAndSkill(level, skill);
    }

    public void saveExercise(Exercise exercise) {
        repository.save(exercise);
    }

    public long countExercises() {
        return repository.count();
    }
}
