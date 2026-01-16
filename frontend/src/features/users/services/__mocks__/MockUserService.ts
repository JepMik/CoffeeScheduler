import type { IUserService } from '../UserService';
import type { User } from '../../types/users';

export class MockUserService implements IUserService {
     private mockUsers: User[] = [
    { id: 1, name: 'Test User', img: 'test.jpg', likes: ['coffee'] },
    { id: 2, name: 'Jane Doe', img: 'jane.jpg', likes: ['tea', 'water'] },
  ];

  async getUsers(): Promise<User[]> {
    return Promise.resolve(this.mockUsers);
  }

  async getUserById(id: number): Promise<User | undefined> {
    return Promise.resolve(this.mockUsers.find(u => u.id === id));
  }

  // Helper methods for testing
  setMockUsers(users: User[]) {
    this.mockUsers = users;
  }

  simulateError() {
    throw new Error('Test error');
  }
}

