package ir.aut.todo.repository;

import ir.aut.todo.repository.memory.InMemoryTaskListRepository;

class InMemoryTaskListRepositoryTest extends TaskListRepositoryContractTest {

    @Override
    TaskListRepository createRepository() {
        return new InMemoryTaskListRepository();
    }
}
