import type { User } from '../types/users';

// Service Interface providing user-related operations
export interface IUserService {
  getUsers(): Promise<User[]>;
  getUserById(id: number): Promise<User | undefined>;
}

// Service Implementation, could be replaced with real API calls
export class UserService implements IUserService {
  private apiUrl: string;

  constructor(apiUrl: string = '/api/users') {
    this.apiUrl = apiUrl;
  }

  // Promise-based method to fetch users
  async getUsers(): Promise<User[]> {
    // Mock implementation - replace with real API call
    // Real API call would use: const response = await fetch(this.apiUrl);
    return new Promise((resolve) => {
      setTimeout(() => {
        resolve([
          { id: 1, name: 'John Doe', img: 'https://i.pravatar.cc/150?img=1', likes: ['coffee', 'juice'] },
          { id: 2, name: 'Jane Smith', img: 'https://i.pravatar.cc/150?img=2', likes: ['tea', 'water'] },
          { id: 3, name: 'Bob Johnson', img: 'https://i.pravatar.cc/150?img=3', likes: ['coffee', 'soda'] },
        ]);
      }, 500);
    });

    // Real API call would look like:
    // const response = await fetch(this.apiUrl);
    // return response.json();
  }

  async getUserById(id: number): Promise<User | undefined> {
    const users = await this.getUsers();
    return users.find(user => user.id === id);
  }
}
