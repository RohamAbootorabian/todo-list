package ir.aut.todo.repository;

import ir.aut.todo.repository.memory.InMemoryUserRepository;

class InMemoryUserRepositoryTest extends UserRepositoryContractTest {

    @Override
    UserRepository createRepository() {
        return new InMemoryUserRepository();
    }
}
