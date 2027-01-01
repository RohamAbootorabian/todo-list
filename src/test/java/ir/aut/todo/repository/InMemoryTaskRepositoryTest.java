package ir.aut.todo.repository;

import ir.aut.todo.repository.memory.InMemoryTaskRepository;

class InMemoryTaskRepositoryTest extends TaskRepositoryContractTest {

    @Override
    TaskRepository createRepository() {
        return new InMemoryTaskRepository();
    }

    @Override
    TaskCounts countsOver(TaskRepository repository) {
        return (InMemoryTaskRepository) repository;
    }
}
