import type { User } from '../types/users';

// Service Interface providing user-related operations
export interface IUserService {
  getUsers(): Promise<User[]>;
  getUserById(id: number): Promise<User | undefined>;
}

// Service Implementation with real API calls
export class UserService implements IUserService {
  private apiUrl: string;

  constructor(apiUrl: string = 'http://localhost:8080/api/users') {
    this.apiUrl = apiUrl;
  }

  // Fetch all users from backend
  async getUsers(): Promise<User[]> {
    try {
      console.log('Fetching users from:', this.apiUrl);
      
      const response = await fetch(this.apiUrl, {
        mode: 'cors',
        headers: {
          'Content-Type': 'application/json',
        },
      });
      
      console.log('Response status:', response.status);
      console.log('Response ok:', response.ok);
      
      if (!response.ok) {
        throw new Error(`HTTP error! status: ${response.status}`);
      }
      
      const data = await response.json();
      console.log('Received data:', data);
      return data;
    } catch (error) {
      console.error('Error fetching users:', error);
      throw error;
    }
  }

  // Fetch a single user by ID
  async getUserById(id: number): Promise<User | undefined> {
    try {
      const response = await fetch(`${this.apiUrl}/${id}`);
      if (response.status === 404) {
        return undefined;
      }
      if (!response.ok) {
        throw new Error(`HTTP error! status: ${response.status}`);
      }
      return await response.json();
    } catch (error) {
      console.error(`Error fetching user ${id}:`, error);
      throw error;
    }
  }
}
