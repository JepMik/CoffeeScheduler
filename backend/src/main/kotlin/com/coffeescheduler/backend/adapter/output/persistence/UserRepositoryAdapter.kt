package com.coffeescheduler.backend.adapter.output.persistence

import com.coffeescheduler.backend.domain.model.User
import com.coffeescheduler.backend.domain.port.output.UserRepository
import org.springframework.stereotype.Component

@Component
class UserRepositoryAdapter(
    private val jpaRepository: UserJpaRepository
) : UserRepository {
    
    override fun findAll(): List<User> {
        return jpaRepository.findAll().map { it.toDomainModel() }
    }
    
    override fun findById(id: Long): User? {
        return jpaRepository.findById(id).map { it.toDomainModel() }.orElse(null)
    }
    
    override fun save(user: User): User {
        val entity = user.toEntity()
        return jpaRepository.save(entity).toDomainModel()
    }
    
    override fun deleteById(id: Long) {
        jpaRepository.deleteById(id)
    }
    
    // Mappers
    private fun UserEntity.toDomainModel() = User(
        id = this.id,
        name = this.name,
        img = this.img,
        likes = this.likes
    )
    
    private fun User.toEntity() = UserEntity(
        id = this.id,
        name = this.name,
        img = this.img,
        likes = this.likes
    )
}