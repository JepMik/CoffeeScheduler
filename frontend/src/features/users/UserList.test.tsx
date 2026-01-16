import { describe, it, expect, beforeEach } from 'vitest';
import { render, screen, waitFor } from '@testing-library/react';
import UserList from './UserList';
import { UserProvider } from './context/UserProvider';
import { MockUserService } from './services/__mocks__/MockUserService';
import type { User } from './types/users';

describe('UserList', () => {
  let mockService: MockUserService;

  beforeEach(() => {
    mockService = new MockUserService();
  });
  
  const renderWithProvider = () => {
    return render(
      <UserProvider userService={mockService}>
        <UserList />
      </UserProvider>
    );
  };

  it('shows loading state initially', () => {
    renderWithProvider();
    expect(screen.getByText('Loading users...')).toBeInTheDocument();
  });

  it('displays users after loading', async () => {
    renderWithProvider();
    
    await waitFor(() => {
      expect(screen.getByText('Test User')).toBeInTheDocument();
      expect(screen.getByText('Jane Doe')).toBeInTheDocument();
    });
  });

  it('displays user drink preferences', async () => {
    renderWithProvider();
    
    await waitFor(() => {
      expect(screen.getByText('coffee')).toBeInTheDocument();
      expect(screen.getByText('tea')).toBeInTheDocument();
    });
  });

  it('shows message when no users exist', async () => {
    mockService.setMockUsers([]);
    renderWithProvider();
    
    await waitFor(() => {
      expect(screen.getByText('No users found.')).toBeInTheDocument();
    });
  });

  it('handles service errors gracefully', async () => {
    const errorService = new MockUserService();
    errorService.getUsers = () => Promise.reject(new Error('Test error'));
    
    render(
      <UserProvider userService={errorService}>
        <UserList />
      </UserProvider>
    );
    
    await waitFor(() => {
      expect(screen.getByText('Failed to load users')).toBeInTheDocument();
    });
  });

  it('renders correct number of user cards', async () => {
    const customUsers: User[] = [
      { id: 1, name: 'User 1', img: 'img1.jpg', likes: ['coffee'] },
      { id: 2, name: 'User 2', img: 'img2.jpg', likes: ['tea'] },
      { id: 3, name: 'User 3', img: 'img3.jpg', likes: ['water'] },
    ];
    
    mockService.setMockUsers(customUsers);
    renderWithProvider();
    
    await waitFor(() => {
      expect(screen.getByText('User 1')).toBeInTheDocument();
      expect(screen.getByText('User 2')).toBeInTheDocument();
      expect(screen.getByText('User 3')).toBeInTheDocument();
    });
  });
});